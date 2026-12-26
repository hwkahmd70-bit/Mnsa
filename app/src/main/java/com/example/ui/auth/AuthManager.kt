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
    val clientId = FirebaseBootstrap.safeGetWebClientId(context) ?: run {
        onAuthError("إعدادات تسجيل الدخول عبر Google غير مكتملة.")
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
                auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                onAuthSuccess()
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
            onAuthError(detail ?: "تعذر تسجيل الدخول عبر Google. حاول مجدداً.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed [${e.javaClass.simpleName}]", e)
            onAuthError(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "فشل تسجيل الدخول (${e.javaClass.simpleName}). يرجى المحاولة مجدداً."
            )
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
