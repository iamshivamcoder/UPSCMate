package com.example.upscmate.util

import com.example.upscmate.data.model.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

/**
* Utility methods for working with Flow
*/
object FlowUtils {
   private const val DEFAULT_RETRY_ATTEMPTS = 3L
   private const val DEFAULT_RETRY_DELAY_MS = 1000L

   // FlowExtensions functionality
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

   // FlowUtils functionality 
   fun <T> Flow<T>.toResult(): Flow<Result<T>> = 
       map<T, Result<T>> { Result.Success(it) }
           .catch { emit(Result.Error(Exception(it))) }

   fun <T> Flow<T>.retryWithDelay(
       maxAttempts: Long = DEFAULT_RETRY_ATTEMPTS,
       delayMs: Long = DEFAULT_RETRY_DELAY_MS
   ): Flow<T> = retry(maxAttempts) { cause -> 
       if (cause is Exception) {
           delay(delayMs)
           true
       } else false
   }

   fun <T> Flow<T>.retryWithExponentialBackoff(
       maxAttempts: Long = DEFAULT_RETRY_ATTEMPTS,
       initialDelayMs: Long = DEFAULT_RETRY_DELAY_MS
   ): Flow<T> = retryWhen { cause, attempt ->
       if (cause is Exception && attempt < maxAttempts) {
           val backoffDelay = initialDelayMs * (1L shl attempt.toInt().coerceAtMost(30))
           delay(backoffDelay)
           true
       } else false
   }

   fun <T> Flow<T>.withErrorHandling(): Flow<Result<T>> =
       this.toResult()
           .retryWithDelay()
           .catch { emit(Result.Error(Exception(it))) }
           .onStart { emit(Result.Loading) }
}