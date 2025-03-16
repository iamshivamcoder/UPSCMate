package com.example.upscmate.util

import android.content.SharedPreferences
import android.util.Log
import com.example.upscmate.BuildConfig
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Helper class to manage Firebase App Check debug registration
 * Only used in DEBUG builds to obtain debug tokens for local testing
 */
@Singleton
class FirebaseAppCheckDebugHelper @Inject constructor(
    @Named("appPrefs") private val sharedPreferences: SharedPreferences
) {
    companion object {
        private const val KEY_DEBUG_TOKEN = "firebase_app_check_debug_token"
        private const val TAG = "FirebaseAppCheckDebug"
    }

    /**
     * Get the stored debug token if available
     */
    fun getStoredDebugToken(): String? {
        return if (BuildConfig.DEBUG) {
            sharedPreferences.getString(KEY_DEBUG_TOKEN, null)
        } else {
            null
        }
    }

    /**
     * Save a debug token for later use
     */
    fun saveDebugToken(token: String) {
        if (BuildConfig.DEBUG) {
            sharedPreferences.edit()
                .putString(KEY_DEBUG_TOKEN, token)
                .apply()
        }
    }

    /**
     * Print installation instructions for the debug token
     */
    fun printDebugTokenInstructions(token: String?) {
        if (!BuildConfig.DEBUG || token == null) return
        
        val instructions = """
            ---------------------------------------------------------
            FIREBASE APP CHECK DEBUG TOKEN: $token
            ---------------------------------------------------------
            
            To use this debug token:
            
            1. Go to Firebase Console: https://console.firebase.google.com/
            2. Select your project: ${BuildConfig.APPLICATION_ID}
            3. Go to Project Settings > App Check
            4. Under "App Check token registration for debug builds":
               - Choose "com.example.upscmate" from the dropdown
               - Enter the token above
               - Click "Register token"
            
            This step is REQUIRED to use Firebase services in debug builds.
            ---------------------------------------------------------
        """.trimIndent()
        
        // Print to both Timber and LogCat for visibility
        Timber.i(instructions)
        Log.i(TAG, instructions)
    }
    
    /**
     * Get Firebase App Check debug token via reflection from the debug provider
     * This only works if the debug provider is available in the classpath
     */
    fun tryGetDebugToken(): String? {
        if (!BuildConfig.DEBUG) return null
        
        return try {
            // Use reflection to avoid compile-time dependency on debug provider
            val factoryClass = Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
            val getInstanceMethod = factoryClass.getMethod("getInstance")
            val factoryInstance = getInstanceMethod.invoke(null)
            
            // Get the debug token
            val getDebugTokenMethod = factoryClass.getMethod("getDebugToken")
            val token = getDebugTokenMethod.invoke(factoryInstance) as String
            
            // Save for future use
            saveDebugToken(token)
            
            token
        } catch (e: Exception) {
            Timber.e(e, "Failed to get debug token via reflection")
            // Return stored token as fallback
            getStoredDebugToken()
        }
    }
}