package com.example.upscmate

import android.app.Application
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import com.example.upscmate.data.util.UPSCSampleDataLoader
import com.example.upscmate.util.FirebaseConfigDiagnostics
import com.example.upscmate.util.syllabus.SyllabusInitializer
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.ktx.initialize
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineExceptionHandler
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
        private const val MAX_INIT_RETRIES = 3
    }

    @Inject
    lateinit var sampleDataLoader: UPSCSampleDataLoader

    @Inject
    lateinit var syllabusInitializer: SyllabusInitializer

    @Inject
    @Named("dataInitPrefs")
    lateinit var dataInitPrefs: SharedPreferences

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Timber.e(throwable, "Coroutine exception: ${throwable.message}")
        handleInitializationFailure(throwable)
    }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    override fun onCreate() {
        super.onCreate()
        setupLogging()
        initializeFirebase()
        initializeApplicationData()
    }

    private fun setupLogging() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    private fun initializeFirebase() {
        try {
            com.google.firebase.FirebaseApp.initializeApp(this)
            val auth = Firebase.auth
            val firestore = Firebase.firestore

            if (auth.currentUser != null) {
                Timber.d("User is signed in with email: ${auth.currentUser?.email}")
            }

            firestore.firestoreSettings = com.google.firebase.firestore.FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()

            Timber.d("Firebase initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Firebase: ${e.message}")
            try {
                val fixed = FirebaseConfigDiagnostics.diagnoseAndFixFirebaseConfig(this)
                if (fixed) {
                    Timber.d("Firebase configuration fixed")
                } else {
                    Timber.e("Failed to fix Firebase configuration")
                }
            } catch (diagError: Exception) {
                Timber.e(diagError, "Error diagnosing Firebase configuration")
            }
        }
    }

    private fun initializeApplicationData() {
        applicationScope.launch {
            var retryCount = 0
            var initialized = false

            while (!initialized && retryCount < MAX_INIT_RETRIES) {
                try {
                    initializeSampleData()
                    initialized = true
                } catch (e: Exception) {
                    retryCount++
                    Timber.e(e, "Initialization attempt $retryCount failed")
                    if (retryCount >= MAX_INIT_RETRIES) {
                        handleInitializationFailure(e)
                    } else {
                        // Add exponential backoff delay between retries
                        val delayMs = (1000L * (1 shl retryCount))
                        withContext(Dispatchers.IO) { Thread.sleep(delayMs) }
                    }
                }
            }
        }
    }

    private suspend fun initializeSampleData() {
        if (dataInitPrefs.getBoolean(KEY_DATA_INITIALIZED, false)) {
            Timber.d("Sample data already initialized")
            return
        }

        withContext(Dispatchers.IO) {
            try {
                // Load sample UPSC questions with progress tracking
                sampleDataLoader.loadSampleUPSCQuestions()
                Timber.d("Loaded medium difficulty sample questions")

                sampleDataLoader.addMoreUPSCQuestions()
                Timber.d("Loaded easy difficulty sample questions")

                // Initialize syllabus data
                val syllabusInitialized = syllabusInitializer.initializeSyllabusIfNeeded(
                    forceReload = BuildConfig.DEBUG
                )

                if (syllabusInitialized) {
                    Timber.d("Successfully initialized syllabus from JSON")
                    markInitializationComplete()
                } else {
                    Timber.d("Syllabus was already initialized")
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to initialize sample data")
                throw e
            }
        }
    }

    private fun markInitializationComplete() {
        dataInitPrefs.edit()
            .putBoolean(KEY_DATA_INITIALIZED, true)
            .apply()
    }

    private fun handleInitializationFailure(error: Throwable) {
        Timber.e(error, "Critical initialization failure")

        // Clear initialization flag to force retry on next launch
        dataInitPrefs.edit()
            .putBoolean(KEY_DATA_INITIALIZED, false)
            .apply()

        // Clean up any partial data
        applicationScope.launch(Dispatchers.IO) {
            try {
                cleanupPartialInitialization()
            } catch (e: Exception) {
                Timber.e(e, "Failed to cleanup after initialization failure")
            }
        }
    }

    @VisibleForTesting
    suspend fun cleanupPartialInitialization() {
        withContext(Dispatchers.IO) {
            // Add cleanup logic here if needed
            // For example: clear partially loaded data, reset states, etc.
        }
    }
}