package com.example.upscmate

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class UPSCMateApplication : Application() {
    companion object {
        private const val TAG = "UPSCMateApplication"
    }
    
    override fun onCreate() {
        super.onCreate()
        initializeFirebase()
    }

    private fun initializeFirebase() {
        try {
            // Initialize Firebase
            FirebaseApp.initializeApp(this)
            Log.d(TAG, "Firebase initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase", e)
            // Log stack trace for debugging
            e.printStackTrace()
        }
        // Add any other app-wide initialization here if needed
    }
}