package com.example.upscmate.data.repository.study

import androidx.room.Transaction
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.ValidationResult
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.model.study.StudySessionValidation
import com.example.upscmate.util.core.FlowUtils.asResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class StudyRepository @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val userManager: UserManager
) {
    companion object

    fun getSessionsByDate(date: Long): Flow<Result<List<StudySessionEntity>>> {
        // Handle nullable userId by providing default value
        val userId = userManager.userIdForDatabase ?: 1L
        return studySessionDao.getSessionsByDate(date, userId).asResult()
    }

    fun getSessionsBetweenDates(startDate: Long, endDate: Long): Flow<Result<List<StudySessionEntity>>> {
        val userId = userManager.userIdForDatabase ?: 1L
        return studySessionDao.getSessionsBetweenDates(startDate, endDate, userId).asResult()
    }

    fun getRecentSessions(limit: Int = 10): Flow<Result<List<StudySessionEntity>>> {
        // Handle nullable userId by providing default value
        val userId = userManager.userIdForDatabase ?: 1L
        return studySessionDao.getRecentSessions(limit, userId)
            .onEach { sessions ->
                Timber.d("Fetched ${sessions.size} recent sessions")
                if (sessions.isEmpty()) {
                    Timber.w("No study sessions found in database")
                } else {
                    Timber.d("Found sessions")
                }
            }
            .catch { error ->
                Timber.e(error, "Error fetching sessions")
            }
            .asResult()
    }

    @Transaction
    suspend fun startSession(session: StudySessionEntity, topicIds: List<Long>): Result<Long> {
        return try {
            val validation = StudySessionValidation.validateSession(session)
            return when (validation) {
                is ValidationResult.Invalid ->
                    Result.Error(Exception(validation.errors.joinToString()))
                is ValidationResult.Valid -> {
                    val topicsValidation = StudySessionValidation.validateTopicIds(topicIds)
                    when (topicsValidation) {
                        is ValidationResult.Invalid ->
                            Result.Error(Exception(topicsValidation.errors.joinToString()))
                        is ValidationResult.Valid -> {
                            val sessionId = studySessionDao.insertSessionWithTopics(session, topicIds)
                            Result.Success(sessionId)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    @Transaction
    suspend fun updateSession(session: StudySessionEntity): Result<Unit> {
        return try {
            val validation = StudySessionValidation.validateSession(session)
            return when (validation) {
                is ValidationResult.Invalid ->
                    Result.Error(Exception(validation.errors.joinToString()))
                is ValidationResult.Valid -> {
                    if (session.endTime == null) {
                        Result.Error(Exception("Session end time cannot be null when updating."))
                    } else {
                        studySessionDao.updateSession(session)
                        Result.Success(Unit)
                    }
                }
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getStudyPatternStats(
        startDate: Long,
        endDate: Long
    ): Flow<Result<StudyPatternStats>> {
        // Handle nullable userId by providing default value
        val userId = userManager.userIdForDatabase ?: 1L
        return studySessionDao.getSessionsBetweenDates(startDate, endDate, userId)
            .map { sessions ->
                Timber.d("Calculating stats for ${'$'}{sessions.size} sessions")

                val focusSessions = sessions.filter { it.sessionType == SessionType.FOCUS }
                Timber.d("Found ${'$'}{focusSessions.size} focus sessions")

                val totalFocusTime = focusSessions.sumOf { it.duration }
                Timber.d("Total focus time: ${'$'}{totalFocusTime}")

                val averageSessionDuration = if (sessions.isNotEmpty()) {
                    sessions.map { it.duration }.average().toInt()
                } else 0
                Timber.d("Average session duration: ${'$'}{averageSessionDuration}")

                val uniqueDays = sessions.map { toLocalEpochDay(it.startTime) }.distinct()
                val totalDaysStudied = uniqueDays.size
                Timber.d("Total days studied: ${'$'}{totalDaysStudied}")

                StudyPatternStats(
                    totalSessions = sessions.size,
                    totalFocusTime = totalFocusTime,
                    averageSessionDuration = averageSessionDuration,
                    mostProductiveTimeOfDay = calculateMostProductiveTime(sessions),
                    totalDaysStudied = totalDaysStudied,
                    streakDays = calculateStreak(sessions),
                    averageSessionsPerDay = if (sessions.isNotEmpty()) {
                        sessions.size.toFloat() / calculateDaysBetween(startDate, endDate).coerceAtLeast(1)
                    } else 0f
                ).also {
                    Timber.d("Generated stats: ${'$'}{it}")
                }
            }
            .map<StudyPatternStats, Result<StudyPatternStats>> { Result.Success(it) }
            .onStart { emit(Result.Loading) }
            .catch { e ->
                if (e !is CancellationException) {
                    Timber.e(e, "Error calculating stats")
                    emit(Result.Error(Exception(e)))
                } else {
                    throw e
                }
            }
            .flowOn(Dispatchers.IO)
    }

    private fun calculateMostProductiveTime(sessions: List<StudySessionEntity>): String {
        val cal = java.util.Calendar.getInstance()
        val hourlyFocusTime = sessions
            .filter { it.sessionType == SessionType.FOCUS }
            .groupBy {
                cal.timeInMillis = it.startTime
                cal.get(java.util.Calendar.HOUR_OF_DAY)
            }
            .mapValues { (_, hourSessions) -> hourSessions.sumOf { it.duration } }

        val mostProductiveHour = hourlyFocusTime.maxByOrNull { it.value }?.key ?: 0

        return when (mostProductiveHour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..20 -> "Evening"
            else -> "Night"
        }
    }

    internal fun calculateStreak(
        sessions: List<StudySessionEntity>,
        todayEpochDay: Long = toLocalEpochDay(System.currentTimeMillis())
    ): Int {
        if (sessions.isEmpty()) return 0

        val studyDays = sessions.map { toLocalEpochDay(it.startTime) }.distinct().sortedDescending()
        val mostRecentDay = studyDays.first()
        // Current streak is only active if the user studied today or yesterday
        if (todayEpochDay - mostRecentDay > 1L) return 0

        var activeStreak = 1
        for (i in 1 until studyDays.size) {
            if (studyDays[i - 1] - studyDays[i] == 1L) {
                activeStreak++
            } else {
                break
            }
        }
        return activeStreak
    }

    internal fun toLocalEpochDay(timestampMs: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestampMs
        val offsetMs = cal.timeZone.getOffset(timestampMs)
        return (timestampMs + offsetMs) / (24L * 60 * 60 * 1000)
    }

    private fun calculateDaysBetween(startDate: Long, endDate: Long): Int =
        ((toLocalEpochDay(endDate) - toLocalEpochDay(startDate)) + 1).toInt().coerceAtLeast(1)
}
