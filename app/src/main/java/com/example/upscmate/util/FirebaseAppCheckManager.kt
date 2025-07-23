package com.example.upscmate.util

import com.google.firebase.FirebaseException
import com.google.firebase.appcheck.AppCheckTokenResult
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.math.pow

/**
 * Manages Firebase AppCheck token requests with rate limiting and retry logic
 * to avoid "Too many attempts" errors.
 */
@Singleton
class FirebaseAppCheckManager @Inject constructor(
    private val appCheck: FirebaseAppCheck
) {
    private val mutex = Mutex()
    private var lastTokenRequestTime = 0L
    private var cachedToken: AppCheckTokenResult? = null
    private var tokenRequestJob: Job? = null
    private var tokenRequestDeferred: CompletableDeferred<AppCheckTokenResult>? = null
    
    // Track token expiration time separately since it's not directly accessible
    private var cachedTokenExpiration = 0L
    
    // Rate limiting parameters
    private val isRateLimited = AtomicBoolean(false)
    private val minRequestIntervalMs = 10000L // 10 seconds between requests
    private val rateLimitedIntervalMs = 60000L // 1 minute between requests when rate limited
    private var consecutiveFailures = 0
    private val maxConsecutiveFailures = 3
    
    // Track whether API seems to be unavailable
    private val isApiUnavailable = AtomicBoolean(false)
    private var apiBackoffUntil = 0L
    
    // Offline operation support
    private val isOfflineMode = AtomicBoolean(false)

    /**
     * Gets an AppCheck token with proper rate limiting and retry logic
     * @param forceRefresh Whether to force a refresh or use cached token if available
     * @return Result containing either a token or an exception
     */
    suspend fun getAppCheckToken(forceRefresh: Boolean = false): Result<AppCheckTokenResult> = withContext(Dispatchers.IO) {
        try {
            // Check if we're in offline mode
            if (isOfflineMode.get()) {
                Timber.d("Operating in offline mode, returning placeholder token")
                return@withContext getFallbackResult()
            }
            
            // Check if API is marked as unavailable
            val now = System.currentTimeMillis()
            if (isApiUnavailable.get() && now < apiBackoffUntil) {
                val waitTimeSeconds = (apiBackoffUntil - now) / 1000
                Timber.d("API marked as unavailable, backing off for $waitTimeSeconds more seconds")
                return@withContext getFallbackResult()
            }
            
            mutex.withLock {
                // Check if we should use cached token
                cachedToken?.let { token ->
                    val nowSeconds = System.currentTimeMillis() / 1000
                    // Use our cached expiration time
                    if (!forceRefresh && cachedTokenExpiration > nowSeconds + 300) { // Valid for at least 5 more minutes
                        val expiresIn = cachedTokenExpiration - nowSeconds
                        Timber.d("Using cached AppCheck token, expires in $expiresIn seconds")
                        return@withContext Result.success(token)
                    }
                }
                
                // Check if there's already a token request in progress
                tokenRequestDeferred?.let {
                    if (!it.isCompleted) {
                        Timber.d("Token request already in progress, waiting for result")
                        val token = it.await()
                        return@withContext Result.success(token)
                    }
                }
                
                // Check if we need to throttle requests
                val now = System.currentTimeMillis()
                val interval = if (isRateLimited.get()) rateLimitedIntervalMs else minRequestIntervalMs
                
                if (now - lastTokenRequestTime < interval) {
                    val waitTime = interval - (now - lastTokenRequestTime)
                    Timber.d("Rate limiting in effect, waiting $waitTime ms before requesting token")
                    
                    // Instead of waiting, if we have a cached token, use it even if close to expiration
                    cachedToken?.let {
                        Timber.d("Using cached token despite being close to expiration due to rate limiting")
                        return@withContext Result.success(it)
                    }
                    
                    // Otherwise provide a placeholder token while rate limited
                    Timber.d("Providing placeholder token during rate limiting period")
                    return@withContext getFallbackResult()
                }
                
                // Start a new token request
                tokenRequestDeferred = CompletableDeferred()
                lastTokenRequestTime = System.currentTimeMillis()
                
                // Execute token request with retry logic
                var currentDelay = 1000L // Start with 1 second delay
                var attempt = 0
                val maxAttempts = if (isRateLimited.get()) 2 else 3
                
                while (attempt < maxAttempts) {
                    attempt++
                    
                    try {
                        Timber.d("Requesting AppCheck token, attempt $attempt of $maxAttempts")
                        val tokenResult = appCheck.getToken(forceRefresh).await()
                        
                        // Reset rate limiting on success
                        if (consecutiveFailures > 0) {
                            consecutiveFailures = 0
                            if (isRateLimited.get()) {
                                isRateLimited.set(false)
                            }
                            Timber.d("No longer rate limited")
                        }
                        
                        // Reset API unavailable flag
                        if (isApiUnavailable.get()) {
                            isApiUnavailable.set(false)
                            Timber.d("API marked as available again")
                        }
                        
                        // Cache the token and set expiration (tokens typically last 1 hour)
                        cachedToken = tokenResult
                        cachedTokenExpiration = System.currentTimeMillis() / 1000 + 3600 // 1 hour from now
                        
                        tokenRequestDeferred?.complete(tokenResult)
                        return@withContext Result.success(tokenResult)
                    } catch (e: FirebaseException) {
                        if (e is CancellationException) throw e
                        
                        Timber.e(e, "AppCheck token request failed, attempt $attempt")
                        
                        // Check for API configuration issues
                        if (e.message?.contains("Firebase App Check API has not been used", ignoreCase = true) == true ||
                            e.message?.contains("is disabled", ignoreCase = true) == true) {
                            
                            Timber.w("Firebase App Check API is not enabled or configured properly")
                            isApiUnavailable.set(true)
                            // Back off for 30 minutes on API configuration issues
                            apiBackoffUntil = System.currentTimeMillis() + 1800000L
                            
                            // Complete with exception but return placeholder token
                            tokenRequestDeferred?.completeExceptionally(e)
                            return@withContext getFallbackResult()
                        }
                        
                        // Check if we've been rate limited
                        if (e.message?.contains("Too many attempts", ignoreCase = true) == true ||
                            e.message?.contains("quota exceeded", ignoreCase = true) == true) {
                            
                            consecutiveFailures++
                            
                            if (consecutiveFailures >= maxConsecutiveFailures) {
                                isRateLimited.set(true)
                                Timber.w("Rate limited due to too many requests")
                            }
                            
                            if (attempt == maxAttempts) {
                                tokenRequestDeferred?.completeExceptionally(e)
                                // Instead of failing, return a placeholder token
                                Timber.d("Max attempts reached, returning placeholder token")
                                return@withContext getFallbackResult()
                            }
                            
                            // Use exponential backoff
                            val backoffDelay = min(currentDelay * 2.0.pow(attempt - 1).toLong(), 30000L)
                            Timber.d("Rate limited, backing off for $backoffDelay ms")
                            delay(backoffDelay)
                            continue
                        }
                        
                        // For other errors
                        if (attempt == maxAttempts) {
                            tokenRequestDeferred?.completeExceptionally(e)
                            // For other errors, also use a placeholder token
                            Timber.d("Max attempts reached with other errors, returning placeholder token")
                            return@withContext getFallbackResult()
                        }
                        
                        // Simple retry with linear backoff
                        currentDelay += 1000L
                        Timber.d("Retrying after $currentDelay ms")
                        delay(currentDelay)
                    }
                }
                
                // This should not be reached, but just in case
                val error = FirebaseException("Failed to get AppCheck token after $maxAttempts attempts")
                tokenRequestDeferred?.completeExceptionally(error)
                // Return a placeholder token as a last resort
                return@withContext getFallbackResult()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Timber.e(e, "Error in getAppCheckToken")
            // Always return a placeholder token instead of failing
            return@withContext getFallbackResult()
        }
    }
    
    private fun getFallbackResult(): Result<AppCheckTokenResult> {
        return Result.failure(FirebaseException("Placeholder token requested - this is expected in some situations"))
    }
    
    /**
     * Enables offline mode where placeholder tokens are always returned
     * @param enabled Whether offline mode should be enabled
     */
    fun setOfflineMode(enabled: Boolean) {
        Timber.d("Setting offline mode to $enabled")
        isOfflineMode.set(enabled)
    }
    
    /**
     * Checks if we are currently rate limited by Firebase
     */
    fun isRateLimited(): Boolean = isRateLimited.get()
    
    /**
     * Checks if the API is currently marked as unavailable
     */
    fun isApiUnavailable(): Boolean = isApiUnavailable.get()
    
    /**
     * Clears the rate limited state and resets counters
     * Use this when you want to force a retry after waiting
     */
    fun resetRateLimitState() {
        isRateLimited.set(false)
        consecutiveFailures = 0
        isApiUnavailable.set(false)
        apiBackoffUntil = 0L
    }
    
    /**
     * Returns the last successfully retrieved token without blocking.
     * This avoids runBlocking in interceptors.
     * @return The token string or null if no token is available
     */
    fun getLastToken(): String? {
        // If we have a cached token and it's not expired, use it
        val nowSeconds = System.currentTimeMillis() / 1000
        if (cachedToken != null && cachedTokenExpiration > nowSeconds) {
            return cachedToken?.token?.toString()
        }
        return null
    }
}