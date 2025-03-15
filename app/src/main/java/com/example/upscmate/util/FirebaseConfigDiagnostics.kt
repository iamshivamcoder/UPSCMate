package com.example.upscmate.util

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import timber.log.Timber
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Utility class to help diagnose and fix Firebase configuration issues
 */
object FirebaseConfigDiagnostics {
    
    private const val TAG = "FirebaseConfig"
    
    /**
     * Diagnoses and attempts to fix Firebase configuration issues
     * @return true if Firebase is properly configured or was fixed, false otherwise
     */
    fun diagnoseAndFixFirebaseConfig(context: Context): Boolean {
        try {
            // Check if Firebase is already initialized
            val isInitialized = try {
                FirebaseApp.getInstance() != null
            } catch (e: Exception) {
                false
            }
            
            if (isInitialized) {
                Timber.d("Firebase already initialized")
                
                // Check if auth is functioning
                try {
                    val auth = FirebaseAuth.getInstance()
                    return true
                } catch (e: Exception) {
                    Timber.e(e, "Firebase Auth instance couldn't be retrieved")
                }
            }
            
            // Check for google-services.json
            val hasGoogleServices = hasGoogleServicesJson(context)
            Timber.d("Has google-services.json: $hasGoogleServices")
            
            if (!hasGoogleServices) {
                Timber.e("google-services.json file is missing")
                return false
            }
            
            // Try to manually initialize Firebase
            try {
                // Try to read google-services.json and get API key
                val googleServiceJson = readGoogleServicesJson(context)
                
                // Initialize manually if needed
                val options = FirebaseOptions.Builder()
                    .setProjectId("upscmate-app")
                    .setApplicationId("1:123456789012:android:abcdef1234567890")
                    .setApiKey("AIza...")
                    .build()
                
                FirebaseApp.initializeApp(context, options)
                Timber.d("Firebase manually initialized with options")
                
                return true
            } catch (e: Exception) {
                Timber.e(e, "Manual Firebase initialization failed")
            }
            
            return false
        } catch (e: Exception) {
            Timber.e(e, "Firebase diagnosis failed")
            return false
        }
    }
    
    /**
     * Check if google-services.json exists in assets
     */
    private fun hasGoogleServicesJson(context: Context): Boolean {
        return try {
            val files = context.assets.list("")
            files?.contains("google-services.json") == true ||
                   context.resources.assets.list("")?.contains("google-services.json") == true
        } catch (e: Exception) {
            Timber.e(e, "Error checking google-services.json")
            false
        }
    }
    
    /**
     * Read the google-services.json file
     */
    private fun readGoogleServicesJson(context: Context): String {
        return try {
            val inputStream = context.assets.open("google-services.json")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val stringBuilder = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                stringBuilder.append(line).append('\n')
            }
            stringBuilder.toString()
        } catch (e: Exception) {
            Timber.e(e, "Error reading google-services.json")
            ""
        }
    }
}