package com.example.upscmate

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.study.StudyRepository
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

        // Initialize logging for debugging (avoid planting duplicate trees on recreation)
        if (BuildConfig.DEBUG && Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
            Timber.d("MainActivity onCreate - Debug logging enabled")
        }

        // Start heartbeat service safely (can throw IllegalStateException on Android 8+ if backgrounded)
        runCatching {
            startService(Intent(this, HeartbeatService::class.java))
        }.onFailure { e ->
            Timber.w(e, "Unable to start HeartbeatService")
        }

        com.example.upscmate.util.syllabus.ProgressUtil.initialize(errorLogger)

        // Start initialization immediately but don't block UI thread
        initializeApp()

        // Let Compose NavHost handle back navigation across screens; root timer exit warning lives in MainScreen.

        setContent {
            // Observe theme state from ThemeManager
            val themeConfig by themeManager.themeConfig.collectAsStateWithLifecycle()
            val systemDarkTheme = isSystemInDarkTheme()

            UPSCMateTheme(
                darkTheme = systemDarkTheme,
                themeType = themeConfig.themeType
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val hasConsent by consentManager.hasUserConsented.collectAsStateWithLifecycle()

                    LaunchedEffect(hasConsent) {
                        if (!hasConsent && !showConsentDialog) {
                            showConsentDialog = true
                        }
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