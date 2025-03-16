package com.example.upscmate.util.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import kotlin.coroutines.CoroutineContext
import java.lang.Math

/**
 * Utility class for handling database operations with better error handling
 * This reduces code duplication in repositories
 */
object DatabaseUtils {
    /**
     * Executes a database operation with error handling and retry logic
     *
     * @param context The coroutine context to use
     * @param operationName Name of the operation for logging
     * @param maxRetries Maximum number of retries
     * @param operation The database operation to execute
     * @return Result of the operation
     */
    suspend fun <T> executeDbOperation(
        context: CoroutineContext = Dispatchers.IO,
        operationName: String,
        maxRetries: Int = 3,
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
                    
                    // Execute the operation
                    return@withContext operation()
                } catch (e: Exception) {
                    lastError = e
                    retries++
                    
                    if (e.message?.contains("database is locked", ignoreCase = true) == true || 
                        e.message?.contains("SQLITE_BUSY", ignoreCase = true) == true) {
                        
                        // For database lock errors, wait with exponential backoff
                        val backoffMs = (100L * (Math.pow(2.0, retries.toDouble()))).toLong()
                        Timber.w("Database locked during $operationName, retrying in $backoffMs ms")
                        kotlinx.coroutines.delay(backoffMs)
                    } else if (retries < maxRetries) {
                        // For other errors, log and retry
                        Timber.e(e, "Error in $operationName (will retry)")
                        kotlinx.coroutines.delay(200L * retries)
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