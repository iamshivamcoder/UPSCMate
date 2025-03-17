package com.example.upscmate.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.upscmate.BuildConfig
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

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
        private const val KEY_RATE_LIMITED_UNTIL = "firebase_app_check_rate_limited_until"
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
     * Check if AppCheck is currently rate limited based on previously stored status
     */
    fun isRateLimited(): Boolean {
        val rateLimitedUntil = sharedPreferences.getLong(KEY_RATE_LIMITED_UNTIL, 0L)
        return System.currentTimeMillis() < rateLimitedUntil
    }

    /**
     * Mark AppCheck as rate limited for a specified duration
     * @param durationMillis How long to consider AppCheck rate limited (default 5 minutes)
     */
    fun markRateLimited(durationMillis: Long = 5 * 60 * 1000) { // 5 minutes by default
        val now = System.currentTimeMillis()
        val rateLimitedUntil = now + durationMillis

        sharedPreferences.edit()
            .putLong(KEY_RATE_LIMITED_UNTIL, rateLimitedUntil)
            .apply()

        val minutes = durationMillis / 60000
        Timber.w("Firebase AppCheck marked as rate limited for $minutes minutes")

        // Try to get an updated debug token to register
        tryGetDebugToken()?.let { token ->
            printDebugTokenInstructions(token)
        }
    }

    /**
     * Reset the rate limited status
     */
    fun resetRateLimited() {
        sharedPreferences.edit()
            .putLong(KEY_RATE_LIMITED_UNTIL, 0L)
            .apply()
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
     * Generate a consistent debug token that can be used for testing
     * This is needed when we can't get the real debug token via reflection
     */
    fun generateConsistentDebugToken(): String {
        // First check if we already have a stored token
        val storedToken = getStoredDebugToken()
        if (!storedToken.isNullOrEmpty()) {
            return storedToken
        }
        
        // Generate a predictable UUID based on the application ID
        val uuid = UUID.nameUUIDFromBytes(BuildConfig.APPLICATION_ID.toByteArray())
        val token = uuid.toString()
        
        // Save it for next time
        saveDebugToken(token)
        
        // Print instructions for registering this token
        printDebugTokenInstructions(token)
        
        return token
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
            val getDynamicTokenProviderMethod = factoryClass.getMethod("getDynamicTokenProvider")
            val tokenProvider = getDynamicTokenProviderMethod.invoke(factoryInstance)
            val tokenProviderClass = tokenProvider.javaClass
            val getTokenMethod = tokenProviderClass.getMethod("getToken")
            val token = getTokenMethod.invoke(tokenProvider) as String
            
            // Save for future use
            saveDebugToken(token)
            
            token
        } catch (e: Exception) {
            Timber.e(e, "Failed to get debug token via reflection")
            
            // Generate a consistent token as fallback
            val generatedToken = generateConsistentDebugToken()
            Timber.d("Using generated debug token: $generatedToken")
            
            return generatedToken
        }
    }
}