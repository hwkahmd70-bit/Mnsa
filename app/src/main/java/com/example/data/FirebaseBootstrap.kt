package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.util.Log
import androidx.annotation.StringRes
import com.example.R
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

sealed interface FirebaseInitResult<out T> {
    data class Success<T>(val value: T) : FirebaseInitResult<T>

    data class Failure(
        val stage: String,
        val errorClass: String,
        val errorMessage: String,
        val rootCause: String?,
        val diagnostics: String,
        val userHint: String,
    ) : FirebaseInitResult<Nothing> {
        fun formattedDetails(): String = buildString {
            appendLine("المرحلة: $stage")
            appendLine("الخطأ: $errorClass: $errorMessage")
            if (!rootCause.isNullOrBlank() && rootCause != "$errorClass: $errorMessage") {
                appendLine("السبب الجذري: $rootCause")
            }
            append(diagnostics)
        }
    }
}

/**
 * Thread-safe Firebase bootstrap helper that:
 * - Reuses the existing [DEFAULT] FirebaseApp without double-initializing.
 * - Falls back to compile-time R.string.* FirebaseOptions if FirebaseInitProvider did not run.
 * - Binds FirebaseAuth and FirebaseFirestore explicitly to the resolved FirebaseApp & database ID.
 * - Records and returns the exact failure stage, exception, root cause, and Play Services status
 *   instead of swallowing exceptions behind a generic message.
 */
object FirebaseBootstrap {
    private const val TAG = "FirebaseBootstrap"
    private val lock = Any()

    @Volatile
    private var lastFailure: FirebaseInitResult.Failure? = null

    fun ensureInitialized(context: Context): Boolean =
        ensureInitializedApp(context) is FirebaseInitResult.Success

    fun ensureInitializedApp(context: Context): FirebaseInitResult<FirebaseApp> {
        val appContext = context.applicationContext ?: context
        synchronized(lock) {
            return try {
                val existing = findDefaultApp(appContext)
                if (existing != null) {
                    lastFailure = null
                    return FirebaseInitResult.Success(existing)
                }

                // 1) Standard auto-discovery via FirebaseOptions.fromResource(appContext)
                val autoInit = try {
                    FirebaseApp.initializeApp(appContext)
                } catch (e: IllegalStateException) {
                    if (isAlreadyExistsError(e)) {
                        findDefaultApp(appContext)
                    } else {
                        throw e
                    }
                }
                if (autoInit != null) {
                    lastFailure = null
                    Log.i(TAG, "FirebaseApp initialized via default resource configuration.")
                    return FirebaseInitResult.Success(autoInit)
                }

                // 2) Explicit fallback using compile-time R.string.* (resilient against getIdentifier issues)
                val optionsResult = buildOptionsFromCompiledResources(appContext)
                if (optionsResult is FirebaseInitResult.Failure) {
                    return recordFailure(optionsResult)
                }
                val options = (optionsResult as FirebaseInitResult.Success).value
                val explicitApp = try {
                    FirebaseApp.initializeApp(appContext, options, FirebaseApp.DEFAULT_APP_NAME)
                } catch (e: IllegalStateException) {
                    if (isAlreadyExistsError(e)) {
                        findDefaultApp(appContext)
                    } else {
                        throw e
                    }
                }
                if (explicitApp != null) {
                    lastFailure = null
                    Log.i(TAG, "FirebaseApp initialized via explicit compiled FirebaseOptions.")
                    return FirebaseInitResult.Success(explicitApp)
                }

                recordFailure(
                    stage = "app_init",
                    errorClass = "IllegalStateException",
                    errorMessage = "FirebaseApp.initializeApp returned null after explicit options fallback.",
                    rootCause = null,
                    context = appContext,
                    userHint = "تعذرت تهيئة تطبيق Firebase رغم وجود الإعدادات. أعد تشغيل التطبيق أو تحقق من سجل التشخيص أدناه.",
                )
            } catch (e: Throwable) {
                recordFailure(
                    stage = "app_init",
                    throwable = e,
                    context = appContext,
                    userHint = "حدث استثناء أثناء تهيئة Firebase على الجهاز. راجع تفاصيل الخطأ أدناه.",
                )
            }
        }
    }

