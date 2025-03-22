package com.example.upscmate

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
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.ui.MainScreen
import com.example.upscmate.ui.screens.splash.SplashScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.util.Resource
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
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
                        MainScreen(authRepository = authRepository)
                    }
                }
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
    
    private fun createTestUser() {
        lifecycleScope.launch {
            try {
                val testUser = FirestoreUser(
                    uid = "test_user_${System.currentTimeMillis()}",
                    displayName = "Test User",
                    email = "test@example.com",
                    createdAt = Timestamp.now(),
                    lastActive = Timestamp.now()
                )
                
                when (val result = firestoreRepository.createUser(testUser)) {
                   is Resource.Error -> Timber.e(result.exception, "Failed to create test user")
                   else -> { /* Success */ }
               }
            } catch (e: Exception) {
               Timber.e(e, "Error creating test user")
           }
       }
   }
}