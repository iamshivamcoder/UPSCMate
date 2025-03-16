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
import com.example.upscmate.data.manager.UserManager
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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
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
        Timber.d("Starting to add test data")
        
        withContext(Dispatchers.IO) {
            try {
                // Ensure transaction safety for the entire operation
                runCatching {
                    // First, verify if test data already exists to avoid duplication
                    val existingSubjects = subjectDao.getAllSubjects().firstOrNull()
                    if (!existingSubjects.isNullOrEmpty()) {
                        Timber.d("Test data already exists, skipping creation")
                        return@withContext
                    }
                    
                    // Add Preliminary Subjects - FIRST to avoid foreign key constraint violations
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
                    
                    Timber.d("Creating preliminary subjects")
                    val subjectIds = mutableListOf<Long>()
                    
                    // Use insertAllSubjects for better transaction handling
                    try {
                        subjectIds.addAll(subjectDao.insertAllSubjects(preliminarySubjects))
                        Timber.d("Created ${subjectIds.size} subjects with IDs: $subjectIds")
                    } catch (e: Exception) {
                        Timber.e(e, "Error creating subject entries")
                        return@runCatching
                    }
                    
                    // VERIFY subjects exist before adding topics
                    if (subjectIds.isEmpty() || subjectIds.any { it <= 0 }) {
                        Timber.e("Failed to create subjects properly, aborting topic creation")
                        return@runCatching
                    }
                    
                    // Now create topics with valid subject IDs
                    val allTopics = mutableListOf<TopicEntity>()
                    
                    // Add topics for History
                    if (subjectIds.size > 0) {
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
                        allTopics.addAll(historyTopics)
                    }
                    
                    // Add topics for Geography
                    if (subjectIds.size > 1) {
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
                        allTopics.addAll(geographyTopics)
                    }
                    
                    // Add topics for Polity
                    if (subjectIds.size > 2) {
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
                        allTopics.addAll(polityTopics)
                    }
                    
                    if (allTopics.isEmpty()) {
                        Timber.e("No topics to create, aborting")
                        return@runCatching
                    }
                    
                    Timber.d("Creating topics for all subjects")
                    val topicIds = mutableListOf<Long>()
                    
                    // Insert all topics in a single transaction for better performance
                    try {
                        topicIds.addAll(topicDao.insertAllTopics(allTopics))
                        Timber.d("Created ${topicIds.size} topics with IDs: $topicIds")
                    } catch (e: Exception) {
                        Timber.e(e, "Error creating topic entries: ${e.message}")
                        return@runCatching
                    }
                    
                    // VERIFY topics exist before creating sessions
                    if (topicIds.isEmpty() || topicIds.any { it <= 0 }) {
                        Timber.e("Failed to create topics properly, skipping session creation")
                        return@runCatching
                    }
                    
                    // Create sample study sessions
                    val currentTime = System.currentTimeMillis()
                    val oneDayMillis = 24 * 60 * 60 * 1000L
                    
                    // Create sessions for different topics
                    val testSessions = listOf(
                        // Ancient India sessions
                        StudySessionEntity(
                            userId = userManager.userIdForDatabase,
                            startTime = currentTime - (2 * 60 * 60 * 1000),
                            duration = 45 * 60 * 1000,
                            sessionType = SessionType.FOCUS
                        ),
                        // Physical Geography sessions
                        StudySessionEntity(
                            userId = userManager.userIdForDatabase,
                            startTime = currentTime - oneDayMillis - (5 * 60 * 60 * 1000),
                            duration = 60 * 60 * 1000,
                            sessionType = SessionType.FOCUS
                        ),
                        // Indian Constitution sessions
                        StudySessionEntity(
                            userId = userManager.userIdForDatabase,
                            startTime = currentTime - (2 * oneDayMillis) - (3 * 60 * 60 * 1000),
                            duration = 30 * 60 * 1000,
                            sessionType = SessionType.FOCUS
                        )
                    )
                    
                    Timber.d("Creating ${testSessions.size} study sessions")
                    
                    // Insert sessions and link them to topics - using bulk insert for efficiency
                    val sessionIds = studySessionDao.insertAllSessions(testSessions)
                    Timber.d("Created ${sessionIds.size} study sessions with IDs: $sessionIds")
                    
                    // Create cross-references between sessions and topics
                    val crossRefs = mutableListOf<StudySessionTopicCrossRef>()
                    
                    sessionIds.forEachIndexed { index, sessionId ->
                        if (topicIds.size > index) {
                            crossRefs.add(StudySessionTopicCrossRef(sessionId = sessionId, topicId = topicIds[index]))
                        }
                    }
                    
                    // Insert all cross-references in a single transaction
                    if (crossRefs.isNotEmpty()) {
                        try {
                            studySessionDao.insertAllSessionTopicRefs(crossRefs)
                            Timber.d("Created ${crossRefs.size} session-topic references")
                        } catch (e: Exception) {
                            Timber.e(e, "Error creating session-topic references")
                        }
                    }
                    
                    Timber.d("Successfully added all test data")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error adding test data (Ask Gemini)")
            }
        }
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