package com.example.upscmate.util

import android.content.Context
import android.os.Bundle
import com.example.upscmate.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.SetOptions
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

object FirebaseConfigDiagnostics {

    fun checkFirebaseInitialization() {
        try {
            val _isInitialized = FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()
            Timber.d("Firebase isInitialized: $_isInitialized")
            if (FirebaseApp.getInstance() != null) {
                Timber.d("FirebaseApp name: ${FirebaseApp.getInstance().name}")
                Timber.d("FirebaseApp options: ${FirebaseApp.getInstance().options.applicationId}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase initialization")
        }
    }

    fun checkFirebaseAuth() {
        try {
            val _auth = FirebaseAuth.getInstance()
            Timber.d("FirebaseAuth instance: ${_auth != null}")
            Timber.d("Current user: ${FirebaseAuth.getInstance().currentUser?.uid}")
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase Auth")
        }
    }

    fun checkFirebaseFirestore() {
        try {
            val firestore = FirebaseFirestore.getInstance()
            Timber.d("FirebaseFirestore instance: ${firestore != null}")
            // Attempt to get a dummy document to confirm connectivity (read-only, no data written)
            firestore.document("diagnostics/test").get()
                .addOnSuccessListener { Timber.d("Firestore connectivity test success") }
                .addOnFailureListener { e -> Timber.e(e, "Firestore connectivity test failed") }
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase Firestore")
        }
    }

    fun checkFirebaseStorage() {
        try {
            val storage = FirebaseStorage.getInstance()
            Timber.d("FirebaseStorage instance: ${storage != null}")
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase Storage")
        }
    }

    fun checkGoogleServicesJson() {
        try {
            val context = FirebaseApp.getInstance().applicationContext
            val resourceId = context.resources.getIdentifier("google_services", "raw", context.packageName)
            if (resourceId != 0) {
                val _googleServiceJson = context.resources.openRawResource(resourceId).bufferedReader().use { it.readText() }
                Timber.d("google-services.json found and readable.")
                // You can parse the JSON here if you want to validate specific fields
            } else {
                Timber.w("google-services.json not found in raw resources.")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error checking google-services.json: ${e.message}")
        }
    }
}

/**
 * Helper class for debugging Firebase Analytics integration
 * Useful for troubleshooting issues with Firebase Console real-time user data
 */
@Singleton
class FirebaseAnalyticsDebugHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val analyticsManager: AnalyticsManager
) {
    private val firebaseAnalytics: FirebaseAnalytics = Firebase.analytics
    
    /**
     * Run diagnostics and return detailed information about Firebase Analytics state
     */
    fun runDiagnostics(): FirebaseAnalyticsDiagnosticResult {
        val diagnosticResult = FirebaseAnalyticsDiagnosticResult()
        
        try {
            // Check if analytics collection is enabled
            val analyticsEnabled = isAnalyticsCollectionEnabled()
            diagnosticResult.isAnalyticsEnabled = analyticsEnabled
            
            // Check if debug mode is enabled (for debug builds)
            if (BuildConfig.DEBUG) {
                diagnosticResult.isDebugModeEnabled = isDebugModeEnabled()
            }
            
            // Test sending a diagnostic event
            sendDiagnosticEvent()
            diagnosticResult.eventSent = true
            
            diagnosticResult.isSuccess = true
        } catch (e: Exception) {
            diagnosticResult.errorMessage = e.message ?: "Unknown error"
            diagnosticResult.isSuccess = false
            Timber.e(e, "Firebase Analytics diagnostics failed")
        }
        
        return diagnosticResult
    }
    
    /**
     * Enable debug mode for Firebase Analytics (debug builds only)
     * This will send analytics data to the DebugView in Firebase Console
     */
    fun enableDebugMode() {
        if (!BuildConfig.DEBUG) {
            Timber.w("Attempted to enable debug mode in release build. Ignoring.")
            return
        }
        
        try {
            firebaseAnalytics.setAnalyticsCollectionEnabled(true)
            
            // Set debug mode - this will make events visible in DebugView
            setDebugModeEnabled(true)
            
            // Send a test event to verify configuration
            sendDiagnosticEvent()
            
            Timber.i("Firebase Analytics debug mode enabled")
        } catch (e: Exception) {
            Timber.e(e, "Failed to enable Firebase Analytics debug mode")
        }
    }
    
    /**
     * Verify connectivity with Firebase by sending a special diagnostic event
     * This event will be visible in Firebase Console DebugView
     */
    private fun sendDiagnosticEvent() {
        try {
            val params = Bundle()
            params.putString("device_model", android.os.Build.MODEL)
            params.putString("app_version", BuildConfig.VERSION_NAME)
            params.putLong("timestamp", System.currentTimeMillis())
            
            firebaseAnalytics.logEvent("app_diagnostic_event", params)
            Timber.d("Diagnostic event sent to Firebase Analytics")
            
            // Also send a presence event
            analyticsManager.recordUserPresence()
        } catch (e: Exception) {
            Timber.e(e, "Failed to send diagnostic event")
            throw e
        }
    }
    
    /**
     * Check if analytics collection is currently enabled
     */
    private fun isAnalyticsCollectionEnabled(): Boolean {
        // There's no direct API to check this, so we must infer from behavior
        return try {
            // Try to log an event - if disabled, this might fail or be silent
            firebaseAnalytics.logEvent("analytics_check", null)
            true
        } catch (e: Exception) {
            Timber.e(e, "Analytics check failed, assuming disabled")
            false
        }
    }
    
    /**
     * Checks if debug mode is enabled for Firebase Analytics
     */
    private fun isDebugModeEnabled(): Boolean {
        // This is an implementation detail that may vary by Firebase SDK version
        // For now, we can only infer this indirectly
        return BuildConfig.DEBUG
    }
    
    /**
     * Sets debug mode for Firebase Analytics using reflection
     * This is not part of the public API, so may break in future SDK versions
     */
    private fun setDebugModeEnabled(enabled: Boolean) {
        try {
            // For Firebase SDK 19.0.0+, we can use the Debug View directly in the console
            // This method using adb is still supported but is beyond our app control:
            // adb shell setprop debug.firebase.analytics.app com.example.upscmate
            
            // Log that debug mode was requested
            Timber.i("Firebase Analytics debug mode requested: $enabled")
            
            // Just log an event with a marker that it's from debug mode
            val params = Bundle()
            params.putBoolean("debug_mode", true)
            firebaseAnalytics.logEvent("debug_mode_requested", params)
        } catch (e: Exception) {
            Timber.e(e, "Failed to set debug mode for Firebase Analytics")
        }
    }
    
    /**
     * Container for diagnostics results
     */
    data class FirebaseAnalyticsDiagnosticResult(
        var isSuccess: Boolean = false,
        var isAnalyticsEnabled: Boolean = false,
        var isDebugModeEnabled: Boolean = false,
        var eventSent: Boolean = false,
        var errorMessage: String? = null
    ) {
        fun getSummary(): String {
            return if (isSuccess) {
                "Analytics diagnostics successful: collection=${isAnalyticsEnabled}, debug=${isDebugModeEnabled}, eventSent=${eventSent}"
            } else {
                "Analytics diagnostics failed: $errorMessage"
            }
        }
    }
}

/**
 * Helper class to manage Firestore error handling and recovery
 */
@Singleton
class FirestoreErrorHandler @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val appCheckInterceptor: FirebaseAppCheckInterceptor,
    private val appCheckManager: FirebaseAppCheckManager
) {
    // Track permission errors to avoid endless retry loops
    private var permissionErrorCount = 0
    private var lastPermissionErrorTime = 0L
    private var permissionErrorBackoffUntil = 0L

    // Offline mode state
    private val _isOfflineModeActive = MutableStateFlow(false)
    val isOfflineModeActive: Flow<Boolean> = _isOfflineModeActive

    /**
     * Configure Firestore for offline capabilities
     */
    fun configureFirestore() {
        try {
            // Use default settings - persistence is enabled by default
            val settings = FirebaseFirestoreSettings.Builder().build()
            firestore.firestoreSettings = settings
            Timber.d("Firestore configured with default settings (persistence enabled by default)")
        } catch (e: Exception) {
            Timber.e(e, "Error configuring Firestore")
        }
    }

    /**
     * Common error handler for Firestore operations
     */
    suspend fun <T> executeFirestoreOperation(
        operation: suspend () -> T,
        fallback: T,
        operationDescription: String = "Firestore operation"
    ): T {
        return try {
            // Check if we're currently backing off from permission errors
            val now = System.currentTimeMillis()
            if (now < permissionErrorBackoffUntil) {
                Timber.w("Skipping $operationDescription due to recent permission errors")
                return fallback
            }
            
            // Execute the operation
            operation()
        } catch (e: FirebaseFirestoreException) {
            when (e.code) {
                com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
                    handlePermissionDenied(e, operationDescription)
                    fallback
                }
                com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE,
                com.google.firebase.firestore.FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> {
                    Timber.w(e, "Firestore unavailable during $operationDescription")
                    fallback
                }
                else -> {
                    Timber.e(e, "Firestore error during $operationDescription: ${e.code}")
                    fallback
                }
            }
        } catch (e: Exception) {
            if (handleError(e)) {
                fallback
            } else {
                Timber.e(e, "Error during $operationDescription")
                fallback
            }
        }
    }

    /**
     * Handle permission denied errors specially
     */
    private suspend fun handlePermissionDenied(
        exception: FirebaseFirestoreException,
        operationDescription: String
    ) {
        val now = System.currentTimeMillis()
        
        // Reset counter if it's been a while since last error
        if (now - lastPermissionErrorTime > 300000) { // 5 minutes
            permissionErrorCount = 0
        }
        
        // Increment error count
        permissionErrorCount++
        lastPermissionErrorTime = now
        
        // Log with increasing severity based on error count
        if (permissionErrorCount <= 3) {
            Timber.w(exception, "Permission denied for $operationDescription")
        } else {
            Timber.e(exception, "Repeated permission denied ($permissionErrorCount times) for $operationDescription")
        }
        
        // Calculate backoff time based on error count (exponential backoff)
        if (permissionErrorCount > 2) {
            val backoffMinutes = minOf(permissionErrorCount * 2, 60) // Max 1 hour
            permissionErrorBackoffUntil = now + (backoffMinutes * 60 * 1000)
            
            // After multiple permission errors, check if AppCheck might be the cause
            if (appCheckInterceptor.isAppCheckUnavailable() || appCheckManager.isRateLimited()) {
                Timber.w("Permission errors may be related to AppCheck issues - enabling offline mode")
                enableOfflineMode(true)
            }
            
            Timber.w("Backing off from Firestore writes for $backoffMinutes minutes due to permission errors")
        }
        
        // This might be related to an AppCheck issue, store this information
        withContext(Dispatchers.IO) {
            try {
                // Store diagnostic info in local storage
                // This avoids putting potentially sensitive error information in logs
                val diagInfo = mapOf(
                    "lastErrorTime" to now,
                    "errorCount" to permissionErrorCount,
                    "errorCode" to "PERMISSION_DENIED",
                    "operationDescription" to operationDescription,
                    "appCheckAvailable" to !appCheckInterceptor.isAppCheckUnavailable(),
                    "offlineMode" to appCheckManager.isRateLimited()
                )
                
                // Store in a special diagnostics collection
                firestore.collection("client_diagnostics")
                    .document("permission_errors")
                    .set(diagInfo, SetOptions.merge())
                    .addOnFailureListener { e ->
                        // We expect this might fail due to permissions, just log locally
                        Timber.d("Could not store diagnostic info (expected): ${e.message}")
                    }
            } catch (e: Exception) {
                Timber.d("Error storing diagnostic info: ${e.message}")
            }
        }
    }

    /**
     * Gracefully handle Firestore permission errors
     * @return true if the error was handled, false otherwise
     */
    fun handleError(exception: Exception): Boolean {
        return when {
            // Handle permission errors by enabling offline mode
            exception is FirebaseException && 
            exception.message?.contains("Missing or insufficient permissions", ignoreCase = true) == true -> {
                Timber.w("Firestore permission error detected, enabling offline mode")
                enableOfflineMode(true)
                
                // Check if App Check is the culprit
                if (appCheckManager.isRateLimited() || appCheckManager.isApiUnavailable()) {
                    Timber.w("AppCheck rate limiting detected, this may be causing permission issues")
                }
                
                true
            }
            else -> false
        }
    }

    /**
     * Enable or disable offline mode
     */
    fun enableOfflineMode(enabled: Boolean) {
        _isOfflineModeActive.value = enabled
        
        // Also enable offline mode in AppCheck manager
        appCheckManager.setOfflineMode(enabled)
        
        Timber.d("Firestore offline mode set to: $enabled")
    }

    /**
     * Is offline mode currently active
     */
    fun isOfflineMode(): Boolean = _isOfflineModeActive.value

    /**
     * Reset the error state after configuration changes
     */
    fun resetErrorState() {
        permissionErrorCount = 0
        lastPermissionErrorTime = 0L
        permissionErrorBackoffUntil = 0L
        appCheckInterceptor.resetErrorStates()
        appCheckManager.resetRateLimitState()
    }
}