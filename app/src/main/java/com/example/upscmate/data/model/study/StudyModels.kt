package com.example.upscmate.data.model.study

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retry

data class StudyPatternStats(
    val totalSessions: Int,
    val totalFocusTime: Int,
    val averageSessionDuration: Int,
    val mostProductiveTimeOfDay: String,
    val totalDaysStudied: Int,
    val streakDays: Int,
    val averageSessionsPerDay: Float
)

private const val DEFAULT_RETRY_ATTEMPTS: Long = 3L

suspend fun <T> withRetry(
    maxAttempts: Long = DEFAULT_RETRY_ATTEMPTS,
    delayMs: Long = 1000,
    block: suspend () -> T
): T {
    var lastException: Exception? = null
    for (attempt in 0 until maxAttempts) {
        try {
            return block()
        } catch (e: Exception) {
            lastException = e
            if (attempt < maxAttempts - 1) {
                delay(delayMs * (attempt + 1))
            }
        }
    }
    throw lastException ?: Exception("Operation failed after $maxAttempts attempts")
}

fun <T> Flow<T>.retryWithDelay(
    maxAttempts: Long = DEFAULT_RETRY_ATTEMPTS,
    delayMs: Long = 1000
): Flow<T> = retry(maxAttempts) { cause ->
    if (cause is Exception) {
        delay(delayMs)
        true
    } else false
}