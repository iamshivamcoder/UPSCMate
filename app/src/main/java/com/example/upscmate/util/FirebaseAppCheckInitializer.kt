package com.example.upscmate.util

import android.content.Context
import com.example.upscmate.BuildConfig
import timber.log.Timber

/**
 * Helper class for Firebase App Check
 */
object FirebaseAppCheckInitializer {
    private const val TAG = "FirebaseAppCheck"
    
    /**
     * Initialize Firebase App Check with appropriate providers
     */
    fun initialize(context: Context) {
        try {
            // Using reflection to handle Firebase AppCheck to avoid import issues
            val firebaseApp = Class.forName("com.google.firebase.FirebaseApp")
                .getMethod("getInstance")
                .invoke(null)
                
            // Get the Firebase AppCheck class
            val firebaseAppCheckClass = Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
            val getInstanceMethod = firebaseAppCheckClass.getMethod("getInstance")
            val appCheck = getInstanceMethod.invoke(null)
            
            // Get the AppCheckProviderFactory interface
            val providerFactoryInterface = Class.forName("com.google.firebase.appcheck.AppCheckProviderFactory")
            
            // Get the appropriate provider based on build type
            val providerFactoryClass = if (BuildConfig.DEBUG) {
                Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
            } else {
                Class.forName("com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory")
            }
            
            // Call getInstance on the provider factory
            val providerFactory = providerFactoryClass.getMethod("getInstance").invoke(null)
            
            // Install the provider factory
            val installMethod = firebaseAppCheckClass.getMethod(
                "installAppCheckProviderFactory",
                providerFactoryInterface
            )
            
            installMethod.invoke(appCheck, providerFactory)
            
            Timber.d("Firebase AppCheck initialized with ${if (BuildConfig.DEBUG) "Debug" else "Play Integrity"} provider")
            
        } catch (e: Exception) {
            // Just log the error, but don't crash the app
            Timber.e(e, "Failed to initialize Firebase AppCheck: ${e.message}")
        }
    }
}