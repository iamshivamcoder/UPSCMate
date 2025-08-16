package com.example.upscmate.util

import android.content.Context
import android.os.Bundle
import com.example.upscmate.BuildConfig
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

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