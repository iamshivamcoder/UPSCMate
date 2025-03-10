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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.ui.MainScreen
import com.example.upscmate.ui.screens.ContentRendererTestActivity
import com.example.upscmate.ui.screens.SplashScreen
import com.example.upscmate.ui.theme.UPSCMateTheme
import com.example.upscmate.util.Resource
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var firestoreRepository: FirestoreRepository
    
    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            UPSCMateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showSplash by remember { mutableStateOf(true) }
                    
                    if (showSplash) {
                        SplashScreen(onSplashFinished = {
                            showSplash = false
                            initializeApp()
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
                // Check if Firebase is initialized
                val isInitialized = FirebaseApp.getApps(this@MainActivity).isNotEmpty()
                Log.d(TAG, "Firebase Initialized: $isInitialized")
                
                // Initialize test user silently and wait for it to complete
                createTestUser()
                
                // Minimum splash screen display time for better user experience
                delay(1000)
                
                // For testing: Launch content renderer test activity after initialization
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "Debug build detected, setting up test activity launcher")
                    try {
                        val intent = Intent(this@MainActivity, ContentRendererTestActivity::class.java)
                        startActivity(intent)
                        Log.d(TAG, "Launched test activity")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to launch test activity", e)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "App initialization failed", e)
            }
        }
    }
    
    private fun createTestUser() {
        // Create a test user silently in the background
        val testUser = FirestoreUser(
            uid = "test_user_${System.currentTimeMillis()}",
            displayName = "Test User",
            email = "test@example.com",
            createdAt = Timestamp.now(),
            lastActive = Timestamp.now()
        )
        
        lifecycleScope.launch {
            try {
                val createResult = firestoreRepository.createUser(testUser)
                if (!createResult.isSuccess) {
                    Log.e(TAG, "Failed to create test user", (createResult as? Resource.Error)?.exception)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error creating test user", e)
            }
        }
    }
    
    private fun testFirestore() {
        Log.d(TAG, "Starting Firestore test")
        
        // Create a test user
        val testUser = FirestoreUser(
            uid = "test_user_${System.currentTimeMillis()}",
            displayName = "Test User",
            email = "test@example.com",
            createdAt = Timestamp.now(),
            lastActive = Timestamp.now()
        )
        
        Log.d(TAG, "Created test user object: $testUser")
        
        lifecycleScope.launch {
            try {
                Log.d(TAG, "Attempting to create user in Firestore")
                // Create user
                val createResult = firestoreRepository.createUser(testUser)
                if (createResult.isSuccess) {
                    Log.d(TAG, "Test user created successfully")
                    Toast.makeText(this@MainActivity, "Test user created!", Toast.LENGTH_SHORT).show()
                    
                    Log.d(TAG, "Starting to listen for user updates")
                    // Get user
                    firestoreRepository.getUserFlow(testUser.uid).collect { resource ->
                        when {
                            resource.isLoading -> {
                                Log.d(TAG, "Loading user data...")
                            }
                            resource.isSuccess -> {
                                val user = resource.getOrNull()
                                Log.d(TAG, "User data received: ${user?.displayName}")
                                // Break the flow after first successful receipt
                                return@collect
                            }
                            resource.isError -> {
                                val exception = resource as? Resource.Error
                                Log.e(TAG, "Error getting user: ${exception?.message}", exception?.exception)
                            }
                        }
                    }
                } else {
                    val error = (createResult as? Resource.Error)
                    Log.e(TAG, "Failed to create test user: ${error?.message}", error?.exception)
                    Toast.makeText(this@MainActivity, "Failed to create test user: ${error?.message}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error testing Firestore", e)
                Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}