    fun initAuth(context: Context): FirebaseInitResult<FirebaseAuth> {
        val appContext = context.applicationContext ?: context
        val appResult = ensureInitializedApp(appContext)
        if (appResult is FirebaseInitResult.Failure) {
            return appResult
        }
        val app = (appResult as FirebaseInitResult.Success).value
        return try {
            val auth = FirebaseAuth.getInstance(app)
            lastFailure = null
            FirebaseInitResult.Success(auth)
        } catch (e: Throwable) {
            recordFailure(
                stage = "auth_instance",
                throwable = e,
                context = appContext,
                userHint = "تعذر تهيئة خدمة المصادقة (Firebase Auth). راجع تفاصيل الخطأ أدناه.",
            )
        }
    }

    fun initFirestore(context: Context): FirebaseInitResult<FirebaseFirestore> {
        val appContext = context.applicationContext ?: context
        val appResult = ensureInitializedApp(appContext)
        if (appResult is FirebaseInitResult.Failure) {
            return appResult
        }
        val app = (appResult as FirebaseInitResult.Success).value
        val databaseId = readCompiledString(appContext, R.string.firestore_database_id)
        if (databaseId.isNullOrBlank()) {
            return recordFailure(
                stage = "firestore_database_id",
                errorClass = "MissingResource",
                errorMessage = "R.string.firestore_database_id is missing or empty.",
                rootCause = null,
                context = appContext,
                userHint = "معرّف قاعدة البيانات (firestore_database_id) مفقود في موارد التطبيق.",
            )
        }
        return try {
            val db = FirebaseFirestore.getInstance(app, databaseId)
            lastFailure = null
            FirebaseInitResult.Success(db)
        } catch (e: Throwable) {
            recordFailure(
                stage = "firestore_instance",
                throwable = e,
                context = appContext,
                userHint = "تعذر الاتصال بقاعدة بيانات Firestore. راجع تفاصيل الخطأ أدناه.",
            )
        }
    }

    fun safeGetAuth(context: Context? = null): FirebaseAuth? {
        if (context != null) {
            return (initAuth(context) as? FirebaseInitResult.Success)?.value
        }
        return try {
            val app = FirebaseApp.getInstance(FirebaseApp.DEFAULT_APP_NAME)
            FirebaseAuth.getInstance(app)
        } catch (e: Throwable) {
            Log.e(TAG, "Unable to obtain default FirebaseAuth without Context", e)
            null
        }
    }

    fun safeGetFirestore(context: Context): FirebaseFirestore? =
        (initFirestore(context) as? FirebaseInitResult.Success)?.value

    data class FirebaseAuthReadiness(
        val packageName: String,
        val projectId: String,
        val hasAppId: Boolean,
        val hasApiKey: Boolean,
        val hasWebClientId: Boolean,
        val isPlaceholderConfig: Boolean,
        val playServicesStatus: String,
    ) {
        val isGoogleSignInReady: Boolean
            get() = hasAppId && hasApiKey && hasWebClientId && !isPlaceholderConfig

        val isAiLogicConfigReady: Boolean
            get() = hasAppId && hasApiKey && !isPlaceholderConfig
    }

    fun isPlaceholderApiKey(apiKey: String?): Boolean {
        val clean = apiKey.orEmpty().trim()
        return clean.isEmpty() ||
            clean.contains("DummyKey", ignoreCase = true) ||
            clean.contains("placeholder", ignoreCase = true) ||
            clean == "AIzaSyDummyKeyForBuildOnly1234567890"
    }

