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
    private var pendingDeepLinkRoute by mutableStateOf<String?>(null)

    companion object;

    private fun extractDeepLinkRoute(intent: Intent?): String? {
        if (intent == null) return null
        return when {
            intent.getBooleanExtra("open_focus_timer", false) -> com.example.upscmate.ui.navigation.Screen.FocusTimer.route
            intent.getBooleanExtra("show_session_summary", false) -> com.example.upscmate.ui.navigation.Screen.Study.route
            intent.getStringExtra("destination") == "revision" -> com.example.upscmate.ui.navigation.Screen.RevisionTracker.route
            else -> null
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLinkRoute(intent)?.let { route ->
            pendingDeepLinkRoute = route
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingDeepLinkRoute = extractDeepLinkRoute(intent)

        // Initialize logging for debugging (avoid planting duplicate trees on recreation)
        if (BuildConfig.DEBUG && Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
            Timber.d("MainActivity onCreate - Debug logging enabled")
        }

        com.example.upscmate.util.syllabus.ProgressUtil.initialize(errorLogger)

        // Start initialization immediately but don't block UI thread
        initializeApp()

        setContent {
            val themeConfig by themeManager.themeConfig.collectAsStateWithLifecycle()
            val systemDarkTheme = isSystemInDarkTheme()

            LaunchedEffect(systemDarkTheme) {
                themeManager.updateSystemDarkMode(systemDarkTheme)
            }

            UPSCMateTheme(
                darkTheme = systemDarkTheme,
                themeType = themeConfig.themeType,
                dynamicColorEnabled = themeConfig.dynamicColorEnabled,
                amoledOptimized = themeConfig.amoledOptimized
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val hasAnsweredConsent by consentManager.hasAnsweredConsent.collectAsStateWithLifecycle()
                    val hasConsent by consentManager.hasUserConsented.collectAsStateWithLifecycle()

                    LaunchedEffect(hasAnsweredConsent) {
                        if (!hasAnsweredConsent && !showConsentDialog) {
                            showConsentDialog = true
                        }
                    }

                    LaunchedEffect(hasConsent) {
                        if (hasConsent) {
                            runCatching {
                                startService(Intent(this@MainActivity, HeartbeatService::class.java))
                            }.onFailure { e ->
                                Timber.w(e, "Unable to start HeartbeatService")
                            }
                        } else {
                            runCatching {
                                stopService(Intent(this@MainActivity, HeartbeatService::class.java))
                            }
                        }
                    }

                    if (showConsentDialog) {
                        ConsentDialog(onConsentResult = { consented ->
                            lifecycleScope.launch {
                                consentManager.setUserConsent(consented)
                                showConsentDialog = false
                                if (consented) {
                                    (application as UPSCMateApplication).initializeAnalyticsWithConsent()
                                } else {
                                    (application as UPSCMateApplication).disableAnalytics()
                                }
                            }
                        })
                    } else if (!isInitialized) {
                        SplashScreen(
                            onSplashFinished = {
                                isInitialized = true
                                Timber.d("Splash screen finished, showing main content")
                            }
                        )
                    } else {
                        MainScreen(
                            pendingDeepLinkRoute = pendingDeepLinkRoute,
                            onDeepLinkHandled = { pendingDeepLinkRoute = null }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        lifecycleScope.launch {
            if (BuildConfig.DEBUG && consentManager.hasUserConsented.first()) {
                val diagnosticResult = analyticsDebugHelper.runDiagnostics()
                Timber.d("Firebase Analytics Diagnostics: ${diagnosticResult.getSummary()}")
            }
        }

        lifecycleScope.launch {
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.recordUserPresence()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        lifecycleScope.launch {
            if (consentManager.hasUserConsented.first()) {
                analyticsManager.logEvent("session_start", null)
            }
        }
    }

    override fun onStop() {
        super.onStop()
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