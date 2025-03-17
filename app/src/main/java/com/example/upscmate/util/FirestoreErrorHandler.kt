package com.example.upscmate.util

import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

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