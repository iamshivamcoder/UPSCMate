package com.example.upscmate.data.repository.study

import androidx.room.Transaction
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.relations.StudySessionWithTopics
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.ValidationResult
import com.example.upscmate.data.model.study.StudySessionValidation
import com.example.upscmate.util.core.FlowUtils.asNonNullResult
import com.example.upscmate.util.core.FlowUtils.asResult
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
    private val topicDao: TopicDao,
    private val subjectDao: SubjectDao,
    private val userManager: UserManager
) {
    companion object {
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val RETRY_DELAY_MS = 1000L
    }

    fun getSessionsByDate(date: Long): Flow<Result<List<StudySessionEntity>>> =
        studySessionDao.getSessionsByDate(date, userManager.userIdForDatabase).asResult()

    fun getRecentSessions(limit: Int = 10): Flow<Result<List<StudySessionEntity>>> =
        studySessionDao.getRecentSessions(limit, userManager.userIdForDatabase)
            .onEach { sessions -> 
                Timber.d("Fetched ${sessions.size} recent sessions")
                if (sessions.isEmpty()) {
                    Timber.w("No study sessions found in database")
                } else {
                    sessions.forEach { session ->
                        Timber.d("Session: startTime=${session.startTime}, duration=${session.duration}, type=${session.sessionType}")
                    }
                }
            }
            .catch { error ->
                Timber.e(error, "Error fetching sessions")
                error.printStackTrace()
            }
            .asResult()

    @Transaction
    suspend fun startSession(session: StudySessionEntity, topicIds: List<Long>): Result<Long> {
        return try {
            // Validate session data
            val validation = StudySessionValidation.validateSession(session)
            when (validation) {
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
            when (validation) {
                is ValidationResult.Invalid ->
                    Result.Error(Exception(validation.errors.joinToString()))
                is ValidationResult.Valid -> {
                    studySessionDao.updateSession(session)
                    Result.Success(Unit)
                }
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    @Transaction
    suspend fun deleteSession(session: StudySessionEntity): Result<Unit> {
        return try {
            studySessionDao.deleteSession(session)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getTotalFocusTimeForDate(date: Long): Flow<Result<Int>> =
        studySessionDao.getTotalFocusTimeForDate(date, SessionType.FOCUS.name, userManager.userIdForDatabase).asNonNullResult()

    fun getSessionWithTopics(sessionId: Long): Flow<Result<StudySessionWithTopics>> =
        studySessionDao.getSessionWithTopics(sessionId).asResult()

    // Batch operations with transaction optimization
    @Transaction
    suspend fun startSessions(sessions: List<Pair<StudySessionEntity, List<Long>>>): Result<List<Long>> {
        return try {
            val sessionIds = mutableListOf<Long>()
            
            // Validate all sessions first
            for ((session, topicIds) in sessions) {
                val validation = StudySessionValidation.validateSession(session)
                when (validation) {
                    is ValidationResult.Invalid ->
                        return Result.Error(Exception(validation.errors.joinToString()))
                    is ValidationResult.Valid -> {
                        val topicsValidation = StudySessionValidation.validateTopicIds(topicIds)
                        when (topicsValidation) {
                            is ValidationResult.Invalid ->
                                return Result.Error(Exception(topicsValidation.errors.joinToString()))
                            is ValidationResult.Valid -> continue
                        }
                    }
                }
            }
            
            // Insert all sessions if validation passes
            for ((session, topicIds) in sessions) {
                val id = studySessionDao.insertSessionWithTopics(session, topicIds)
                sessionIds.add(id)
            }
            
            Result.Success(sessionIds)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getStudyPatternStats(
        startDate: Long,
        endDate: Long
    ): Flow<Result<StudyPatternStats>> = studySessionDao.getSessionsBetweenDates(startDate, endDate, userManager.userIdForDatabase)
        .map { sessions ->
            Timber.d("Calculating stats for ${sessions.size} sessions")
            sessions.forEach { session ->
                Timber.d("Processing session: startTime=${session.startTime}, duration=${session.duration}, type=${session.sessionType}")
            }
            
            val focusSessions = sessions.filter { it.sessionType == SessionType.FOCUS }
            Timber.d("Found ${focusSessions.size} focus sessions")
            
            val totalFocusTime = focusSessions.sumOf { it.duration }
            Timber.d("Total focus time: $totalFocusTime")
            
            val averageSessionDuration = if (sessions.isNotEmpty()) {
                sessions.map { it.duration }.average().toInt()
            } else 0
            Timber.d("Average session duration: $averageSessionDuration")
            
            val uniqueDays = sessions.map { it.startTime / (24 * 60 * 60 * 1000) }.distinct()
            val totalDaysStudied = uniqueDays.size
            Timber.d("Total days studied: $totalDaysStudied")
            
            StudyPatternStats(
                totalSessions = sessions.size,
                totalFocusTime = totalFocusTime,
                averageSessionDuration = averageSessionDuration,
                mostProductiveTimeOfDay = calculateMostProductiveTime(sessions),
                totalDaysStudied = totalDaysStudied,
                streakDays = calculateStreak(sessions),
                averageSessionsPerDay = if (sessions.isNotEmpty()) {
                    sessions.size.toFloat() / calculateDaysBetween(startDate, endDate)
                } else 0f
            ).also { stats ->
                Timber.d("Generated stats: $stats")
            }
        }
        .map<StudyPatternStats, Result<StudyPatternStats>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { e -> 
            if (e !is kotlinx.coroutines.CancellationException) {
                Timber.e(e, "Error calculating stats")
                emit(Result.Error(Exception(e)))
            } else {
                throw e  // Re-throw CancellationException to properly cancel the flow
            }
        }
        .flowOn(Dispatchers.IO)

    private fun calculateMostProductiveTime(sessions: List<StudySessionEntity>): String {
        val hourlyFocusTime = sessions
            .filter { it.sessionType == SessionType.FOCUS }
            .groupBy { (it.startTime / (60 * 60 * 1000)) % 24 }
            .mapValues { (_, sessions) -> sessions.sumOf { it.duration } }
        
        val mostProductiveHour = hourlyFocusTime.maxByOrNull { it.value }?.key?.toInt() ?: 0
        
        return when (mostProductiveHour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..20 -> "Evening"
            else -> "Night"
        }
    }

    private fun calculateStreak(sessions: List<StudySessionEntity>): Int {
        if (sessions.isEmpty()) return 0
        
        val studyDays = sessions.map { it.startTime / (24 * 60 * 60 * 1000) }.distinct().sorted()
        var currentStreak = 1
        var maxStreak = 1
        
        for (i in 1 until studyDays.size) {
            if (studyDays[i] - studyDays[i-1] == 1L) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak)
            } else {
                currentStreak = 1
            }
        }
        
        return maxStreak
    }

    private fun calculateDaysBetween(startDate: Long, endDate: Long): Int =
        ((endDate - startDate) / (24 * 60 * 60 * 1000) + 1).toInt()

    // Helper function to add test data - with proper transaction handling and dependency ordering
    suspend fun addTestData() {
        Timber.d("Skipping test data creation - using real user data only")
        
        // Test data insertion is disabled to prioritize real user analytics
        return
    }

    data class StudyPatternStats(
        val totalSessions: Int,
        val totalFocusTime: Int,
        val averageSessionDuration: Int,
        val mostProductiveTimeOfDay: String,
        val totalDaysStudied: Int,
        val streakDays: Int,
        val averageSessionsPerDay: Float
    )
} 