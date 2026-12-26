package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Defensive Firebase bootstrap helper preventing launch crashes when FirebaseInitProvider
 * does not run (e.g., direct boot, secondary user profiles, OEM multi-process quirks,
 * or test environments) or when configuration resources are temporarily unavailable.
 */
object FirebaseBootstrap {
    private const val TAG = "FirebaseBootstrap"

    @Synchronized
    fun ensureInitialized(context: Context): Boolean {
        val appContext = context.applicationContext ?: context
        return try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                return true
            }
            val defaultInit = FirebaseApp.initializeApp(appContext)
            if (defaultInit != null) {
                return true
            }
            // Fallback: build FirebaseOptions explicitly from google-services resources
            val options = buildOptionsFromResources(appContext)
            if (options != null) {
                FirebaseApp.initializeApp(appContext, options)
                true
            } else {
                Log.w(TAG, "Firebase configuration resources are missing.")
                false
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to initialize FirebaseApp", e)
            false
        }
    }

    private fun buildOptionsFromResources(context: Context): FirebaseOptions? {
        val appId = readStringResource(context, "google_app_id") ?: return null
        val apiKey = readStringResource(context, "google_api_key") ?: return null
        val projectId = readStringResource(context, "project_id") ?: return null
        val senderId = readStringResource(context, "gcm_defaultSenderId")
        val storageBucket = readStringResource(context, "google_storage_bucket")
        return FirebaseOptions.Builder()
            .setApplicationId(appId)
            .setApiKey(apiKey)
            .setProjectId(projectId)
            .apply {
                if (!senderId.isNullOrBlank()) setGcmSenderId(senderId)
                if (!storageBucket.isNullOrBlank()) setStorageBucket(storageBucket)
            }
            .build()
    }

    private fun readStringResource(context: Context, name: String): String? {
        return try {
            val resId = context.resources.getIdentifier(name, "string", context.packageName)
            if (resId == 0) null
            else context.getString(resId).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    fun safeGetAuth(context: Context? = null): FirebaseAuth? {
        return try {
            if (context != null && !ensureInitialized(context)) {
                return null
            }
            if (FirebaseApp.getApps(context ?: return FirebaseAuth.getInstance()).isEmpty()) {
                return null
            }
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            Log.e(TAG, "Unable to obtain FirebaseAuth instance", e)
            null
        }
    }

    fun safeGetFirestore(context: Context): FirebaseFirestore? {
        return try {
            if (!ensureInitialized(context)) {
                return null
            }
            val databaseId = context.applicationContext
                .getString(R.string.firestore_database_id)
                .trim()
            if (databaseId.isEmpty()) {
                Log.e(TAG, "firestore_database_id resource is empty")
                return null
            }
            FirebaseFirestore.getInstance(databaseId)
        } catch (e: Throwable) {
            Log.e(TAG, "Unable to obtain FirebaseFirestore instance", e)
            null
        }
    }

    fun safeGetWebClientId(context: Context): String? {
        return readStringResource(context, "default_web_client_id")
    }
}
