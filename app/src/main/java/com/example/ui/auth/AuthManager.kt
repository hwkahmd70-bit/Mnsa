package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.data.FirebaseBootstrap
import com.example.data.FirebaseInitResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val AUTH_TAG = "Auth"
private const val AUTO_SIGN_IN_TIMEOUT_MS = 4500L

object GoogleAuthDiagnostics {
    fun missingWebClientIdMessage(): String =
        "إعدادات تسجيل الدخول عبر Google غير مكتملة: القيمة default_web_client_id مفقودة من ملف app/google-services.json " +
            "(يجب استبدال الملف التجريبي بالملف الأصلي من Firebase Console وتفعيل موفّر Google وإضافة بصمتي SHA-1 وSHA-256)."

    fun describeReadinessIssue(readiness: FirebaseBootstrap.FirebaseAuthReadiness): String? = when {
        readiness.isPlaceholderConfig ->
            "ملف google-services.json الحالي يحتوي على مفتاح تجريبي وهمي وليس إعدادات Firebase حقيقية " +
                "(المشروع: ${readiness.projectId}، الحزمة: ${readiness.packageName}). " +
                "استبدله بالملف الأصلي من Firebase Console مع تفعيل موفّر Google وإضافة بصمتي SHA-1 وSHA-256."
        !readiness.hasWebClientId -> missingWebClientIdMessage()
        !readiness.hasAppId || !readiness.hasApiKey ->
            "إعدادات Firebase غير مكتملة داخل التطبيق (appId=${readiness.hasAppId}, apiKey=${readiness.hasApiKey})."
        else -> null
    }

    fun describeFirebaseAuthError(errorCode: String?, rawMessage: String?): String {
        val code = errorCode.orEmpty().uppercase()
        val msg = rawMessage.orEmpty()
        return when (code) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "موفّر تسجيل الدخول عبر Google غير مفعّل في Firebase Console (Authentication → Sign-in method → Google)."
            "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_ID_TOKEN" ->
                "رمز التحقق من Google غير صالح أو منتهي الصلاحية. تحقق من إعدادات OAuth Client ID وملف google-services.json."
            "ERROR_INVALID_API_KEY" ->
                "مفتاح API في ملف google-services.json غير صالح أو تجريبي. استبدله بالملف الأصلي من Firebase Console."
            "ERROR_APP_NOT_AUTHORIZED" ->
                "هذا التطبيق غير مصرّح له باستخدام Firebase Auth. تأكد من مطابقة اسم الحزمة وبصمتي SHA-1 وSHA-256."
            "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
                "هذا البريد الإلكتروني مرتبط بطريقة تسجيل دخول أخرى في المنصة."
            "ERROR_TOO_MANY_REQUESTS" ->
                "محاولات دخول متكررة خلال وقت قصير. انتظر قليلاً ثم أعد المحاولة."
            "ERROR_USER_NOT_FOUND" ->
                "لا يوجد حساب مسجّل بهذه البيانات."
            "ERROR_WRONG_PASSWORD" ->
                "كلمة المرور غير صحيحة."
            "ERROR_USER_DISABLED" ->
                "تم تعطيل هذا الحساب من قِبل إدارة المنصة."
            "ERROR_NETWORK_REQUEST_FAILED" ->
                "تعذر الاتصال بخادم المصادقة. تحقق من اتصال الإنترنت وأعد المحاولة."
            "ERROR_INTERNAL_ERROR" ->
                "حدث خطأ داخلي في خدمة المصادقة. تأكد من صحة ملف google-services.json ومفتاح API الحقيقي."
            else -> msg.takeIf { it.isNotBlank() }?.let { "تعذر إتمام تسجيل الدخول ($code): $it" }
                ?: "تعذر إتمام تسجيل الدخول عبر Firebase Authentication ($code)."
        }
    }

    fun describeCredentialException(rawMessage: String?): String {
        val detail = rawMessage.orEmpty().trim()
        val lower = detail.lowercase()
        return when {
            "developer_error" in lower || "28444" in lower || "sha-1" in lower || "reauth" in lower ||
                "10:" in lower || "12500" in lower ->
                "تعذر إتمام تسجيل الدخول بسبب عدم تطابق بصمة SHA-1/SHA-256 أو إعدادات OAuth في ملف google-services.json. ($detail)"
            "default_web_client_id" in lower || "client_id" in lower ->
                missingWebClientIdMessage()
            "api_not_connected" in lower || "network" in lower ->
                "تعذر الاتصال بخدمات Google Play. تحقق من الإنترنت وحاول مجدداً."
            detail.isNotBlank() -> detail
            else -> "تعذر تسجيل الدخول عبر Google. حاول مجدداً."
        }
    }
}