    fun checkAuthReadiness(context: Context): FirebaseAuthReadiness {
        val appContext = context.applicationContext ?: context
        val projectId = readGeneratedString(appContext, "project_id").orEmpty()
        val appId = readGeneratedString(appContext, "google_app_id").orEmpty()
        val apiKey = readGeneratedString(appContext, "google_api_key").orEmpty()
        val senderId = readGeneratedString(appContext, "gcm_defaultSenderId").orEmpty()
        val webClientId = readGeneratedString(appContext, "default_web_client_id").orEmpty()
        val isPlaceholder = isPlaceholderApiKey(apiKey) || senderId == "123456789012"
        return FirebaseAuthReadiness(
            packageName = appContext.packageName,
            projectId = projectId.ifBlank { "missing" },
            hasAppId = appId.isNotBlank(),
            hasApiKey = apiKey.isNotBlank(),
            hasWebClientId = webClientId.isNotBlank(),
            isPlaceholderConfig = isPlaceholder,
            playServicesStatus = checkPlayServicesStatus(appContext),
        )
    }

    fun safeGetWebClientId(context: Context): String? =
        readGeneratedString(context.applicationContext ?: context, "default_web_client_id")

    fun lastFailure(): FirebaseInitResult.Failure? = lastFailure

    fun diagnoseStatus(context: Context): String {
        val appContext = context.applicationContext ?: context
        val apps = runCatching {
            FirebaseApp.getApps(appContext).joinToString(",") { it.name }
        }.getOrElse { "error:${it.javaClass.simpleName}" }
            .ifBlank { "none" }
        val projectId = readGeneratedString(appContext, "project_id") ?: "missing"
        val hasAppId = !readGeneratedString(appContext, "google_app_id").isNullOrBlank()
        val hasApiKey = !readGeneratedString(appContext, "google_api_key").isNullOrBlank()
        val hasWebClient = !readGeneratedString(appContext, "default_web_client_id").isNullOrBlank()
        val databaseId = readCompiledString(appContext, R.string.firestore_database_id) ?: "missing"
        val gmsStatus = checkPlayServicesStatus(appContext)
        return buildString {
            appendLine("Package: ${appContext.packageName}")
            appendLine("Android SDK: ${Build.VERSION.SDK_INT}")
            appendLine("FirebaseApps: $apps")
            appendLine("ProjectId: $projectId")
            appendLine("DatabaseId: $databaseId")
            appendLine("Config: appId=$hasAppId, apiKey=$hasApiKey, webClientId=$hasWebClient")
            append("GooglePlayServices: $gmsStatus")
        }
    }

    private fun buildOptionsFromCompiledResources(context: Context): FirebaseInitResult<FirebaseOptions> {
        val missing = mutableListOf<String>()
        val appId = readGeneratedString(context, "google_app_id")
        if (appId == null) missing.add("google_app_id")
        val apiKey = readGeneratedString(context, "google_api_key")
        if (apiKey == null) missing.add("google_api_key")
        val projectId = readGeneratedString(context, "project_id")
        if (projectId == null) missing.add("project_id")

        if (missing.isNotEmpty()) {
            return FirebaseInitResult.Failure(
                stage = "options_fallback",
                errorClass = "MissingConfiguration",
                errorMessage = "Missing Firebase string resources: ${missing.joinToString(", ")}",
                rootCause = null,
                diagnostics = diagnoseStatus(context),
                userHint = "إعدادات الربط مع Firebase (${missing.joinToString(", ")}) غير مضمّنة في هذه النسخة من التطبيق. يرجى إعادة بناء التطبيق مع وجود ملف app/google-services.json الأصلي.",
            )
        }

        val senderId = readGeneratedString(context, "gcm_defaultSenderId")
        val storageBucket = readGeneratedString(context, "google_storage_bucket")
        val options = FirebaseOptions.Builder()
            .setApplicationId(requireNotNull(appId))
            .setApiKey(requireNotNull(apiKey))
            .setProjectId(requireNotNull(projectId))
            .apply {
                if (!senderId.isNullOrBlank()) setGcmSenderId(senderId)
                if (!storageBucket.isNullOrBlank()) setStorageBucket(storageBucket)
            }
            .build()
        return FirebaseInitResult.Success(options)
    }

