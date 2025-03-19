package com.example.upscmate

import android.app.Application
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import com.example.upscmate.BuildConfig
import com.example.upscmate.data.util.UPSCSampleDataLoader
import com.example.upscmate.util.FirebaseAppCheckDiagnostic
import com.example.upscmate.config.FirebaseAppCheckInitializer
import com.example.upscmate.data.repository.syllabus.MainsSubjectRepository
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

    @Inject
    lateinit var firebaseAppCheckInitializer: FirebaseAppCheckInitializer

    @Inject
    lateinit var mainsSubjectRepository: MainsSubjectRepository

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
            firebaseAppCheckInitializer.initialize()
            val diagnosticReport = FirebaseAppCheckDiagnostic.runDiagnostic(this)
            Timber.d(diagnosticReport.toString())
            if (!diagnosticReport.isSuccessful()) {
                Timber.e("Firebase AppCheck diagnostic failed: ${diagnosticReport.getSummary()}")
            }
            val auth = Firebase.auth
            val firestore = Firebase.firestore

            if (auth.currentUser != null) {
                Timber.d("User is signed in with email: ${auth.currentUser?.email}")
            }

            val settings = com.google.firebase.firestore.FirebaseFirestoreSettings.Builder()
                .setCacheSizeBytes(com.google.firebase.firestore.FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                .build()
            firestore.firestoreSettings = settings

            Timber.d("Firebase initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Firebase: ${e.message}")
            try {
                val report = FirebaseAppCheckDiagnostic.runDiagnostic(this)
                Timber.d(report.toString())
                Timber.d("Firebase diagnostics completed with status: ${report.getSummary()}")
            } catch (diagError: Exception) {
                Timber.e(diagError, "Error running Firebase diagnostics")
            }
        }
    }

    private fun initializeApplicationData() {
        applicationScope.launch {
            var retryCount = 0
            var initialized = false

            while (!initialized && retryCount < MAX_INIT_RETRIES) {
                try {
                    // Verify database is correctly set up first
                    verifyDatabaseSetup()
                    
                    // Then proceed with regular initialization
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
    
    /**
     * Verifies that the database is set up correctly
     * This ensures that critical tables like subjects are created and populated
     */
    private suspend fun verifyDatabaseSetup() {
        withContext(Dispatchers.IO) {
            Timber.d("Verifying database setup...")
            
            try {
                // First ensure all required mains subjects exist
                mainsSubjectRepository.ensureMainsSubjectsExist()
                Timber.d("Required mains subjects verified")
            } catch (e: Exception) {
                Timber.e(e, "Error ensuring mains subjects: ${e.message}")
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
                // Ensure all required mains subjects exist
                try {
                    mainsSubjectRepository.ensureMainsSubjectsExist()
                    Timber.d("Verified mains subjects exist in database")
                } catch (e: Exception) {
                    Timber.e(e, "Error ensuring mains subjects: ${e.message}")
                }
                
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