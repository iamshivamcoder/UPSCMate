package com.example.upscmate.config

import android.content.Context
import com.example.upscmate.BuildConfig
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckManager
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.ktx.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Initializes Firebase App Check during app startup
 */
@Singleton
class FirebaseAppCheckInitializer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val debugHelper: FirebaseAppCheckDebugHelper,
    private val appCheckManager: FirebaseAppCheckManager
) {
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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
            initScope.launch {
                try {
                    val tokenResult = appCheckManager.getAppCheckToken(true)
                    if (tokenResult.isSuccess) {
                        val token = tokenResult.getOrNull()
                        Timber.i("AppCheck initial token retrieved successfully: ${token?.token != null}")
                    } else {
                        val error = tokenResult.exceptionOrNull()
                        Timber.e(error, "AppCheck token retrieval failed")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error in token initialization")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Firebase AppCheck")
        }
    }

    /**
     * Handle security exceptions from Google Play Services
     */
    private fun handleSecurityException(e: SecurityException) {
        if (e.message?.contains("Unknown calling package name") == true) {
            Timber.w("Detected Google Play Services security issue, enabling offline mode")
            // Enable offline mode in AppCheck manager to avoid continual errors
            appCheckManager.setOfflineMode(true)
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
            // Enable offline mode if Play Services is unavailable
            appCheckManager.setOfflineMode(true)
            return false
        }
        return true
    }

    private fun setupDebugMode(appCheck: FirebaseAppCheck) {
        try {
            // Get the debug provider directly now that we have the dependency
            val debugProvider = DebugAppCheckProviderFactory.getInstance()
            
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
                    // Enable offline mode since we can't use either provider
                    appCheckManager.setOfflineMode(true)
                }
            }
        } catch (e: Exception) {
            Timber.w(e, "Failed to set up debug provider, falling back to Play Integrity")
            
            // Try to generate a debug token directly
            val generatedToken = debugHelper.generateConsistentDebugToken()
            Timber.d("Generated debug token: $generatedToken")
            
            // Only use Play Integrity if Google Play Services is available
            if (isGooglePlayServicesAvailable()) {
                // Fall back to Play Integrity
                appCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                )
            } else {
                Timber.w("Cannot fall back to Play Integrity - Google Play Services unavailable")
                // Enable offline mode since we can't use either provider
                appCheckManager.setOfflineMode(true)
            }
        }
    }
}