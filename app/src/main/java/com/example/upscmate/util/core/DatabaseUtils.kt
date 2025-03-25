package com.example.upscmate.util.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import kotlin.coroutines.CoroutineContext
import kotlin.math.pow

/**
 * Utility class for handling database operations with better error handling
 * This reduces code duplication in repositories
 */
object DatabaseUtils {
    
    // Default configuration
    private const val DEFAULT_MAX_RETRIES = 3
    private const val DEFAULT_BASE_DELAY_MS = 100L
    private const val DEFAULT_MAX_DELAY_MS = 5000L
    private const val DEFAULT_TIMEOUT_MS = 30000L // 30 seconds max timeout
    
    /**
     * Executes a database operation with error handling and retry logic
     *
     * @param context The coroutine context to use
     * @param operationName Name of the operation for logging
     * @param maxRetries Maximum number of retries
     * @param timeout Operation timeout in milliseconds, 0 for no timeout
     * @param operation The database operation to execute
     * @return Result of the operation
     */
    suspend fun <T> executeDbOperation(
        context: CoroutineContext = Dispatchers.IO,
        operationName: String,
        maxRetries: Int = DEFAULT_MAX_RETRIES,
        timeout: Long = DEFAULT_TIMEOUT_MS,
        operation: suspend () -> T
    ): T {
        return withContext(context) {
            var retries = 0
            var lastError: Exception? = null
            
            while (retries < maxRetries) {
                try {
                    // Log operation start
                    if (retries > 0) {
                        Timber.d("Retrying $operationName (attempt ${retries + 1}/$maxRetries)")
                    } else {
                        Timber.d("Executing $operationName")
                    }
                    
                    // Execute the operation with optional timeout
                    return@withContext if (timeout > 0) {
                        withTimeout(timeout) { operation() }
                    } else {
                        operation()
                    }
                } catch (e: Exception) {
                    lastError = e
                    retries++
                    
                    if (e.message?.contains("database is locked", ignoreCase = true) == true || 
                        e.message?.contains("SQLITE_BUSY", ignoreCase = true) == true) {
                        
                        // For database lock errors, wait with exponential backoff
                        val backoffMs = (DEFAULT_BASE_DELAY_MS * 2.0.pow(retries.toDouble()))
                            .toLong()
                            .coerceAtMost(DEFAULT_MAX_DELAY_MS)
                        Timber.w("Database locked during $operationName, retrying in $backoffMs ms")
                        kotlinx.coroutines.delay(backoffMs)
                    } else if (retries < maxRetries) {
                        // For other errors, log and retry
                        Timber.e(e, "Error in $operationName (will retry)")
                        kotlinx.coroutines.delay(DEFAULT_BASE_DELAY_MS * retries)
                    } else {
                        Timber.e(e, "Error in $operationName (max retries reached)")
                        throw e
                    }
                }
            }
            
            // If all retries fail
            throw lastError ?: IllegalStateException("Unknown error in $operationName")
        }
    }
}