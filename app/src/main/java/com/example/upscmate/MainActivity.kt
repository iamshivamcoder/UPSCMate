package com.example.upscmate

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.service.FocusTimerService
import com.example.upscmate.service.HeartbeatService
import com.example.upscmate.ui.MainScreen
import com.example.upscmate.ui.screens.splash.SplashScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.util.AnalyticsManager
import com.example.upscmate.util.FirebaseAnalyticsDebugHelper
import com.google.firebase.FirebaseApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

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

    private var isInitialized by mutableStateOf(false)

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize logging for debugging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.d("MainActivity onCreate - Debug logging enabled")
        }

        // Log app open for Firebase Analytics
        analyticsManager.logAppOpen()
        // Explicitly record user presence at app start
        analyticsManager.recordUserPresence()

        // In debug builds, enable analytics debug mode to help troubleshoot presence issues
        if (BuildConfig.DEBUG) {
            analyticsDebugHelper.enableDebugMode()
        }

        // Start heartbeat service to maintain online presence
        startService(Intent(this, HeartbeatService::class.java))

        setupAnalytics()

        // Start initialization immediately but don't block UI thread
        initializeApp()

        setContent {
            // Observe theme state from ThemeManager
            val themeConfig by themeManager.themeConfig.collectAsState()
            val isDarkTheme by themeManager.isDarkTheme.collectAsState()

            UPSCMateTheme(
                darkTheme = isDarkTheme,
                themeType = themeConfig.themeType,
                eyeComfortEnabled = themeConfig.eyeComfortLevel != com.example.upscmate.ui.theme.config.EyeComfortLevel.OFF
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Always show splash screen first for a consistent experience
                    if (!isInitialized) {
                        SplashScreen(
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

        // Run diagnostics on Firebase Analytics
        if (BuildConfig.DEBUG) {
            val diagnosticResult = analyticsDebugHelper.runDiagnostics()
            Timber.d("Firebase Analytics Diagnostics: ${diagnosticResult.getSummary()}")
        }

        // Record user presence when app comes to foreground
        analyticsManager.recordUserPresence()
    }

    override fun onStart() {
        super.onStart()

        // Log session start
        analyticsManager.logEvent("session_start", null)
    }

    override fun onStop() {
        super.onStop()

        // Log session end
        analyticsManager.logEvent("session_end", null)
    }

    override fun onBackPressed() {
        if (isFocusTimerServiceRunning()) {
            // Show dialog warning about exiting with active timer
            val dialog = android.app.AlertDialog.Builder(this)
                .setTitle("Focus Timer Running")
                .setMessage("Leaving the app will be recorded as a focus break. Are you sure you want to exit?")
                .setPositiveButton("Stay Focused") { dialog, _ -> 
                    dialog.dismiss() 
                }
                .setNegativeButton("Exit Anyway") { dialog, _ ->
                    dialog.dismiss()
                    super.onBackPressed()
                }
                .setCancelable(false)
                .create()
            
            dialog.show()
        } else {
            super.onBackPressed()
        }
    }

    private fun isFocusTimerServiceRunning(): Boolean {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return manager.getRunningServices(Int.MAX_VALUE)
            .any { it.service.className == FocusTimerService::class.java.name }
    }

    private fun setupAnalytics() {
        lifecycleScope.launch {
            try {
                // Get current user ID if available
                val currentUserId = authRepository.getCurrentUserId()

                if (currentUserId != null) {
                    // Set user ID in analytics
                    analyticsManager.setUserId(currentUserId)

                    // Get user profile data from Flow (first emission)
                    authRepository.currentUserFlow.collect { userProfile ->
                        if (userProfile == null) return@collect

                        // Set common user properties
                        userProfile.name.let { name ->
                            analyticsManager.setUserProperty("display_name", name)
                        }
                        userProfile.email.let { email ->
                            analyticsManager.setUserProperty(
                                "email_domain",
                                email.split("@").getOrNull(1) ?: ""
                            )
                        }

                        // After setting properties once, we can stop collecting
                        // by returning from this collect scope
                        return@collect
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to setup analytics")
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
            }
        }
    }
}