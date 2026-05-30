package com.example.upscmate

import android.app.Application
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.upscmate.config.FirebaseAppCheckInitializer
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.util.UPSCSampleDataLoader
import com.example.upscmate.service.notification.RevisionNotificationWorker
import com.example.upscmate.util.AnalyticsManager
import com.example.upscmate.util.FirebaseAppCheckDiagnostic
import com.example.upscmate.util.consent.ConsentManager
import com.example.upscmate.util.syllabus.SyllabusInitializer
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named

@Suppress("DEPRECATION")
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
    lateinit var subjectRepository: SubjectRepository

    @Inject
    lateinit var analyticsManager: AnalyticsManager

    @Inject
    lateinit var consentManager: ConsentManager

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
        scheduleNotifications()
    }

    private fun setupLogging() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(com.example.upscmate.util.logging.CrashlyticsTree())
        }
    }

    private fun initializeFirebase() {
        applicationScope.launch {
            initializeFirebaseInternal()
        }
    }

    private suspend fun initializeFirebaseInternal() {
        try {
            com.google.firebase.FirebaseApp.initializeApp(this)

            // Only initialize analytics and set user ID if consent is given
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.setAnalyticsEnabled(true)
                val auth = Firebase.auth
                if (auth.currentUser != null) {
                    Timber.d("User is signed in with email: ${auth.currentUser?.email}")
                    analyticsManager.setUserId(auth.currentUser?.uid ?: "")
                    analyticsManager.setUserProperty("is_authenticated", "true")
                }
            } else {
                analyticsManager.setAnalyticsEnabled(false)
            }

            firebaseAppCheckInitializer.initialize()
            val diagnosticReport = FirebaseAppCheckDiagnostic.runDiagnostic()
            Timber.d("Firebase App Check diagnostic: ${diagnosticReport.toString()}")
            if (!diagnosticReport.isSuccessful()) {
                Timber.e("Firebase AppCheck diagnostic failed: ${diagnosticReport.getSummary()}")
            }

            Timber.d("Firebase core initialization complete.") // Changed log message
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Firebase: ${e.message}")
            // Even if Firebase init fails, we log it, but only if analytics is enabled.
            if (consentManager.hasUserConsented.first()) {
                 analyticsManager.setUserProperty("firebase_init_error", "true")
            }
            try {
                val report = FirebaseAppCheckDiagnostic.runDiagnostic()
                Timber.d(report.toString())
                Timber.d("Firebase diagnostics completed with status: ${report.getSummary()}")
            } catch (diagError: Exception) {
                Timber.e(diagError, "Error running Firebase diagnostics")
            }
        }
    }

    // Public method to explicitly enable analytics after consent
    fun initializeAnalyticsWithConsent() {
        applicationScope.launch {
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.setAnalyticsEnabled(true)
                // Set user ID again in case it was not set during initial Firebase init
                val auth = Firebase.auth
                if (auth.currentUser != null) {
                    analyticsManager.setUserId(auth.currentUser?.uid ?: "")
                    analyticsManager.setUserProperty("is_authenticated", "true")
                }
            }
        }
    }

    // Public method to explicitly disable analytics
    fun disableAnalytics() {
        analyticsManager.setAnalyticsEnabled(false)
        analyticsManager.setUserId("") // Clear user ID on opt-out
        analyticsManager.setUserProperty("is_authenticated", "false")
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
                subjectRepository.ensureMainsSubjectsExist()
                Timber.d("Required mains subjects verified")

                // Check if topics exist in the database
                val topicCount = AppDatabase.getInstance(this@UPSCMateApplication)
                    .topicDao()
                    .getTopicCount()
                
                if (topicCount == 0) {
                    Timber.w("No topics found in database! Attempting syllabus data recovery...")
                    // Call the emergency recovery function to reload missing syllabus data
                    AppDatabase.recoverSyllabusData(this@UPSCMateApplication)
                    
                    // Force syllabus initialization
                    syllabusInitializer.initializeSyllabusIfNeeded(forceReload = true)
                    
                    // Verify recovery was successful
                    val newTopicCount = AppDatabase.getInstance(this@UPSCMateApplication)
                        .topicDao()
                        .getTopicCount()
                    
                    if (newTopicCount > 0) {
                        Timber.d("Syllabus recovery successful! Loaded $newTopicCount topics")
                        if (consentManager.hasUserConsented.first()) {
                            analyticsManager.setUserProperty("syllabus_recovered", "true")
                        }
                    } else {
                        Timber.e("Syllabus recovery failed! Still have 0 topics")
                        if (consentManager.hasUserConsented.first()) {
                            analyticsManager.setUserProperty("syllabus_recovery_failed", "true")
                        }
                    }
                } else {
                    Timber.d("Found $topicCount topics in the database")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error ensuring mains subjects: ${e.message}")
            }
        }
    }

    private suspend fun initializeSampleData() {
        if (dataInitPrefs.getBoolean(KEY_DATA_INITIALIZED, false)) {
            Timber.d("Sample data already initialized")
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.setUserProperty("app_data_initialized", "true")
            }
            return
        }

        withContext(Dispatchers.IO) {
            try {
                // Ensure all required mains subjects exist
                try {
                    subjectRepository.ensureMainsSubjectsExist()
                    Timber.d("Verified mains subjects exist in database")
                } catch (e: Exception) {
                    Timber.e(e, "Error ensuring mains subjects: ${e.message}")
                }
                
                // Only load sample questions in DEBUG mode to avoid test data in production
                if (BuildConfig.DEBUG) {
                    // Load sample UPSC questions with progress tracking
                    sampleDataLoader.loadSampleUPSCQuestions()
                    Timber.d("Loaded medium difficulty sample questions")
                    
                    sampleDataLoader.addMoreUPSCQuestions()
                    Timber.d("Loaded easy difficulty sample questions")
                } else {
                    Timber.d("Skipping sample questions in production build")
                }

                // Initialize syllabus data
                val syllabusInitialized = syllabusInitializer.initializeSyllabusIfNeeded(
                    forceReload = BuildConfig.DEBUG
                )

                if (syllabusInitialized) {
                    Timber.d("Successfully initialized syllabus from JSON")
                    markInitializationComplete()
                } else {
                    if (consentManager.hasUserConsented.first()) {
                        analyticsManager.setUserProperty("syllabus_initialized", "already_done")
                    }
                    Timber.d("Syllabus was already initialized")
                }
                if (consentManager.hasUserConsented.first()) {
                    analyticsManager.setUserProperty("app_data_initialized", "true")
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

    /**
     * Schedule periodic notifications for revisions using WorkManager
     */
    private fun scheduleNotifications() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val revisionWorkRequest = PeriodicWorkRequestBuilder<RevisionNotificationWorker>(
                1, TimeUnit.DAYS, // Run daily
                15, TimeUnit.MINUTES // With 15 minutes of flex time
            )
            .setConstraints(constraints)
            .build()
            
            // Enqueue the work request
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "revision_notifications",
                ExistingPeriodicWorkPolicy.KEEP, // Keep existing if already scheduled
                revisionWorkRequest
            )
            
            Timber.d("Scheduled daily revision notifications")
        } catch (e: Exception) {
            Timber.e(e, "Failed to schedule notifications")
        }
    }
}
