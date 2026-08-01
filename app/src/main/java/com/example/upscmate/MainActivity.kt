package com.example.upscmate

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.service.FocusTimerService
import com.example.upscmate.service.HeartbeatService
import com.example.upscmate.ui.MainScreen
import com.example.upscmate.ui.components.common.dialogs.ConsentDialog
import com.example.upscmate.ui.screens.splash.SplashScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.util.AnalyticsManager
import com.example.upscmate.util.FirebaseAnalyticsDebugHelper
import com.example.upscmate.util.consent.ConsentManager
import com.google.firebase.FirebaseApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Suppress("DEPRECATION")
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var firestoreRepository: FirestoreRepository

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var themeManager: ThemeManager

    @Inject
    lateinit var analyticsManager: AnalyticsManager

    @Inject
    lateinit var analyticsDebugHelper: FirebaseAnalyticsDebugHelper

    @Inject
    lateinit var errorLogger: ErrorLogger

    @Inject
    lateinit var studyRepository: StudyRepository

    @Inject
    lateinit var userManager: com.example.upscmate.data.manager.UserManager

    @Inject
    lateinit var consentManager: ConsentManager

    private var isInitialized by mutableStateOf(false)
    private var showConsentDialog by mutableStateOf(false)

    companion object;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize logging for debugging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.d("MainActivity onCreate - Debug logging enabled")
        }

        // Start heartbeat service to maintain online presence
        startService(Intent(this, HeartbeatService::class.java))

        com.example.upscmate.util.syllabus.ProgressUtil.initialize(errorLogger)

        // Start initialization immediately but don't block UI thread
        initializeApp()

        // Automatically start a study session when the app launches, but only after user is authenticated
        lifecycleScope.launch {
            // Wait for a valid userId (non-default, non-null)
            var userId = userManager.userIdForDatabase ?: 1L // Provide default non-nullable value
            var attempts = 0
            while ((userId == 0L || userId == 1L) && attempts < 20) { // 0L/1L are likely defaults
                Timber.d("[SessionCreation] Waiting for valid userId, current=$userId (attempt $attempts)")
                kotlinx.coroutines.delay(200)
                userId = userManager.userIdForDatabase ?: 1L // Provide default non-nullable value
                attempts++
            }
            Timber.d("[SessionCreation] Using userId=$userId for session creation after $attempts attempts")
            val session = com.example.upscmate.data.database.entity.study.StudySessionEntity(
                userId = userId,
                startTime = System.currentTimeMillis(),
                duration = 0, // Duration will be updated in real time
                sessionType = com.example.upscmate.data.database.entity.study.SessionType.FOCUS
            )
            val startSessionResult = studyRepository.startSession(session, topicIds = emptyList())
            val sessionIdResult: com.example.upscmate.data.model.Result<Long> = when (startSessionResult) {
                is com.example.upscmate.data.model.Result.Success -> {
                    // Handle nullable data by providing a default value or handling null case
                    val sessionId = startSessionResult.data
                    com.example.upscmate.data.model.Result.Success(sessionId)
                }
                is com.example.upscmate.data.model.Result.Error -> {
                    com.example.upscmate.data.model.Result.Error(startSessionResult.exception)
                }
                is com.example.upscmate.data.model.Result.Loading -> {
                    com.example.upscmate.data.model.Result.Loading
                }
            }


            Timber.d("[SessionCreation] Session creation result: $sessionIdResult for userId=$userId")

            // Real-time session duration update
            if (sessionIdResult is com.example.upscmate.data.model.Result.Success<*>) {
                val sessionId = (sessionIdResult as com.example.upscmate.data.model.Result.Success<Long>).data
                var duration = 0
                launch {
                    while (true) {
                        kotlinx.coroutines.delay(1000)
                        duration++
                        val updatedSession = session.copy(sessionId = sessionId, duration = duration)
                        studyRepository.updateSession(updatedSession)
                        Timber.d("[SessionCreation] Session duration updated: $duration seconds for sessionId=$sessionId")
                    }
                }
            }
        }

        // Handle back button press
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isFocusTimerServiceRunning()) {
                    // Show dialog warning about exiting with active timer
                    val dialog = android.app.AlertDialog.Builder(this@MainActivity)
                        .setTitle("Focus Timer Running")
                        .setMessage("Leaving the app will be recorded as a focus break. Are you sure you want to exit?")
                        .setPositiveButton("Stay Focused") { dialog, _ ->
                            dialog.dismiss()
                        }
                        .setNegativeButton("Exit Anyway") { dialog, _ ->
                            dialog.dismiss()
                            finish() // Close the activity
                        }
                        .setCancelable(false)
                        .create()

                    dialog.show()
                } else {
                    finish() // Close the activity
                }
            }
        })

        setContent {
            // Observe theme state from ThemeManager
            val themeConfig by themeManager.themeConfig.collectAsStateWithLifecycle()
            val isDarkTheme by themeManager.isDarkTheme.collectAsStateWithLifecycle()

            UPSCMateTheme(
                darkTheme = isDarkTheme,
                themeType = themeConfig.themeType
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val hasConsent by consentManager.hasUserConsented.collectAsStateWithLifecycle()

                    if (!hasConsent && !showConsentDialog) {
                        // If no consent and dialog not yet shown, show it
                        showConsentDialog = true
                    }

                    if (showConsentDialog) {
                        ConsentDialog(onConsentResult = { consented ->
                            lifecycleScope.launch { // Launch a coroutine to call suspend function
                                consentManager.setUserConsent(consented)
                                showConsentDialog = false
                                // Re-initialize analytics based on new consent
                                if (consented) {
                                    (application as UPSCMateApplication).initializeAnalyticsWithConsent()
                                } else {
                                    (application as UPSCMateApplication).disableAnalytics()
                                }
                            }
                        })
                    } else if (!isInitialized) {
                        SplashScreen(
                            // Fix function signature to match expected () -> Unit
                            onSplashFinished = {
                                // Only mark as initialized when splash animation completes
                                isInitialized = true
                                Timber.d("Splash screen finished, showing main content")
                            }
                        )
                    } else {
                        MainScreen()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Run diagnostics on Firebase Analytics if consented
        lifecycleScope.launch {
            if (BuildConfig.DEBUG && consentManager.hasUserConsented.first()) {
                val diagnosticResult = analyticsDebugHelper.runDiagnostics()
                Timber.d("Firebase Analytics Diagnostics: ${diagnosticResult.getSummary()}")
            }
        }

        // Record user presence when app comes to foreground if consented
        lifecycleScope.launch {
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.recordUserPresence()
            }
        }
    }

    override fun onStart() {
        super.onStart()

        // Log session start if consented
        lifecycleScope.launch {
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.logEvent("session_start", null)
            }
        }
    }

    override fun onStop() {
        super.onStop()

        // Log session end if consented
        lifecycleScope.launch {
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.logEvent("session_end", null)
            }
        }
    }

    private fun isFocusTimerServiceRunning(): Boolean {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        return manager.getRunningServices(Integer.MAX_VALUE)
            .any { it.service.className == FocusTimerService::class.java.name }
    }

    private fun initializeApp() {
        lifecycleScope.launch {
            try {
                FirebaseApp.initializeApp(this@MainActivity)

                // Test user creation disabled to prevent permission errors
                // if (BuildConfig.DEBUG) {
                //     createTestUser()
                // }
            } catch (e: Exception) {
                Timber.e(e, "App initialization failed")
                errorLogger.logError(e)
            }
        }
    }
}