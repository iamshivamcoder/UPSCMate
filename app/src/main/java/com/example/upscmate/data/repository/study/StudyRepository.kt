package com.example.upscmate.data.repository.study

import androidx.room.Transaction
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.StudySessionWithTopics
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.ValidationResult
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.model.study.StudySessionValidation
import com.example.upscmate.data.model.syllabus.SubjectType
import com.example.upscmate.util.core.FlowUtils.asNonNullResult
import com.example.upscmate.util.core.FlowUtils.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepository @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val topicDao: TopicDao,
    private val subjectDao: SubjectDao
) {
    companion object {
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val RETRY_DELAY_MS = 1000L
    }

    fun getSessionsByDate(date: Long): Flow<Result<List<StudySessionEntity>>> =
        studySessionDao.getSessionsByDate(date).asResult()

    fun getRecentSessions(limit: Int = 10): Flow<Result<List<StudySessionEntity>>> =
        studySessionDao.getRecentSessions(limit)
            .onEach { sessions -> 
                android.util.Log.d("StudyRepository", "Fetched ${sessions.size} recent sessions")
                if (sessions.isEmpty()) {
                    android.util.Log.w("StudyRepository", "No study sessions found in database")
                } else {
                    sessions.forEach { session ->
                        android.util.Log.d("StudyRepository", "Session: startTime=${session.startTime}, duration=${session.duration}, type=${session.sessionType}")
                    }
                }
            }
            .catch { error ->
                android.util.Log.e("StudyRepository", "Error fetching sessions", error)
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
        studySessionDao.getTotalFocusTimeForDate(date, SessionType.FOCUS.name).asNonNullResult()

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
    ): Flow<Result<StudyPatternStats>> = studySessionDao.getSessionsBetweenDates(startDate, endDate)
        .map { sessions ->
            android.util.Log.d("StudyRepository", "Calculating stats for ${sessions.size} sessions")
            sessions.forEach { session ->
                android.util.Log.d("StudyRepository", "Processing session: startTime=${session.startTime}, duration=${session.duration}, type=${session.sessionType}")
            }
            
            val focusSessions = sessions.filter { it.sessionType == SessionType.FOCUS }
            android.util.Log.d("StudyRepository", "Found ${focusSessions.size} focus sessions")
            
            val totalFocusTime = focusSessions.sumOf { it.duration }
            android.util.Log.d("StudyRepository", "Total focus time: $totalFocusTime")
            
            val averageSessionDuration = if (sessions.isNotEmpty()) {
                sessions.map { it.duration }.average().toInt()
            } else 0
            android.util.Log.d("StudyRepository", "Average session duration: $averageSessionDuration")
            
            val uniqueDays = sessions.map { it.startTime / (24 * 60 * 60 * 1000) }.distinct()
            val totalDaysStudied = uniqueDays.size
            android.util.Log.d("StudyRepository", "Total days studied: $totalDaysStudied")
            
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
                android.util.Log.d("StudyRepository", "Generated stats: $stats")
            }
        }
        .map<StudyPatternStats, Result<StudyPatternStats>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { e -> 
            if (e !is kotlinx.coroutines.CancellationException) {
                android.util.Log.e("StudyRepository", "Error calculating stats", e)
                emit(Result.Error(Exception(e)))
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

    // Helper function to add test data
    suspend fun addTestData() {
        android.util.Log.d("StudyRepository", "Starting to add test data")
        
        try {
            // Add Preliminary Subjects
            val preliminarySubjects = listOf(
                SubjectEntity(
                    subjectId = 0L,
                    name = "History",
                    description = "Indian History - Ancient, Medieval, Modern and World History",
                    type = SubjectType.PRELIMINARY,
                    iconUrl = null,
                    totalTopics = 45,
                    completedTopics = 0,
                    orderIndex = 1
                ),
                SubjectEntity(
                    subjectId = 0L,
                    name = "Geography",
                    description = "Physical, Indian and World Geography",
                    type = SubjectType.PRELIMINARY,
                    iconUrl = null,
                    totalTopics = 35,
                    completedTopics = 0,
                    orderIndex = 2
                ),
                SubjectEntity(
                    subjectId = 0L,
                    name = "Polity",
                    description = "Indian Constitution and Political System",
                    type = SubjectType.PRELIMINARY,
                    iconUrl = null,
                    totalTopics = 30,
                    completedTopics = 0,
                    orderIndex = 3
                )
            )
            
            android.util.Log.d("StudyRepository", "Creating preliminary subjects")
            val subjectIds = preliminarySubjects.map { subject ->
                subjectDao.insertSubject(subject)
            }
            android.util.Log.d("StudyRepository", "Created ${subjectIds.size} subjects")

            // Add topics for History
            val historyTopics = listOf(
                TopicEntity(
                    id = 0L,
                    name = "Ancient India",
                    description = "Prehistoric Period to Gupta Dynasty",
                    subjectId = subjectIds[0],
                    importance = 5,
                    status = TopicStatus.NOT_STARTED
                ),
                TopicEntity(
                    id = 0L,
                    name = "Medieval India",
                    description = "Delhi Sultanate to Mughal Empire",
                    subjectId = subjectIds[0],
                    importance = 4,
                    status = TopicStatus.NOT_STARTED
                ),
                TopicEntity(
                    id = 0L,
                    name = "Modern India",
                    description = "British Period to Independence",
                    subjectId = subjectIds[0],
                    importance = 5,
                    status = TopicStatus.NOT_STARTED
                )
            )

            // Add topics for Geography
            val geographyTopics = listOf(
                TopicEntity(
                    id = 0L,
                    name = "Physical Geography",
                    description = "Geomorphology and Oceanography",
                    subjectId = subjectIds[1],
                    importance = 5,
                    status = TopicStatus.NOT_STARTED
                ),
                TopicEntity(
                    id = 0L,
                    name = "Indian Geography",
                    description = "Physical Features and Climate",
                    subjectId = subjectIds[1],
                    importance = 5,
                    status = TopicStatus.NOT_STARTED
                ),
                TopicEntity(
                    id = 0L,
                    name = "Economic Geography",
                    description = "Resources and Industries",
                    subjectId = subjectIds[1],
                    importance = 4,
                    status = TopicStatus.NOT_STARTED
                )
            )

            // Add topics for Polity
            val polityTopics = listOf(
                TopicEntity(
                    id = 0L,
                    name = "Indian Constitution",
                    description = "Constitutional Framework and Features",
                    subjectId = subjectIds[2],
                    importance = 5,
                    status = TopicStatus.NOT_STARTED
                ),
                TopicEntity(
                    id = 0L,
                    name = "Fundamental Rights",
                    description = "Rights and Duties of Citizens",
                    subjectId = subjectIds[2],
                    importance = 5,
                    status = TopicStatus.NOT_STARTED
                ),
                TopicEntity(
                    id = 0L,
                    name = "Union Government",
                    description = "Parliament and Executive",
                    subjectId = subjectIds[2],
                    importance = 4,
                    status = TopicStatus.NOT_STARTED
                )
            )

            android.util.Log.d("StudyRepository", "Creating topics for all subjects")
            val allTopics = historyTopics + geographyTopics + polityTopics
            val topicIds = allTopics.map { topic ->
                topicDao.insertTopic(topic)
            }
            android.util.Log.d("StudyRepository", "Created ${topicIds.size} topics")

            // Create sample study sessions
            val currentTime = System.currentTimeMillis()
            val oneDayMillis = 24 * 60 * 60 * 1000L
            
            // Create sessions for different topics
            val testSessions = listOf(
                // Ancient India sessions
                StudySessionEntity(
                    startTime = currentTime - (2 * 60 * 60 * 1000),
                    duration = 45 * 60 * 1000,
                    sessionType = SessionType.FOCUS
                ),
                // Physical Geography sessions
                StudySessionEntity(
                    startTime = currentTime - oneDayMillis - (5 * 60 * 60 * 1000),
                    duration = 60 * 60 * 1000,
                    sessionType = SessionType.FOCUS
                ),
                // Indian Constitution sessions
                StudySessionEntity(
                    startTime = currentTime - (2 * oneDayMillis) - (3 * 60 * 60 * 1000),
                    duration = 30 * 60 * 1000,
                    sessionType = SessionType.FOCUS
                )
            )

            android.util.Log.d("StudyRepository", "Creating ${testSessions.size} study sessions")

            // Insert sessions and link them to topics
            testSessions.forEachIndexed { index, session ->
                android.util.Log.d("StudyRepository", "Inserting session ${index + 1}")
                try {
                    val sessionId = studySessionDao.insertSession(session)
                    // Link each session to a different topic
                    val topicId = topicIds[index % topicIds.size]
                    studySessionDao.insertSessionTopicRef(
                        StudySessionTopicCrossRef(sessionId = sessionId, topicId = topicId)
                    )
                    android.util.Log.d("StudyRepository", "Created session $sessionId linked to topic $topicId")
                } catch (e: Exception) {
                    android.util.Log.e("StudyRepository", "Error creating session", e)
                    throw e
                }
            }
            
            android.util.Log.d("StudyRepository", "Successfully added all test data")
        } catch (e: Exception) {
            android.util.Log.e("StudyRepository", "Error adding test data", e)
            throw e  // Re-throw to ensure error is propagated
        }
        android.util.Log.d("StudyRepository", "Finished adding test data")
    }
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