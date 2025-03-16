package com.example.upscmate.config

import android.content.Context
import com.example.upscmate.BuildConfig
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.ktx.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Initializes Firebase App Check during app startup
 */
@Singleton
class FirebaseAppCheckInitializer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val debugHelper: FirebaseAppCheckDebugHelper
) {
    fun initialize() {
        try {
            val appCheck = Firebase.appCheck

            if (BuildConfig.DEBUG) {
                setupDebugMode(appCheck)
            } else {
                // Verify Google Play Services is available first
                if (!isGooglePlayServicesAvailable()) {
                    Timber.w("Google Play Services not available, skipping Play Integrity setup")
                    return
                }
                
                // Production configuration - use Play Integrity
                val factory = PlayIntegrityAppCheckProviderFactory.getInstance()
                appCheck.installAppCheckProviderFactory(factory)
                Timber.i("Firebase AppCheck initialized with Play Integrity provider")
            }

            // Force refresh token on startup to catch any configuration issues early
            try {
                appCheck.getToken(true)
                    .addOnSuccessListener { tokenResult ->
                        Timber.i("AppCheck initial token retrieved successfully: ${tokenResult.token != null}")
                    }
                    .addOnFailureListener { e ->
                        Timber.e(e, "AppCheck token retrieval failed")
                    }
            } catch (e: SecurityException) {
                Timber.e(e, "Security exception initializing App Check - possible package validation issue")
            }
                
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Firebase AppCheck")
        }
    }

    /**
     * Check if Google Play Services is available and updated
     */
    private fun isGooglePlayServicesAvailable(): Boolean {
        val googleApiAvailability = GoogleApiAvailability.getInstance()
        val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context)
        
        if (resultCode != ConnectionResult.SUCCESS) {
            Timber.w("Google Play Services not available (code $resultCode): ${googleApiAvailability.getErrorString(resultCode)}")
            return false
        }
        return true
    }

    private fun setupDebugMode(appCheck: FirebaseAppCheck) {
        try {
            // Try to get debug provider via reflection
            val debugProviderClass = Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
            val getInstance = debugProviderClass.getMethod("getInstance")
            val debugProvider = getInstance.invoke(null) as AppCheckProviderFactory
            
            // Install debug provider
            appCheck.installAppCheckProviderFactory(debugProvider)
            
            // Get and log the debug token
            val debugToken = debugHelper.tryGetDebugToken()
            if (debugToken != null) {
                // Print registration instructions
                debugHelper.printDebugTokenInstructions(debugToken)
                Timber.i("Firebase AppCheck initialized with DEBUG provider")
            } else {
                Timber.w("Could not retrieve debug token. Using Play Integrity instead.")
                
                // Only use Play Integrity if Google Play Services is available
                if (isGooglePlayServicesAvailable()) {
                    // Fall back to Play Integrity
                    appCheck.installAppCheckProviderFactory(
                        PlayIntegrityAppCheckProviderFactory.getInstance()
                    )
                } else {
                    Timber.w("Cannot fall back to Play Integrity - Google Play Services unavailable")
                }
            }
        } catch (e: Exception) {
            Timber.w(e, "Failed to set up debug provider, falling back to Play Integrity")
            
            // Only use Play Integrity if Google Play Services is available
            if (isGooglePlayServicesAvailable()) {
                // Fall back to Play Integrity
                appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                )
            } else {
                Timber.w("Cannot fall back to Play Integrity - Google Play Services unavailable")
            }
        }
    }
}