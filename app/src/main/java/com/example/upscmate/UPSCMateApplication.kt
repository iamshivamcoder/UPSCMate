package com.example.upscmate

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.upscmate.data.util.UPSCSampleDataLoader
import com.example.upscmate.util.syllabus.SyllabusInitializer
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named

@HiltAndroidApp
class UPSCMateApplication : Application() {
   companion object {
       private const val TAG = "UPSCMateApplication"
       private const val KEY_DATA_INITIALIZED = "data_initialized"
   }
   
   @Inject
   lateinit var sampleDataLoader: UPSCSampleDataLoader
   
   @Inject
   lateinit var syllabusInitializer: SyllabusInitializer
   
   @Inject
   @Named("dataInitPrefs")
   lateinit var dataInitPrefs: SharedPreferences
   
   private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
   
   override fun onCreate() {
       super.onCreate()
       Log.d("Database", "UPSCMateApplication created - database migration should run")
       initializeFirebase()
       
       // Initialize sample data if not already done
       applicationScope.launch {
           try {
               initializeSampleData()
           } catch (e: Exception) {
               Log.e(TAG, "Failed to initialize application data", e)
               // Handle initialization failure
               handleInitializationFailure()
           }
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
       val isDataInitialized = dataInitPrefs.getBoolean(KEY_DATA_INITIALIZED, false)
       
       if (!isDataInitialized) {
           var success = false
           try {
               withContext(Dispatchers.IO) {
                   // Load sample UPSC questions
                   sampleDataLoader.loadSampleUPSCQuestions()
                   Log.d(TAG, "Loaded medium difficulty sample questions")
                   
                   // Load more sample questions (easy difficulty)
                   sampleDataLoader.addMoreUPSCQuestions()
                   Log.d(TAG, "Loaded easy difficulty sample questions")
                   
                   // Initialize syllabus from JSON files - force reinitialization in debug builds
                   val syllabusInitialized = syllabusInitializer.initializeSyllabusIfNeeded(
                       forceReload = BuildConfig.DEBUG
                   )
                   if (syllabusInitialized) {
                       Timber.d("Successfully initialized syllabus from JSON")
                   } else {
                       Timber.d("Syllabus was already initialized")
                   }
               }
               success = true
           } catch (e: Exception) {
               Log.e(TAG, "Error initializing sample data", e)
               throw e // Rethrow to trigger error handling
           } finally {
               // Only mark as initialized if successful
               if (success) {
                   dataInitPrefs.edit()
                       .putBoolean(KEY_DATA_INITIALIZED, true)
                       .apply()
               }
           }
       }
   }

   private fun handleInitializationFailure() {
       // Clear any partial initialization
       dataInitPrefs.edit()
           .putBoolean(KEY_DATA_INITIALIZED, false)
           .apply()

       // Log critical error
       Log.e(TAG, "Application initialization failed - data may be in an inconsistent state")
   }
}