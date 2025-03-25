package com.example.upscmate.util.core

import com.example.upscmate.data.model.Result
import com.example.upscmate.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.flow.retryWhen
import kotlin.math.min
import kotlin.math.pow

/**
 * Utility methods for working with Flow
 */
object FlowUtils {
   private const val DEFAULT_RETRY_ATTEMPTS = 3L
   private const val DEFAULT_RETRY_DELAY_MS = 1000L
   private const val MAX_BACKOFF_DELAY_MS = 60000L // 1 minute max backoff

   fun <T> Flow<T>.asResult(): Flow<Result<T>> = this
       .map<T, Result<T>> { Result.Success(it) }
       .onStart { emit(Result.Loading) }
       .catch { e -> emit(Result.Error(Exception(e))) }

   fun <T> Flow<T?>.asNonNullResult(): Flow<Result<T>> = this
       .map<T?, Result<T>> { value -> 
           value?.let { Result.Success(it) } 
               ?: Result.Error(Exception("Null value")) 
       }
       .onStart { emit(Result.Loading) }
       .catch { e -> emit(Result.Error(Exception(e))) }

   fun <T> Flow<T>.toResult(): Flow<Result<T>> = 
       map<T, Result<T>> { Result.Success(it) }
           .catch { emit(Result.Error(Exception(it))) }
           
   // Convert flow to Resource
   fun <T> Flow<T>.asResource(): Flow<Resource<T>> = this
       .map<T, Resource<T>> { Resource.success(it) }
       .onStart { emit(Resource.loading()) }
       .catch { e -> emit(Resource.error(e.message ?: "Unknown error", e as? Exception)) }

   fun <T> Flow<T>.retryWithDelay(
       maxAttempts: Long = DEFAULT_RETRY_ATTEMPTS,
       delayMs: Long = DEFAULT_RETRY_DELAY_MS
   ): Flow<T> = retry(maxAttempts) { cause -> 
       if (cause is Exception) {
           kotlinx.coroutines.delay(delayMs)
           true
       } else false
   }

   fun <T> Flow<T>.retryWithExponentialBackoff(
       maxAttempts: Long = DEFAULT_RETRY_ATTEMPTS,
       initialDelayMs: Long = DEFAULT_RETRY_DELAY_MS
   ): Flow<T> = retryWhen { cause, attempt ->
       if (cause is Exception && attempt < maxAttempts) {
           // Use kotlin.math instead of java.lang.Math
           val backoffDelay = min(initialDelayMs * 2.0.pow(attempt.toDouble()).toLong(), MAX_BACKOFF_DELAY_MS)
           kotlinx.coroutines.delay(backoffDelay)
           true
       } else false
   }

   fun <T> Flow<T>.withErrorHandling(): Flow<Result<T>> =
       this.toResult()
           .retryWithDelay()
           .catch { emit(Result.Error(Exception(it))) }
           .onStart { emit(Result.Loading) }
}