internal tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun safeCreateCredentialManager(context: Context): CredentialManager? {
    return try {
        CredentialManager.create(context)
    } catch (e: Throwable) {
        Log.w(AUTH_TAG, "CredentialManager unavailable on this device: ${e.message}", e)
        null
    }
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    val auth = FirebaseBootstrap.safeGetAuth(context)
    if (auth == null) {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    if (credentialManager == null) {
        onUnauthenticated()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = FirebaseBootstrap.safeGetWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val response = withTimeoutOrNull(AUTO_SIGN_IN_TIMEOUT_MS) {
                credentialManager.getCredential(activity, request)
            }
            val cred = response?.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: NoCredentialException) {
            onUnauthenticated()
        } catch (_: GetCredentialUnsupportedException) {
            onUnauthenticated()
        } catch (_: GetCredentialCancellationException) {
            onUnauthenticated()
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialException) {
            Log.w(AUTH_TAG, "Silent auto sign-in credential error [${e.javaClass.simpleName}]: ${e.type} - ${e.errorMessage ?: e.message}")
            onUnauthenticated()
        } catch (e: Exception) {
            Log.w(AUTH_TAG, "Silent auto sign-in skipped [${e.javaClass.simpleName}]: ${e.message}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val authResult = FirebaseBootstrap.initAuth(context)
    val auth = when (authResult) {
        is FirebaseInitResult.Success -> authResult.value
        is FirebaseInitResult.Failure -> {
            Log.e(AUTH_TAG, "FirebaseAuth unavailable during sign-in:\n${authResult.formattedDetails()}")
            onAuthError("${authResult.userHint} (${authResult.errorClass}: ${authResult.errorMessage})")
            return
        }
    }
    if (credentialManager == null) {
        onAuthError("خدمة تسجيل الدخول عبر Google غير مدعومة على هذا الجهاز.")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("تعذر تشغيل تسجيل الدخول من هذه الشاشة.")
        return
    }
    val readiness = FirebaseBootstrap.checkAuthReadiness(context)
    val clientId = FirebaseBootstrap.safeGetWebClientId(context)
    if (clientId == null) {
        val msg = GoogleAuthDiagnostics.describeReadinessIssue(readiness)
            ?: GoogleAuthDiagnostics.missingWebClientIdMessage()
        onAuthError(msg)
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val result = auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                if (result.user != null || auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("تم اختيار حساب Google لكن تعذر إنشاء جلسة Firebase. حاول مجدداً أو تحقق من تفعيل موفّر Google في Firebase Authentication.")
                }
            } else {
                onAuthError("نوع بيانات الاعتماد غير متوقع.")
            }
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google account available: ${e.message}", e)
            onAuthError("لم يتم العثور على حساب Google مضاف على الجهاز. أضف حساباً ثم حاول مجدداً.")
        } catch (e: GetCredentialUnsupportedException) {
            Log.w(AUTH_TAG, "Credential Manager unsupported: ${e.message}", e)
            onAuthError("خدمة تسجيل الدخول عبر Google غير مدعومة على هذا الإصدار من النظام.")
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialException) {
            Log.e(AUTH_TAG, "Google Sign-In credential error [${e.javaClass.simpleName}]: type=${e.type}", e)
            val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
                ?: e.message?.takeIf { it.isNotBlank() }
                ?: ""
            onAuthError(GoogleAuthDiagnostics.describeCredentialException(detail))
        } catch (e: FirebaseAuthException) {
            Log.e(AUTH_TAG, "FirebaseAuthException during Google Sign-In: code=${e.errorCode}", e)
            onAuthError(GoogleAuthDiagnostics.describeFirebaseAuthError(e.errorCode, e.localizedMessage ?: e.message))
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed [${e.javaClass.simpleName}]", e)
            val detail = e.localizedMessage ?: e.message
            val lower = detail.orEmpty().lowercase()
            val message = when {
                "network" in lower -> "تعذر الاتصال بالإنترنت. تحقق من الشبكة ثم أعد المحاولة."
                "api_key" in lower || "api key not valid" in lower ->
                    "مفتاح API في ملف google-services.json غير صالح أو تجريبي. استبدله بالملف الأصلي من Firebase Console."
                !detail.isNullOrBlank() -> detail
                else -> "فشل تسجيل الدخول (${e.javaClass.simpleName}). يرجى المحاولة مجدداً."
            }
            onAuthError(message)
        }
    }
}

fun signOutUser(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                FirebaseBootstrap.safeGetAuth(context)?.signOut()
                onSignOutComplete()
            }
        }
    }
}