    private fun findDefaultApp(appContext: Context): FirebaseApp? {
        return FirebaseApp.getApps(appContext)
            .firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
    }

    private fun isAlreadyExistsError(e: IllegalStateException): Boolean =
        e.message?.contains("already exists", ignoreCase = true) == true

    private fun readCompiledString(context: Context, @StringRes resId: Int): String? {
        return try {
            context.getString(resId).trim().takeIf { it.isNotEmpty() }
        } catch (_: Resources.NotFoundException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Reads string resources generated by the google-services Gradle plugin without hard
     * compile-time R.string.* references, so builds without google-services.json still compile.
     */
    @SuppressLint("DiscouragedApi")
    private fun readGeneratedString(context: Context, name: String): String? {
        val appContext = context.applicationContext ?: context
        try {
            val resId = R.string::class.java.getField(name).getInt(null)
            if (resId != 0) {
                return readCompiledString(appContext, resId)
            }
        } catch (_: Throwable) {
            // Field not generated (e.g., google-services.json absent during CI build).
        }
        return try {
            val resId = appContext.resources.getIdentifier(name, "string", appContext.packageName)
            if (resId == 0) null else readCompiledString(appContext, resId)
        } catch (_: Throwable) {
            null
        }
    }

    private fun checkPlayServicesStatus(appContext: Context): String {
        return try {
            val code = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext)
            val label = when (code) {
                ConnectionResult.SUCCESS -> "SUCCESS"
                ConnectionResult.SERVICE_MISSING -> "SERVICE_MISSING"
                ConnectionResult.SERVICE_UPDATING -> "SERVICE_UPDATING"
                ConnectionResult.SERVICE_VERSION_UPDATE_REQUIRED -> "UPDATE_REQUIRED"
                ConnectionResult.SERVICE_DISABLED -> "SERVICE_DISABLED"
                ConnectionResult.SERVICE_INVALID -> "SERVICE_INVALID"
                else -> "CODE_$code"
            }
            "$label ($code)"
        } catch (e: Throwable) {
            "CHECK_FAILED (${e.javaClass.simpleName}: ${e.message ?: "unknown"})"
        }
    }

    private fun recordFailure(failure: FirebaseInitResult.Failure): FirebaseInitResult.Failure {
        lastFailure = failure
        Log.e(TAG, "Firebase failure:\n${failure.formattedDetails()}")
        return failure
    }

    private fun recordFailure(
        stage: String,
        throwable: Throwable,
        context: Context,
        userHint: String,
    ): FirebaseInitResult.Failure {
        val deepest = generateSequence(throwable) { it.cause }
            .lastOrNull() ?: throwable
        val rootCauseText = if (deepest !== throwable) {
            "${deepest.javaClass.simpleName}: ${deepest.message ?: "no message"}"
        } else {
            null
        }
        val failure = FirebaseInitResult.Failure(
            stage = stage,
            errorClass = throwable.javaClass.simpleName,
            errorMessage = throwable.message ?: "no message",
            rootCause = rootCauseText,
            diagnostics = diagnoseStatus(context),
            userHint = userHint,
        )
        lastFailure = failure
        Log.e(TAG, "Firebase failure:\n${failure.formattedDetails()}", throwable)
        return failure
    }

    private fun recordFailure(
        stage: String,
        errorClass: String,
        errorMessage: String,
        rootCause: String?,
        context: Context,
        userHint: String,
    ): FirebaseInitResult.Failure {
        val failure = FirebaseInitResult.Failure(
            stage = stage,
            errorClass = errorClass,
            errorMessage = errorMessage,
            rootCause = rootCause,
            diagnostics = diagnoseStatus(context),
            userHint = userHint,
        )
        return recordFailure(failure)
    }
}
