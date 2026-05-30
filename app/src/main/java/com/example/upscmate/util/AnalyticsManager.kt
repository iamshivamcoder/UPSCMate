package com.example.upscmate.util

import android.content.Context
import android.os.Bundle
import com.example.upscmate.util.consent.ConsentManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.analytics.ktx.logEvent
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import java.util.Locale

/**
 * Manager class for handling Firebase Analytics operations
 */
@Singleton
class AnalyticsManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val consentManager: ConsentManager
) {
    private val firebaseAnalytics: FirebaseAnalytics = Firebase.analytics
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    init {
        scope.launch {
            consentManager.hasUserConsented.collect { hasConsented ->
                if (!hasConsented) {
                    firebaseAnalytics.setAnalyticsCollectionEnabled(false)
                } else {
                    firebaseAnalytics.setAnalyticsCollectionEnabled(true)
                }
            }
        }
    }
    
    /**
     * Sets the user ID for the current user
     * 
     * @param userId The user identifier
     */
    fun setUserId(userId: String) {
        if (consentManager.hasUserConsented.value) {
            try {
                firebaseAnalytics.setUserId(userId)
                Timber.d("Analytics user ID set: $userId")
            } catch (e: Exception) {
                Timber.e(e, "Failed to set analytics user ID")
            }
        }
    }
    
    /**
     * Sets a user property for the current user
     * 
     * @param name The property name
     * @param value The property value
     */
    fun setUserProperty(name: String, value: String) {
        if (consentManager.hasUserConsented.value) {
            try {
                firebaseAnalytics.setUserProperty(name, value)
                Timber.d("Analytics user property set: $name = $value")
            } catch (e: Exception) {
                Timber.e(e, "Failed to set user property: $name")
            }
        }
    }
    
    /**
     * Logs the user session start event
     */
    fun logAppOpen() {
        if (consentManager.hasUserConsented.value) {
            logEvent(FirebaseAnalytics.Event.APP_OPEN, null)
        }
    }
    
    /**
     * Logs a screen view event
     * 
     * @param screenName The name of the screen being viewed
     * @param screenClass The class name of the screen
     */
    fun logScreenView(screenName: String, screenClass: String? = null) {
        if (consentManager.hasUserConsented.value) {
            try {
                val bundle = Bundle().apply {
                    putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                    screenClass?.let { putString(FirebaseAnalytics.Param.SCREEN_CLASS, it) }
                }
                firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
                Timber.d("Screen view logged: $screenName")
            } catch (e: Exception) {
                Timber.e(e, "Failed to log screen view: $screenName")
            }
        }
    }
    
    /**
     * Logs a user login event
     * 
     * @param method The login method used
     */
    fun logLogin(method: String = "default") {
        if (consentManager.hasUserConsented.value) {
            try {
                val bundle = Bundle().apply {
                    putString(FirebaseAnalytics.Param.METHOD, method)
                }
                firebaseAnalytics.logEvent(FirebaseAnalytics.Event.LOGIN, bundle)
                Timber.d("Login event logged: method=$method")
            } catch (e: Exception) {
                Timber.e(e, "Failed to log login event")
            }
        }
    }
    
    /**
     * Logs a user engagement event
     * 
     * @param feature The feature being used
     */
    fun logUserEngagement(feature: String) {
        if (consentManager.hasUserConsented.value) {
            logEvent("user_engagement", mapOf("feature" to feature))
        }
    }
    
    /**
     * Sets whether analytics collection is enabled
     * 
     * @param enabled Whether analytics collection is enabled
     */
    fun setAnalyticsEnabled(enabled: Boolean) {
        try {
            firebaseAnalytics.setAnalyticsCollectionEnabled(enabled)
            Timber.d("Analytics collection set to: $enabled")
        } catch (e: Exception) {
            Timber.e(e, "Failed to set analytics collection state")
        }
    }
    
    private fun sanitizeEventName(name: String): String {
        // Standardize event names: snake_case, max 40 chars
        var sanitized = name.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')

        if (sanitized.length > 40) {
            sanitized = sanitized.substring(0, 40)
        }
        // Firebase event names must start with a letter
        if (sanitized.isNotEmpty() && !sanitized[0].isLetter()) {
            sanitized = "e_$sanitized"
            if (sanitized.length > 40) {
                sanitized = sanitized.substring(0, 40)
            }
        }
        return sanitized
    }

    /**
     * Log a custom event with parameters
     * 
     * @param eventName The name of the event
     * @param params The parameters for the event
     */
    fun logEvent(eventName: String, params: Map<String, Any?>?) {
        if (consentManager.hasUserConsented.value) {
            try {
                val sanitizedName = sanitizeEventName(eventName)
                if (params != null) {
                    val bundle = Bundle()
                    for ((key, value) in params) {
                        when (value) {
                            is String -> bundle.putString(key, value)
                            is Int -> bundle.putInt(key, value)
                            is Long -> bundle.putLong(key, value)
                            is Float -> bundle.putFloat(key, value)
                            is Double -> bundle.putDouble(key, value)
                            is Boolean -> bundle.putBoolean(key, value)
                            else -> bundle.putString(key, value.toString())
                        }
                    }
                    firebaseAnalytics.logEvent(sanitizedName, bundle)
                } else {
                    firebaseAnalytics.logEvent(sanitizedName, null)
                }
                Timber.d("Event logged: $sanitizedName, params: $params")
            } catch (e: Exception) {
                Timber.e(e, "Failed to log event: $eventName")
            }
        }
    }

    /**
     * Records user presence/heartbeat to show as active in Firebase Console
     */
    fun recordUserPresence() {
        if (consentManager.hasUserConsented.value) {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, "app_heartbeat")
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "HeartbeatService")
            }
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
            Timber.d("User presence recorded with standard Firebase Analytics event")
        }
    }
}