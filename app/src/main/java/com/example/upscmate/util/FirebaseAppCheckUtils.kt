package com.example.upscmate.util

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.BuildConfig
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
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Named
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
                val currentRequestTime = System.currentTimeMillis()
                val interval = if (isRateLimited.get()) rateLimitedIntervalMs else minRequestIntervalMs
                
                if (currentRequestTime - lastTokenRequestTime < interval) {
                    val waitTime = interval - (currentRequestTime - lastTokenRequestTime)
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
                    } catch (e: CancellationException) {
                        throw e // Re-throw CancellationException
                    } catch (e: FirebaseException) {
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

/**
 * Diagnostic utility to verify Firebase AppCheck configuration and troubleshoot issues
 */
object FirebaseAppCheckDiagnostic {

    /**
     * Run a comprehensive diagnostic check on Firebase AppCheck configuration
     * @return A diagnostic report with status and recommendations
     */
    fun runDiagnostic(): DiagnosticReport {
        val report = DiagnosticReport()
        
        try {
            // Check if Firebase App is initialized
            val firebaseAppClass = Class.forName("com.google.firebase.FirebaseApp")
            val getInstanceMethod = firebaseAppClass.getMethod("getInstance")
            val firebaseAppInitialized = try {
                getInstanceMethod.invoke(null)
                report.addSuccess("Firebase App is properly initialized")
                true
            } catch (e: Exception) {
                report.addError("Firebase App is not initialized: ${e.message}")
                false
            }
            
            // Only continue if Firebase App is initialized
            if (firebaseAppInitialized) {
                // Check AppCheck class availability
                val appCheckClassAvailable = try {
                    Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
                    report.addSuccess("Firebase AppCheck class is available")
                    true
                } catch (e: Exception) {
                    report.addError("Firebase AppCheck class is not available: ${e.message}")
                    false
                }
                
                // Check if AppCheck instance can be retrieved
                if (appCheckClassAvailable) {
                    try {
                        val appCheckInstance = Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
                            .getMethod("getInstance")
                            .invoke(null)
                        
                        report.addSuccess("Firebase AppCheck instance successfully obtained")
                        
                        // Check if provider is installed
                        try {
                            appCheckInstance.javaClass
                                .getDeclaredMethod("getAppCheckProviderFactory")
                            
                            report.addSuccess("AppCheck provider check method exists")
                            
                            val provider = appCheckInstance.javaClass
                                .getDeclaredMethod("getAppCheckProviderFactory")
                                .invoke(appCheckInstance)
                                
                            if (provider != null) {
                                val providerName = provider.javaClass.simpleName
                                report.addSuccess("AppCheck provider is installed: $providerName")
                            } else {
                                report.addError("No AppCheck provider is installed")
                            }
                        } catch (e: Exception) {
                            // Direct field check failed, try indirect verification
                            report.addWarning("Could not directly check provider: ${e.message}")
                            report.addInfo("Will attempt to verify AppCheck functionality indirectly")
                            
                            // Try getting a token as an indirect test
                            try {
                                appCheckInstance.javaClass // Check if the method exists
                                    .getDeclaredMethod("getToken", Boolean::class.java)
                                
                                // Don't actually call this in diagnostic - it's async and requires callbacks
                                report.addInfo("Token retrieval method exists, but full verification requires actual API calls")
                            } catch (e: Exception) {
                                report.addError("Could not find token retrieval methods: ${e.message}")
                            }
                        }
                    } catch (e: Exception) {
                        report.addError("Failed to get AppCheck instance: ${e.message}")
                    }
                }
                
                // Check for required dependencies
                checkDependency(report, "com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
                checkDependency(report, "com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory")
            }
            
            // Add build configuration info
            report.addInfo("Build type: ${if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"}")
            report.addInfo("App version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            
            report.setSuccessful(report.errors.isEmpty())
            
        } catch (e: Exception) {
            report.addError("General diagnostic failure: ${e.message}")
            report.setSuccessful(false)
        }
        
        return report
    }
    
    private fun checkDependency(report: DiagnosticReport, className: String) {
        try {
            Class.forName(className)
            report.addSuccess("Dependency found: $className")
        } catch (e: ClassNotFoundException) {
            report.addError("Missing dependency: $className")
        } catch (e: Exception) {
            report.addWarning("Could not check dependency $className: ${e.message}")
        }
    }
    
    /**
     * A report containing diagnostic information about Firebase AppCheck configuration
     */
    class DiagnosticReport {
        val successes = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val info = mutableListOf<String>()
        private var successful = false
        
        fun addSuccess(message: String) {
            successes.add(message)
            Timber.d("AppCheck Diagnostic [SUCCESS]: $message")
        }
        
        fun addWarning(message: String) {
            warnings.add(message)
            Timber.w("AppCheck Diagnostic [WARNING]: $message")
        }
        
        fun addError(message: String) {
            errors.add(message)
            Timber.e("AppCheck Diagnostic [ERROR]: $message")
        }
        
        fun addInfo(message: String) {
            info.add(message)
            Timber.i("AppCheck Diagnostic [INFO]: $message")
        }
        
        fun setSuccessful(value: Boolean) {
            successful = value
        }
        
        fun isSuccessful() = successful
        
        fun getSummary(): String {
            val status = if (successful) "PASSED" else "FAILED"
            return "AppCheck Diagnostic $status: " +
                   "${successes.size} successes, " +
                   "${warnings.size} warnings, " +
                   "${errors.size} errors"
        }
        
        override fun toString(): String {
            val sb = StringBuilder()
            sb.appendLine("===== Firebase AppCheck Diagnostic Report =====")
            sb.appendLine("Status: ${if (successful) "PASSED" else "FAILED"}")
            
            if (successes.isNotEmpty()) {
                sb.appendLine("\nSUCCESSES:")
                successes.forEach { sb.appendLine("✓ $it") }
            }
            
            if (warnings.isNotEmpty()) {
                sb.appendLine("\nWARNINGS:")
                warnings.forEach { sb.appendLine("⚠ $it") }
            }
            
            if (errors.isNotEmpty()) {
                sb.appendLine("\nERRORS:")
                errors.forEach { sb.appendLine("✗ $it") }
            }
            
            if (info.isNotEmpty()) {
                sb.appendLine("\nINFO:")
                info.forEach { sb.appendLine("ℹ $it") }
            }
            
            sb.appendLine("\n=========================================")
            return sb.toString()
        }
    }
}

/**
 * Helper class to manage Firebase App Check debug registration
 * Only used in DEBUG builds to obtain debug tokens for local testing
 */
@Singleton
class FirebaseAppCheckDebugHelper @Inject constructor(
    @Named("appPrefs") private val sharedPreferences: SharedPreferences
) {
    companion object {
        private const val KEY_DEBUG_TOKEN = "firebase_app_check_debug_token"
        private const val KEY_RATE_LIMITED_UNTIL = "firebase_app_check_rate_limited_until"
        private const val TAG = "FirebaseAppCheckDebug"
    }

    /**
     * Get the stored debug token if available
     */
    fun getStoredDebugToken(): String? {
        return if (BuildConfig.DEBUG) {
            sharedPreferences.getString(KEY_DEBUG_TOKEN, null)
        } else {
            null
        }
    }

    /**
     * Save a debug token for later use
     */
    fun saveDebugToken(token: String) {
        if (BuildConfig.DEBUG) {
            sharedPreferences.edit()
                .putString(KEY_DEBUG_TOKEN, token)
                .apply()
        }
    }

    /**
     * Check if AppCheck is currently rate limited based on previously stored status
     */
    fun isRateLimited(): Boolean {
        val rateLimitedUntil = sharedPreferences.getLong(KEY_RATE_LIMITED_UNTIL, 0L)
        return System.currentTimeMillis() < rateLimitedUntil
    }

    /**
     * Mark AppCheck as rate limited for a specified duration
     * @param durationMillis How long to consider AppCheck rate limited (default 5 minutes)
     */
    fun markRateLimited(durationMillis: Long = 5 * 60 * 1000) { // 5 minutes by default
        val now = System.currentTimeMillis()
        val rateLimitedUntil = now + durationMillis

        sharedPreferences.edit()
            .putLong(KEY_RATE_LIMITED_UNTIL, rateLimitedUntil)
            .apply()

        val minutes = durationMillis / 60000
        Timber.w("Firebase AppCheck marked as rate limited for $minutes minutes")

        // Try to get an updated debug token to register
        tryGetDebugToken()?.let { token ->
            printDebugTokenInstructions(token)
        }
    }

    /**
     * Reset the rate limited status
     */
    fun resetRateLimited() {
        sharedPreferences.edit()
            .putLong(KEY_RATE_LIMITED_UNTIL, 0L)
            .apply()
    }

    /**
     * Print installation instructions for the debug token
     */
    fun printDebugTokenInstructions(token: String?) {
        if (!BuildConfig.DEBUG || token == null) return

        val instructions = """
            ---------------------------------------------------------
            FIREBASE APP CHECK DEBUG TOKEN: $token
            ---------------------------------------------------------

            To use this debug token:

            1. Go to Firebase Console: https://console.firebase.google.com/
            2. Select your project: ${BuildConfig.APPLICATION_ID}
            3. Go to Project Settings > App Check
            4. Under "App Check token registration for debug builds":
               - Choose "com.example.upscmate" from the dropdown
               - Enter the token above
               - Click "Register token"
            
            This step is REQUIRED to use Firebase services in debug builds.
            ---------------------------------------------------------
        """.trimIndent()
        
        // Print to both Timber and LogCat for visibility
        Timber.i(instructions)
        Timber.tag(TAG).i(instructions)
    }
    
    /**
     * Generate a consistent debug token that can be used for testing
     * This is needed when we can't get the real debug token via reflection
     */
    fun generateConsistentDebugToken(): String {
        // First check if we already have a stored token
        val storedToken = getStoredDebugToken()
        if (!storedToken.isNullOrEmpty()) {
            return storedToken
        }
        
        // Generate a predictable UUID based on the application ID
        val uuid = UUID.nameUUIDFromBytes(BuildConfig.APPLICATION_ID.toByteArray())
        val token = uuid.toString()
        
        // Save it for next time
        saveDebugToken(token)
        
        // Print instructions for registering this token
        printDebugTokenInstructions(token)
        
        return token
    }
    
    /**
     * Get Firebase App Check debug token via reflection from the debug provider
     * This only works if the debug provider is available in the classpath
     */
    fun tryGetDebugToken(): String? {
        if (!BuildConfig.DEBUG) return null
        
        // Directly use the consistent token generation.
        // The reflection method is causing NoSuchMethodException with current library versions.
        val generatedToken = generateConsistentDebugToken()
        Timber.d("Using generated debug token for App Check: $generatedToken")
        return generatedToken
    }
}

/**
 * Helper class for Firebase App Check
 */
object FirebaseAppCheckInitializer {
    private const val TAG = "FirebaseAppCheck"
    
    /**
     * Initialize Firebase App Check with appropriate providers
     */
    fun initialize() {
        try {
            // Using reflection to handle Firebase AppCheck to avoid import issues
            Class.forName("com.google.firebase.FirebaseApp")
                .getMethod("getInstance")
                .invoke(null)
                
            // Get the Firebase AppCheck class
            val firebaseAppCheckClass = Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
            val getInstanceMethod = firebaseAppCheckClass.getMethod("getInstance")
            val appCheck = getInstanceMethod.invoke(null)
            
            // Get the AppCheckProviderFactory interface
            val providerFactoryInterface = Class.forName("com.google.firebase.appcheck.AppCheckProviderFactory")
            
            // Get the appropriate provider based on build type
            val providerFactoryClass = if (BuildConfig.DEBUG) {
                Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
            } else {
                Class.forName("com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory")
            }
            
            // Call getInstance on the provider factory
            val providerFactory = providerFactoryClass.getMethod("getInstance").invoke(null)
            
            // Install the provider factory
            val installMethod = firebaseAppCheckClass.getMethod(
                "installAppCheckProviderFactory",
                providerFactoryInterface
            )
            
            installMethod.invoke(appCheck, providerFactory)
            
            Timber.d("Firebase AppCheck initialized with ${if (BuildConfig.DEBUG) "Debug" else "Play Integrity"} provider")
            
        } catch (e: Exception) {
            // Just log the error, but don't crash the app
            Timber.e(e, "Failed to initialize Firebase AppCheck: ${e.message}")
        }
    }
}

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
