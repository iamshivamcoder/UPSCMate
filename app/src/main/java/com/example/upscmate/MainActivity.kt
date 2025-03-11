package com.example.upscmate

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.ui.MainScreen
import com.example.upscmate.ui.screens.SplashScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import com.example.upscmate.util.Resource
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var firestoreRepository: FirestoreRepository
    
    private var isInitialized by mutableStateOf(false)
    
    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Start initialization immediately
        initializeApp()
        
        setContent {
            UPSCMateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isInitialized) {
                        SplashScreen(onSplashFinished = {
                            // This lambda is not needed anymore
                        })
                    } else {
                        MainScreen()
                    }
                }
            }
        }
    }
    
    private fun initializeApp() {
        lifecycleScope.launch {
            try {
                FirebaseApp.initializeApp(this@MainActivity)
                
                if (BuildConfig.DEBUG) {
                    createTestUser()
                }
                
                isInitialized = true
            } catch (e: Exception) {
                Log.e(TAG, "App initialization failed", e)
                // Let the splash screen continue anyway
                isInitialized = true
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
                   is Resource.Error -> Log.e(TAG, "Failed to create test user", result.exception)
                   else -> { /* Success */ }
               }
            } catch (e: Exception) {
               Log.e(TAG, "Error creating test user", e)
           }
       }
   }
}