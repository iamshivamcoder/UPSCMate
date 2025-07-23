package com.example.upscmate.util

import com.example.upscmate.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp Interceptor that adds Firebase AppCheck tokens to outgoing requests
 * when they're going to Firebase APIs.
 */
@Singleton
class FirebaseAppCheckInterceptor @Inject constructor(
    private val appCheckManager: FirebaseAppCheckManager,
    private val appCheckDebugHelper: FirebaseAppCheckDebugHelper
) : Interceptor {
    // Flag to track if we've encountered the security exception
    private val securityExceptionEncountered = AtomicBoolean(false)
    // Flag to use alternate token strategy after security exception
    private val useDirectTokenMode = AtomicBoolean(false)
    // Flag indicating that AppCheck API may not be configured
    private val appCheckUnavailable = AtomicBoolean(false)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Only add token for Firebase API requests
        if (!isFirebaseApiRequest(request.url.toString())) {
            return chain.proceed(request)
        }
        
        // Log that we're getting a token for a Firebase request
        Timber.d("Getting AppCheck token for request: ${request.url}")
        
        // If we know AppCheck API is unavailable, proceed with placeholder immediately
        if (appCheckUnavailable.get()) {
            return addDebugTokenAndProceed(chain, request, "due to previous API unavailability")
        }
        
        try {
            // If we've previously encountered security exceptions, use direct token approach
            if (useDirectTokenMode.get()) {
                Timber.d("Using direct token approach due to previous security exceptions")
                return proceedWithDirectToken(chain, request)
            }
            
            // Get cached token - avoid runBlocking which can cause deadlocks
            val token = appCheckManager.getLastToken()
            
            // Check if we got a token successfully
            if (token == null) {
                Timber.w("No cached AppCheck token, proceeding without it")
                
                // Check if we're rate limited
                if (appCheckManager.isRateLimited()) {
                    appCheckDebugHelper.markRateLimited(5 * 60 * 1000)
                }
                
                // Mark AppCheck as potentially unavailable
                appCheckUnavailable.set(true)
                
                return addDebugTokenAndProceed(chain, request, "no cached token available")
            }
            
            Timber.d("Successfully obtained AppCheck token from cache")
            
            // Add X-Firebase-AppCheck header
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", token.toString())
                .build()
            
            return chain.proceed(newRequest)
            
        } catch (e: SecurityException) {
            // Handle the specific security exception from GoogleApiManager
            if (e.message?.contains("Unknown calling package name", ignoreCase = true) == true) {
                Timber.w("Security exception encountered with GoogleApiManager, switching to direct token mode")
                securityExceptionEncountered.set(true)
                useDirectTokenMode.set(true)
                
                // Also enable offline mode in AppCheck manager
                appCheckManager.setOfflineMode(true)
                
                return proceedWithDirectToken(chain, request)
            }
            Timber.e(e, "Security exception getting App Check token")
            
            // Mark AppCheck as potentially unavailable for future requests
            appCheckUnavailable.set(true)
            
            // Add a placeholder token in debug builds
            if (BuildConfig.DEBUG) {
                val newRequest = request.newBuilder()
                    .header("X-Firebase-AppCheck", "debug-token")
                    .build()
                return chain.proceed(newRequest)
            }
            return chain.proceed(request)
        } catch (e: Exception) {
            Timber.e(e, "Error getting App Check token; using placeholder token instead")
            
            // Check if this is an API configuration issue
            if (e.message?.contains("Firebase App Check API has not been used", ignoreCase = true) == true ||
                e.message?.contains("is disabled", ignoreCase = true) == true) {
                Timber.w("Firebase AppCheck API is not properly configured")
                appCheckUnavailable.set(true)
                
                // Also enable offline mode in AppCheck manager
                appCheckManager.setOfflineMode(true)
            }
            
            // Check for rate limiting errors
            if (e.message?.contains("Too many attempts", ignoreCase = true) == true ||
                e.message?.contains("quota exceeded", ignoreCase = true) == true) {
                Timber.w("AppCheck rate limiting detected: ${e.message}")
                
                // Mark rate limited
                appCheckDebugHelper.markRateLimited(15 * 60 * 1000) // 15 minutes
            }
            
            // Only add debug token in debug builds
            if (BuildConfig.DEBUG) {
                val newRequest = request.newBuilder()
                    .header("X-Firebase-AppCheck", "debug-token")
                    .build()
                
                return chain.proceed(newRequest)
            }
            
            // In production, just proceed without the token
            return chain.proceed(request)
        }
    }
    
    /**
     * Alternate method to get a token and proceed when security exceptions are encountered
     */
    private fun proceedWithDirectToken(chain: Interceptor.Chain, request: okhttp3.Request): Response {
        try {
            // Instead of creating a new FirebaseAppCheck instance which might cause the same issues,
            // use our AppCheckManager in offline mode to get a placeholder token
            appCheckManager.setOfflineMode(true)
            
            val token = appCheckManager.getLastToken()
            
            val tokenValue = token ?: "debug-token"
            Timber.d("Using offline mode token in direct token approach")
            
            // Always add the token header
            val newRequest = request.newBuilder()
                .header("X-Firebase-AppCheck", tokenValue.toString())
                .build()
            return chain.proceed(newRequest)
        } catch (e: Exception) {
            Timber.e(e, "Error in direct token mode")
            
            // Always use a placeholder token in debug builds
            if (BuildConfig.DEBUG) {
                val newRequest = request.newBuilder()
                    .header("X-Firebase-AppCheck", "debug-token")
                    .build()
                return chain.proceed(newRequest)
            } else {
                return chain.proceed(request)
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
    
    private fun addDebugTokenAndProceed(chain: Interceptor.Chain, request: okhttp3.Request, reason: String): Response {
        Timber.d("Using placeholder token $reason")
        val newRequest = request.newBuilder()
            .header("X-Firebase-AppCheck", "debug-token")
            .build()
        return chain.proceed(newRequest)
    }
    
    /**
     * Check if AppCheck has been marked as unavailable
     */
    fun isAppCheckUnavailable(): Boolean = appCheckUnavailable.get()
    
    /**
     * Reset all the error states for retry after configuration changes
     */
    fun resetErrorStates() {
        securityExceptionEncountered.set(false)
        useDirectTokenMode.set(false)
        appCheckUnavailable.set(false)
        appCheckManager.resetRateLimitState()
    }
}