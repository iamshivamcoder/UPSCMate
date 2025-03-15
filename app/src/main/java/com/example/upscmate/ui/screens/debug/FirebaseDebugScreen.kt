package com.example.upscmate.ui.screens.debug

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.upscmate.util.FirebaseConfigDiagnostics
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Debug screen to diagnose Firebase configuration issues
 * This should be accessible from a debug menu or through a hidden gesture in development builds
 */
@Composable
fun FirebaseDebugScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusMessage by remember { mutableStateOf("Tap a button to check Firebase status") }
    var isFirebaseInitialized by remember { mutableStateOf(false) }
    var isFirebaseAuthWorking by remember { mutableStateOf(false) }
    var configExists by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Firebase Configuration Diagnostics",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = statusMessage,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                try {
                    isFirebaseInitialized = try {
                        FirebaseApp.getInstance() != null
                    } catch (e: Exception) {
                        false
                    }
                    statusMessage = if (isFirebaseInitialized) {
                        "Firebase is initialized ✅"
                    } else {
                        "Firebase is NOT initialized ❌"
                    }
                } catch (e: Exception) {
                    statusMessage = "Error checking Firebase: ${e.message}"
                    Timber.e(e, "Error checking Firebase initialization")
                }
            }
        ) {
            Text("Check Firebase Initialization")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                try {
                    val auth = FirebaseAuth.getInstance()
                    isFirebaseAuthWorking = true
                    statusMessage = "Firebase Auth is working ✅"
                } catch (e: Exception) {
                    isFirebaseAuthWorking = false
                    statusMessage = "Firebase Auth error: ${e.message} ❌"
                    Timber.e(e, "Error checking Firebase Auth")
                }
            }
        ) {
            Text("Check Firebase Auth")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    statusMessage = "Running diagnostics..."
                    val fixed = FirebaseConfigDiagnostics.diagnoseAndFixFirebaseConfig(context)
                    statusMessage = if (fixed) {
                        "Firebase configuration fixed ✅"
                    } else {
                        "Could not fix Firebase configuration ❌"
                    }
                }
            }
        ) {
            Text("Run Firebase Diagnostics")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                statusMessage = "Manual initialization..."
                try {
                    if (!isFirebaseInitialized) {
                        // Try manual initialization
                        val options = com.google.firebase.FirebaseOptions.Builder()
                            .setProjectId("upsc-mate-b39bf")
                            .setApplicationId("1:238384318799:android:51b3d1cb65a3b73f762840")
                            .setApiKey("AIzaSyA_EXAMPLE_API_KEY_FOR_DEMO_PURPOSES_ONLY") // Replace with your actual API key from google-services.json
                            .build()
                        
                        try {
                            FirebaseApp.initializeApp(context, options)
                            statusMessage = "Manual initialization succeeded ✅"
                        } catch (e: Exception) {
                            statusMessage = "Manual initialization failed: ${e.message} ❌"
                            Timber.e(e, "Manual initialization failed")
                        }
                    } else {
                        statusMessage = "Firebase already initialized, no need for manual init"
                    }
                } catch (e: Exception) {
                    statusMessage = "Error: ${e.message}"
                }
            }
        ) {
            Text("Try Manual Initialization")
        }
    }
}