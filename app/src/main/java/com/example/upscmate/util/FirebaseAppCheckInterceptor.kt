package com.example.upscmate.util

import android.content.pm.PackageManager
import android.util.Base64
import com.example.upscmate.BuildConfig
import com.google.firebase.appcheck.AppCheckTokenResult
import com.google.firebase.appcheck.internal.DefaultAppCheckTokenResult
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.Response
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicBoolean
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import timber.log.Timber

/**
 * OkHttp Interceptor that adds Firebase AppCheck tokens to outgoing requests
 * when they're going to Firebase APIs.
 */
@Singleton
class FirebaseAppCheckInterceptor @Inject constructor(
    private val appCheckManager: FirebaseAppCheckManager
) : Interceptor {
    // Flag to track if we've encountered the security exception
    private val securityExceptionEncountered = AtomicBoolean(false)
    // Flag to use alternate token strategy after security exception
    private val useDirectTokenMode = AtomicBoolean(false)
    // Placeholder token for when we can't get a real one
    private val placeholderToken = createPlaceholderToken()
    // Keep track of API calls to avoid spam
    private var lastApiCallTime = 0L
    private val minApiCallInterval = 5000L // 5 seconds

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Only add token for Firebase API requests
        if (!isFirebaseApiRequest(request.url.toString())) {
            return chain.proceed(request)
        }
        
        // Log that we're getting a token for a Firebase request
        Timber.d("Getting AppCheck token for request: ${request.url}")
        
        // Rate limit API calls
        val now = System.currentTimeMillis()
        if (now - lastApiCallTime < minApiCallInterval) {
            // If we're making too many rapid API calls, use placeholder to avoid rate limiting
            Timber.d("Too many rapid API calls, using placeholder token")
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", placeholderToken)
                .build()
            return chain.proceed(newRequest)
        }
        lastApiCallTime = now
        
        try {
            // If we've previously encountered security exceptions, use direct token approach
            if (useDirectTokenMode.get()) {
                Timber.d("Using direct token approach due to previous security exceptions")
                return proceedWithDirectToken(chain, request)
            }
            
            // This will use the syncing mechanism to avoid rate limits
            val tokenResult = runBlocking {
                withTimeoutOrNull(3000) { // Limit to 3 seconds max wait time
                    appCheckManager.getAppCheckToken(false) 
                }
            }
            
            // Check if we got a token successfully
            val token = tokenResult?.getOrNull()
            
            if (token?.token == null) {
                Timber.w("Failed to get AppCheck token, proceeding without it")
                // Use placeholder to avoid unauthorized requests
                val newRequest = request.newBuilder()
                    .header("X-Firebase-AppCheck", placeholderToken)
                    .build()
                return chain.proceed(newRequest)
            }
            
            Timber.d("Successfully obtained AppCheck token")
            
            // Add X-Firebase-AppCheck header
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", token.token.toString())
                .build()
            
            return chain.proceed(newRequest)
            
        } catch (e: SecurityException) {
            // Handle the specific security exception from GoogleApiManager
            if (e.message?.contains("Unknown calling package name", ignoreCase = true) == true) {
                Timber.w("Security exception encountered with GoogleApiManager, switching to direct token mode")
                securityExceptionEncountered.set(true)
                useDirectTokenMode.set(true)
                return proceedWithDirectToken(chain, request)
            }
            Timber.e(e, "Security exception getting App Check token")
            // Use placeholder token despite error
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", placeholderToken)
                .build()
            return chain.proceed(newRequest)
        } catch (e: Exception) {
            Timber.e(e, "Error getting App Check token; using placeholder token instead")
            
            // Use placeholder token despite error
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", placeholderToken)
                .build()
            return chain.proceed(newRequest)
        }
    }
    
    /**
     * Alternate method to get a token and proceed when security exceptions are encountered
     */
    private fun proceedWithDirectToken(chain: Interceptor.Chain, request: okhttp3.Request): Response {
        try {
            // Don't try to get a real token if we've had security issues
            // Just use the placeholder token for all requests
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", placeholderToken)
                .build()
            return chain.proceed(newRequest)
        } catch (e: Exception) {
            Timber.e(e, "Error in direct token mode")
            // Use placeholder token despite error
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", placeholderToken)
                .build()
            return chain.proceed(newRequest)
        }
    }
    
    /**
     * Creates a placeholder token value for use when we can't get a real AppCheck token
     * Format is similar to a Firebase token for better compatibility, but obviously won't validate server-side
     */
    private fun createPlaceholderToken(): String {
        // In debug build, use a consistent debug token
        return if (BuildConfig.DEBUG) {
            // Return a consistent debug token for debug builds
            "debug-placeholder-check-token"
        } else {
            // For production, create a placeholder that looks like a real token but will be rejected
            // This at least prevents request failures when token can't be retrieved
            try {
                // Create a payload with minimal data 
                val payload = JSONObject().apply {
                    put("iss", "placeholder")
                    put("exp", System.currentTimeMillis() / 1000L + 3600)
                    put("iat", System.currentTimeMillis() / 1000L)
                    put("sub", "app-check")
                    put("uid", UUID.randomUUID().toString())
                }.toString().toByteArray(Charsets.UTF_8)
                
                // Base64 encode the payload (this won't actually validate but looks like a token)
                "placeholder-token.${Base64.encodeToString(payload, Base64.URL_SAFE or Base64.NO_WRAP)}.invalid"
            } catch (e: Exception) {
                Timber.e(e, "Error creating placeholder token")
                "placeholder-token"
            }
        }
    }
    
    private fun isFirebaseApiRequest(url: String): Boolean {
        // Firebase API endpoints contain these domains
        return url.contains("firestore.googleapis.com") ||
               url.contains("firebaseio.com") ||
               url.contains("firebase.com") ||
               url.contains("firebasestorage.googleapis.com")
    }
}