package com.example.upscmate

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.upscmate.data.util.UPSCSampleDataLoader
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class UPSCMateApplication : Application() {
    companion object {
        private const val TAG = "UPSCMateApplication"
        private const val PREF_NAME = "UPSCMatePrefs"
        private const val KEY_DATA_INITIALIZED = "data_initialized"
    }
    
    @Inject
    lateinit var sampleDataLoader: UPSCSampleDataLoader
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onCreate() {
        super.onCreate()
        Log.d("Database", "UPSCMateApplication created - database migration should run")
        initializeFirebase()
        
        // Initialize sample data if not already done
        applicationScope.launch {
            initializeSampleData()
        }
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
    
    private suspend fun initializeSampleData() {
        val prefs: SharedPreferences = applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val isDataInitialized = prefs.getBoolean(KEY_DATA_INITIALIZED, false)
        
        if (!isDataInitialized) {
            try {
                // Load sample UPSC questions
                sampleDataLoader.loadSampleUPSCQuestions()
                Log.d(TAG, "Loaded medium difficulty sample questions")
                
                // Load more sample questions (easy difficulty)
                sampleDataLoader.addMoreUPSCQuestions()
                Log.d(TAG, "Loaded easy difficulty sample questions")
                
                // Mark initialization as complete
                prefs.edit().putBoolean(KEY_DATA_INITIALIZED, true).apply()
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing sample data", e)
                e.printStackTrace()
            }
        }
    }
}