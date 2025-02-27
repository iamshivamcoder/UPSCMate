package com.example.upscmate.utils

import com.example.upscmate.data.model.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

object FlowUtils {
    private const val DEFAULT_RETRY_ATTEMPTS = 3L
    private const val DEFAULT_RETRY_DELAY_MS = 1000L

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