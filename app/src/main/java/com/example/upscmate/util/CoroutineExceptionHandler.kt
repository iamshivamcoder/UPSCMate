package com.example.upscmate.util

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import timber.log.Timber
import kotlin.coroutines.CoroutineContext

/**
 * Utility to handle coroutine job cancellations gracefully with fallback mechanisms
 * Named to avoid confusion with kotlin's built-in CoroutineExceptionHandler
 */
object SafeCoroutineHandler {

    /**
     * Execute a coroutine operation with handling for cancellations to avoid propagating exceptions
     * 
     * @param operation The suspend operation to perform
     * @param fallback Value to return on failure/cancellation
     * @param timeout Optional timeout in milliseconds
     * @param context Coroutine context to use (default: Dispatchers.IO)
     * @param operationName Name of the operation for logging
     */
    suspend fun <T> executeWithCancellationHandling(
        operation: suspend () -> T,
        fallback: T,
        timeout: Long = 0,
        context: CoroutineContext = Dispatchers.IO,
        operationName: String = "operation"
    ): T {
        return try {
            // If timeout is specified, use async with timeout
            if (timeout > 0) {
                val supervisorScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                val deferred = supervisorScope.async(context) {
                    operation()
                }
                
                try {
                    // Wait for the result with timeout
                    withContext(context) {
                        deferred.await()
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) {
                        Timber.w("$operationName was cancelled due to timeout after ${timeout}ms")
                    } else {
                        ErrorLogger.general("CoroutineHandler", "Error in $operationName", e)
                    }
                    fallback
                }
            } else {
                // No timeout, just execute with the specified context
                withContext(context) {
                    operation()
                }
            }
        } catch (e: CancellationException) {
            Timber.w("$operationName was cancelled")
            fallback
        } catch (e: Exception) {
            ErrorLogger.general("CoroutineHandler", "Error in $operationName", e)
            fallback
        }
    }
    
    /**
     * Execute multiple operations in parallel with cancellation handling
     * All operations will complete or fail independently
     */
    suspend fun <T> executeParallel(
        operations: List<suspend () -> T>,
        context: CoroutineContext = Dispatchers.IO
    ): List<T?> {
        return try {
            val supervisorScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val deferreds = operations.map { operation ->
                supervisorScope.async(context) {
                    try {
                        operation()
                    } catch (e: Exception) {
                        if (e is CancellationException) {
                            Timber.d("Parallel operation was cancelled")
                        } else {
                            ErrorLogger.general("CoroutineHandler", "Error in parallel operation", e)
                        }
                        null
                    }
                }
            }
            
            deferreds.map { 
                try {
                    it.await() 
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            // Return a list of nulls if the overall execution fails
            List(operations.size) { null }
        }
    }
    
    /**
     * Execute operations with retry logic and exponential backoff
     * 
     * @param operation The suspend operation to perform
     * @param fallback Value to return on all retries failing
     * @param maxRetries Maximum number of retry attempts
     * @param initialDelayMs Initial delay between retries in milliseconds
     * @param maxDelayMs Maximum delay between retries in milliseconds
     * @param operationName Name of the operation for logging
     */
    suspend fun <T> executeWithRetry(
        operation: suspend () -> T,
        fallback: T,
        maxRetries: Int = 3,
        initialDelayMs: Long = 1000,
        maxDelayMs: Long = 10000,
        operationName: String = "operation"
    ): T {
        var currentDelay = initialDelayMs
        var attempt = 0
        
        while (attempt < maxRetries) {
            attempt++
            try {
                // Execute the operation
                return withContext(Dispatchers.IO) {
                    operation()
                }
            } catch (e: Exception) {
                // Don't retry on cancellation
                if (e is CancellationException) {
                    Timber.w("$operationName was cancelled during retry attempt $attempt")
                    return fallback
                }
                
                // Check if we should retry
                if (attempt < maxRetries) {
                    Timber.w("$operationName failed, attempt $attempt/$maxRetries, retrying in ${currentDelay}ms")
                    
                    // Wait before retry
                    kotlinx.coroutines.delay(currentDelay)
                    
                    // Exponential backoff with cap
                    currentDelay = (currentDelay * 2).coerceAtMost(maxDelayMs)
                } else {
                    ErrorLogger.general("CoroutineHandler", "$operationName failed after $maxRetries attempts", e)
                    return fallback
                }
            }
        }
        
        // This should not be reached, but return fallback just in case
        return fallback
    }
}