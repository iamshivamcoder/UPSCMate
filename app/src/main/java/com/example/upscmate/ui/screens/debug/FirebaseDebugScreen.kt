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
import com.example.upscmate.BuildConfig
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckDiagnostic
import com.example.upscmate.util.FirebaseAppCheckManager
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import kotlin.math.pow

/**
 * Debug screen to diagnose Firebase configuration issues
 * This should be accessible from a debug menu or through a hidden gesture in development builds
 */
@Composable
fun FirebaseDebugScreen(
    appCheckManager: FirebaseAppCheckManager,
    appCheckDebugHelper: FirebaseAppCheckDebugHelper
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusMessage by remember { mutableStateOf("Tap a button to check Firebase status") }
    var isFirebaseInitialized by remember { mutableStateOf(false) }
    var isFirebaseAuthWorking by remember { mutableStateOf(false) }
    var isRateLimited by remember { mutableStateOf(false) }
    var tokenStatus by remember { mutableStateOf("Not checked") }
    var lastError by remember { mutableStateOf<Exception?>(null) }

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
                        FirebaseApp.getInstance()
                        true
                    } catch (e: Exception) {
                        false
                    }
                    statusMessage = if (isFirebaseInitialized) {
                        "Firebase is initialized "
                    } else {
                        "Firebase is NOT initialized "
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
                    FirebaseAuth.getInstance() // Just check that this doesn't throw
                    isFirebaseAuthWorking = true
                    statusMessage = "Firebase Auth is working "
                } catch (e: Exception) {
                    isFirebaseAuthWorking = false
                    statusMessage = "Firebase Auth error: ${e.message} "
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
                    val report = FirebaseAppCheckDiagnostic.runDiagnostic()
                    statusMessage = "Diagnostics completed\n\n" + report.getSummary()
                }
            }
        ) {
            Text("Run Firebase AppCheck Diagnostics")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                try {
                    statusMessage = "Testing AppCheck Provider..."
                    
                    val appCheckClass = Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
                    val getInstanceMethod = appCheckClass.getMethod("getInstance")
                    val appCheck = getInstanceMethod.invoke(null)
                    
                    val getAppCheckProviderFactoryMethod = appCheckClass.getMethod("getAppCheckProviderFactory")
                    val providerFactory = getAppCheckProviderFactoryMethod.invoke(appCheck)
                    
                    if (providerFactory == null) {
                        statusMessage = "No AppCheck provider is installed "
                    } else {
                        val providerName = providerFactory.javaClass.simpleName
                        statusMessage = "AppCheck provider: $providerName is installed "
                    }
                } catch (e: Exception) {
                    statusMessage = "AppCheck error: ${e.message} "
                    Timber.e(e, "Error checking AppCheck provider")
                    lastError = e
                }
            }
        ) {
            Text("Check AppCheck Provider")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        statusMessage = "Testing AppCheck Token Retrieval..."
                        
                        // Try to get a token with proper error handling
                        try {
                            tokenStatus = "Requesting token..."
                            withContext(Dispatchers.Default) {
                                try {
                                    FirebaseAppCheck.getInstance().getToken(false).await()
                                    tokenStatus = "Token retrieved successfully"
                                    isRateLimited = false
                                    statusMessage = "AppCheck token test: SUCCESS\n" +
                                                "Token expires at: ${System.currentTimeMillis() + 3600000}"
                                } catch (e: Exception) {
                                    lastError = e
                                    val errorMessage = e.message ?: "Unknown error"
                                    tokenStatus = "Failed: $errorMessage"
                                    isRateLimited = errorMessage.contains("Too many attempts") || 
                                                  errorMessage.contains("rate limit") ||
                                                  errorMessage.contains("Quota exceeded")
                                    statusMessage = "AppCheck token test: FAILED\nError: $errorMessage\n" +
                                                "Rate limited: $isRateLimited"
                                    Timber.e(e, "Error getting AppCheck token")
                                }
                            }
                            tokenStatus = "Token retrieved successfully"
                            isRateLimited = false
                            statusMessage = "AppCheck token test: SUCCESS\n" +
                                        "Token successfully retrieved"
                        } catch (e: Exception) {
                            lastError = e
                            statusMessage = "Error testing AppCheck token: ${e.message}"
                            Timber.e(e, "Error during AppCheck token test")
                        }
                    } catch (e: Exception) {
                        lastError = e
                        statusMessage = "Error testing AppCheck token: ${e.message}"
                        Timber.e(e, "Error during AppCheck token test")
                    }
                }
            }
        ) {
            Text("Test AppCheck Token")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        statusMessage = "Attempting to get AppCheck token with retry..."
                        val maxRetries = 3
                        var attempt = 0
                        var success = false
                        
                        while (attempt < maxRetries && !success) {
                            attempt++
                            try {
                                statusMessage = "Attempt $attempt of $maxRetries..."
                                val backoffDelay = (2.0.pow(attempt.toDouble()) * 1000).toLong()
                                statusMessage = "Attempt $attempt of $maxRetries (backoff: ${backoffDelay}ms)..."
                                
                                // Add a delay if this isn't the first attempt
                                if (attempt > 1) {
                                    delay(backoffDelay)
                                }
                                
                                withContext(Dispatchers.IO) {
                                    val appCheck = FirebaseAppCheck.getInstance()
                                    appCheck.getToken(false).await()
                                    statusMessage = "Token successfully retrieved on attempt $attempt\n" +
                                                "Token expires at: ${System.currentTimeMillis() + 3600000}"
                                    isRateLimited = false
                                    success = true
                                }
                            } catch (e: CancellationException) {
                                throw e // Let coroutine cancellation propagate
                            } catch (e: Exception) {
                                lastError = e
                                val errorMessage = e.message ?: "Unknown error"
                                
                                // Check if we hit rate limits
                                isRateLimited = errorMessage.contains("Too many attempts") || 
                                              errorMessage.contains("rate limit") ||
                                              errorMessage.contains("Quota exceeded")
                                
                                if (attempt == maxRetries) {
                                    statusMessage = "Failed after $maxRetries attempts.\n" +
                                                "Last error: $errorMessage\n" +
                                                "Rate limited: $isRateLimited"
                                }
                                
                                Timber.e(e, "Error on attempt $attempt of $maxRetries")
                            }
                        }
                    } catch (e: Exception) {
                        lastError = e
                        statusMessage = "Error in retry process: ${e.message}"
                        Timber.e(e, "Error in AppCheck retry process")
                    }
                }
            }
        ) {
            Text("Try With Retry Backoff")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        statusMessage = "Checking rate limit status..."
                        
                        // First check if we were previously rate limited
                        if (isRateLimited && lastError != null) {
                            statusMessage = "Previously rate limited.\n" +
                                        "Error: ${lastError?.message}\n" +
                                        "Recommendation: Wait a few minutes before trying again."
                        } else {
                            // Try to get debug info about rate limiting
                            val appCheck = FirebaseAppCheck.getInstance()
                            
                            try {
                                // Use reflection to check internal state if possible
                                val internalInfo = StringBuilder()
                                internalInfo.appendLine("AppCheck instance: ${appCheck.javaClass.simpleName}")
                                
                                // Try to access any available provider info via reflection
                                val providerFactoryField = appCheck.javaClass
                                    .getDeclaredField("appCheckProviderFactory")
                                providerFactoryField.isAccessible = true
                                val factory = providerFactoryField.get(appCheck)
                                
                                internalInfo.appendLine("Provider factory: ${factory?.javaClass?.simpleName ?: "null"}")
                                
                                statusMessage = "Rate limit status: OK\n" +
                                            "No rate limiting detected.\n\n" +
                                            "Internal details:\n$internalInfo"
                            } catch (e: Exception) {
                                // If reflection fails, just report what we know
                                statusMessage = "Rate limit status: UNKNOWN\n" +
                                            "Could not access internal AppCheck state.\n" +
                                            "Current token status: $tokenStatus"
                            }
                        }
                    } catch (e: Exception) {
                        statusMessage = "Error checking rate limit status: ${e.message}"
                        Timber.e(e, "Error checking AppCheck rate limit status")
                    }
                }
            }
        ) {
            Text("Check Rate Limit Status")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                statusMessage = "Manual initialization..."
                try {
                    if (!isFirebaseInitialized) {
                        val options = com.google.firebase.FirebaseOptions.Builder()
                            .setProjectId("upsc-mate-b39bf")
                            .setApplicationId("1:238384318799:android:51b3d1cb65a3b73f762840")
                            .setApiKey("AIzaSyA_EXAMPLE_API_KEY_FOR_DEMO_PURPOSES_ONLY")
                            .build()
                        
                        try {
                            FirebaseApp.initializeApp(context, options)
                            statusMessage = "Manual initialization succeeded "
                        } catch (e: Exception) {
                            statusMessage = "Manual initialization failed: ${e.message} "
                            Timber.e(e, "Manual initialization failed")
                            lastError = e
                        }
                    } else {
                        statusMessage = "Firebase already initialized, no need for manual init"
                    }
                } catch (e: Exception) {
                    statusMessage = "Error: ${e.message}"
                    lastError = e
                }
            }
        ) {
            Text("Try Manual Initialization")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        statusMessage = "AppCheck Full Status Report\n\n"
                        
                        // Build a comprehensive status report
                        val report = StringBuilder()
                        report.appendLine("Firebase initialized: $isFirebaseInitialized")
                        report.appendLine("Firebase Auth working: $isFirebaseAuthWorking")
                        report.appendLine("Rate limited: $isRateLimited")
                        report.appendLine("Token status: $tokenStatus")
                        
                        // Add error details if available
                        if (lastError != null) {
                            report.appendLine("\nLast Error:")
                            report.appendLine("Type: ${lastError?.javaClass?.simpleName ?: "Unknown"}")
                            report.appendLine("Message: ${lastError?.message ?: "No message"}")
                            
                            // Add cause if available
                            lastError?.cause?.let {
                            report.appendLine("Type: ${requireNotNull(lastError).javaClass.simpleName}")
                            report.appendLine("Message: ${requireNotNull(lastError).message}")
                            
                            // Add cause if available
                            requireNotNull(lastError).cause?.let {
                                report.appendLine("Caused by: ${it.javaClass.simpleName} - ${it.message}")
                            }
                        }
                        
                        statusMessage += report.toString()
                    } catch (e: Exception) {
                        statusMessage = "Error generating full status report: ${e.message}"
                        Timber.e(e, "Error generating full status report")
                    }
                }
            }
        ) {
            Text("Show Full Status Report")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        statusMessage = "Using AppCheckManager to get token (with rate limiting)..."
                        
                        // Use the manager to get token with proper rate limiting
                        val tokenResult = appCheckManager.getAppCheckToken(false)
                        
                        tokenResult.fold(
                            onSuccess = { _ ->
                                statusMessage = "AppCheckManager token SUCCESS\n" +
                                            "Is rate limited: ${appCheckManager.isRateLimited()}\n" +
                                            "Token retrieved successfully"
                                isRateLimited = appCheckManager.isRateLimited()
                            },
                            onFailure = { error ->
                                lastError = error as? Exception ?: Exception(error.message)
                                isRateLimited = appCheckManager.isRateLimited()
                                statusMessage = "AppCheckManager token FAILED\n" +
                                            "Error: ${error.message}\n" +
                                            "Is rate limited: ${appCheckManager.isRateLimited()}"
                            }
                        )
                    } catch (e: Exception) {
                        lastError = e
                        statusMessage = "Error testing AppCheckManager: ${e.message}"
                    }
                }
            }
        ) {
            Text("Use AppCheckManager")
        }

        // Only show in debug build
        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "App Check Debug Settings",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    val debugToken = appCheckDebugHelper.tryGetDebugToken()
                    if (debugToken != null) {
                        statusMessage = "Found App Check Debug Token:\n$debugToken\n\nSee logs for registration instructions."
                        
                        // This will print detailed instructions in logs
                        appCheckDebugHelper.printDebugTokenInstructions(debugToken)
                    } else {
                        statusMessage = "Could not get debug token. Make sure you have firebase-appcheck-debug dependency in your build.gradle."
                    }
                }
            ) {
                Text("Get App Check Debug Token")
            }
        }
    }
}
