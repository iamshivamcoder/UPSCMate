package com.example.upscmate.data.repository.study

import androidx.room.Transaction
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.ValidationResult
import com.example.upscmate.data.model.firestore.FirestoreTopicRevision
import com.example.upscmate.data.model.study.StudySessionValidation
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.domain.model.study.calculateNextRevision
import com.example.upscmate.util.Resource
import com.example.upscmate.util.core.FlowUtils.asResult
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface FlashcardRepository {
    suspend fun getById(id: Long): Flashcard?
    fun getAll(): Flow<List<Flashcard>>
    fun getByTopic(topicId: Long): Flow<List<Flashcard>>
    fun getDueForReview(currentTime: Long = System.currentTimeMillis()): Flow<List<Flashcard>>
    fun getByDifficulty(difficulty: FlashcardDifficulty): Flow<List<Flashcard>>
    fun getBySubject(subjectId: Long): Flow<List<Flashcard>>
    fun getCountByTopic(topicId: Long): Flow<Int>
    
    suspend fun create(flashcard: Flashcard): Long
    suspend fun update(flashcard: Flashcard)
    suspend fun delete(id: Long)
    
    suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long = System.currentTimeMillis(),
        confidenceLevel: Int,
        difficulty: FlashcardDifficulty
    )

    /**
     * Saves multiple flashcards at once
     * @param flashcards List of flashcards to save
     * @return List of inserted IDs
     */
    suspend fun saveFlashcards(flashcards: List<com.example.upscmate.data.model.study.flashcard.FlashCard>): List<Long>
}

@Singleton
class RevisionRepository @Inject constructor(
    private val topicRevisionDao: TopicRevisionDao,
    private val topicDao: TopicDao,
    private val firestoreRepository: FirestoreRepository,
    private val authRepository: AuthRepository
) {
    suspend fun scheduleTopicRevision(
        topicId: Long,
        confidence: Float = 0.5f
    ): Long {
        return withContext(Dispatchers.IO) {
            try {
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                val userId = authRepository.getCurrentUserId() ?: return@withContext -1L

                if (existingRevision != null) {
                    val nextRevisionDate = calculateNextRevision(
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidenceLevel = confidence
                    )

                    val updatedRevision = existingRevision.copy(
                        lastRevisedDate = System.currentTimeMillis(),
                        nextRevisionDate = nextRevisionDate.time,
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidence = confidence
                    )

                    topicRevisionDao.updateRevision(updatedRevision)

                    val firestoreRevision = FirestoreTopicRevision(
                        id = updatedRevision.id.toString(),
                        userId = userId,
                        topicId = updatedRevision.topicId,
                        lastRevisedDate = Timestamp(Date(updatedRevision.lastRevisedDate)),
                        nextRevisionDate = Timestamp(Date(updatedRevision.nextRevisionDate)),
                        repetitionCount = updatedRevision.repetitionCount,
                        easeFactor = updatedRevision.easeFactor,
                        confidence = updatedRevision.confidence
                    )
                    firestoreRepository.updateTopicRevision(firestoreRevision)

                    return@withContext existingRevision.id
                } else {
                    val nextRevisionDate = calculateNextRevision(
                        repetitionCount = 0,
                        confidenceLevel = confidence
                    )

                    val newRevision = TopicRevisionEntity(
                        topicId = topicId,
                        nextRevisionDate = nextRevisionDate.time,
                        confidence = confidence
                    )

                    val localId = topicRevisionDao.insertRevision(newRevision)

                    val firestoreRevision = FirestoreTopicRevision(
                        id = localId.toString(),
                        userId = userId,
                        topicId = newRevision.topicId,
                        lastRevisedDate = Timestamp(Date(newRevision.lastRevisedDate)),
                        nextRevisionDate = Timestamp(Date(newRevision.nextRevisionDate)),
                        repetitionCount = newRevision.repetitionCount,
                        easeFactor = newRevision.easeFactor,
                        confidence = newRevision.confidence
                    )
                    firestoreRepository.createTopicRevision(firestoreRevision)

                    return@withContext localId
                }
            } catch (e: Exception) {
                Timber.Forest.e(e, "Failed to schedule topic revision for topic ${'$'}topicId")
                return@withContext -1L
            }
        }
    }

    suspend fun markTopicAsRevised(
        topicId: Long,
        confidence: Float
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                    ?: return@withContext false

                val nextRevisionDate = calculateNextRevision(
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidenceLevel = confidence
                )

                val updatedRevision = existingRevision.copy(
                    lastRevisedDate = System.currentTimeMillis(),
                    nextRevisionDate = nextRevisionDate.time,
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidence = confidence
                )

                topicRevisionDao.updateRevision(updatedRevision)

                val userId = authRepository.getCurrentUserId() ?: return@withContext false
                val firestoreRevision = FirestoreTopicRevision(
                    id = updatedRevision.id.toString(),
                    userId = userId,
                    topicId = updatedRevision.topicId,
                    lastRevisedDate = Timestamp(Date(updatedRevision.lastRevisedDate)),
                    nextRevisionDate = Timestamp(Date(updatedRevision.nextRevisionDate)),
                    repetitionCount = updatedRevision.repetitionCount,
                    easeFactor = updatedRevision.easeFactor,
                    confidence = updatedRevision.confidence
                )
                firestoreRepository.updateTopicRevision(firestoreRevision)

                return@withContext true
            } catch (e: Exception) {
                Timber.Forest.e(e, "Failed to mark topic as revised: ${'$'}topicId")
                return@withContext false
            }
        }
    }

    fun getDueRevisions(): Flow<List<RevisionSchedule>> {
        val userId = authRepository.getCurrentUserId() ?: return emptyFlow()
        return firestoreRepository.getDueTopicRevisionsFlow(userId).map { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data.map { firestoreRevision ->
                        val topic = topicDao.getTopicByIdSync(firestoreRevision.topicId)
                        RevisionSchedule(
                            topicId = firestoreRevision.topicId,
                            lastRevisedDate = firestoreRevision.lastRevisedDate.toDate(),
                            nextRevisionDate = firestoreRevision.nextRevisionDate.toDate(),
                            repetitionCount = firestoreRevision.repetitionCount,
                            easeFactor = firestoreRevision.easeFactor,
                            topicName = topic?.name ?: "Unknown Topic",
                            subjectName = topic?.subjectId?.let {
                                topicDao.getSubjectNameByIdSync(it)
                            } ?: "Unknown Subject",
                            confidence = firestoreRevision.confidence
                        )
                    }
                }
                is Resource.Error -> {
                    Timber.Forest.e(resource.exception, "Error fetching due revisions from Firestore")
                    emptyList()
                }
                is Resource.Loading -> {
                    emptyList()
                }
            }
        }
    }

    fun getDueRevisions(limit: Int): Flow<List<RevisionSchedule>> {
        return getDueRevisions().map { it.take(limit) }
    }

    fun getDueRevisionsCount(): Flow<Int> {
        val userId = authRepository.getCurrentUserId() ?: return flowOf(0)
        return firestoreRepository.getDueTopicRevisionsFlow(userId).map { resource ->
            when (resource) {
                is Resource.Success -> resource.data.size
                is Resource.Error -> {
                    Timber.Forest.e(resource.exception, "Error fetching due revisions count from Firestore")
                    0
                }
                is Resource.Loading -> {
                    0
                }
            }
        }
    }
}

// Content of StudyRepository.kt
@Singleton
class StudyRepository @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val userManager: UserManager
) {
    companion object

    fun getSessionsByDate(date: Long): Flow<Result<List<StudySessionEntity>>> =
        studySessionDao.getSessionsByDate(date, userManager.userIdForDatabase).asResult()

    fun getRecentSessions(limit: Int = 10): Flow<Result<List<StudySessionEntity>>> =
        studySessionDao.getRecentSessions(limit, userManager.userIdForDatabase)
            .onEach { sessions ->
                Timber.d("Fetched ${'$'}{sessions.size} recent sessions")
                if (sessions.isEmpty()) {
                    Timber.w("No study sessions found in database")
                } else {
                    sessions.forEach { session ->
                        Timber.d("Session: startTime=${'$'}{session.startTime}, duration=${'$'}{session.duration}, type=${'$'}{session.sessionType}")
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
    suspend fun updateSession(_session: StudySessionEntity): Result<Unit> {
        return try {
            val validation = StudySessionValidation.validateSession(_session)
            when (validation) {
                is ValidationResult.Invalid ->
                    Result.Error(Exception(validation.errors.joinToString()))
                is ValidationResult.Valid -> {
                    studySessionDao.updateSession(_session)
                    Result.Success(Unit)
                }
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getStudyPatternStats(
        startDate: Long,
        endDate: Long
    ): Flow<Result<StudyPatternStats>> = studySessionDao.getSessionsBetweenDates(startDate, endDate, userManager.userIdForDatabase)
        .map { sessions ->
            Timber.d("Calculating stats for ${'$'}{sessions.size} sessions")
            sessions.forEach { session ->
                Timber.d("Processing session: startTime=${'$'}{session.startTime}, duration=${'$'}{session.duration}, type=${'$'}{session.sessionType}")
            }

            val focusSessions = sessions.filter { it.sessionType == SessionType.FOCUS }
            Timber.d("Found ${'$'}{focusSessions.size} focus sessions")

            val totalFocusTime = focusSessions.sumOf { it.duration }
            Timber.d("Total focus time: ${'$'}totalFocusTime")

            val averageSessionDuration = if (sessions.isNotEmpty()) {
                sessions.map { it.duration }.average().toInt()
            } else 0
            Timber.d("Average session duration: ${'$'}averageSessionDuration")

            val uniqueDays = sessions.map { it.startTime / (24 * 60 * 60 * 1000) }.distinct()
            val totalDaysStudied = uniqueDays.size
            Timber.d("Total days studied: ${'$'}totalDaysStudied")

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
            ).also { _ ->
                Timber.d("Generated stats: ${'$'}_")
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

    fun addTestData() {
        Timber.d("Skipping test data creation - using real user data only")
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

@Singleton
class RevisionTrackingRepository @Inject constructor(
    private val topicDao: TopicDao
) {
    companion object {
        private val ONE_WEEK = TimeUnit.DAYS.toMillis(7)
        private val ONE_MONTH = TimeUnit.DAYS.toMillis(30)
    }

    fun getDueRevisions(limit: Int = 5): Flow<Result<List<TopicEntity>>> =
        topicDao.getInProgressTopics(limit)
            .asResult()

    fun getTopicProgress(topicId: Long): Flow<Result<Float>> = flow {
        val topic = topicDao.getTopicById(topicId)
        topic?.let {
            val progress = when (it.status) {
                TopicStatus.NOT_STARTED -> 0f
                TopicStatus.IN_PROGRESS -> {
                    val daysSinceStart = (System.currentTimeMillis() - (it.lastStudied
                        ?: 0)) / TimeUnit.DAYS.toMillis(1)
                    val progressValue = (it.revisionCount.toFloat() / 5f).coerceIn(0f, 1f)
                    if (daysSinceStart > 30) progressValue * 0.8f else progressValue
                }

                TopicStatus.STUDIED -> 1f // Added this branch
                TopicStatus.COMPLETED -> 1f
            }
            emit(Result.Success(progress))
        } ?: emit(Result.Error(Exception("Topic not found")))
    }

    suspend fun getSubjectProgress(subjectId: Long): Float {
        val completedCount = topicDao.getCompletedTopicsCount(subjectId)
        val totalTopics = topicDao.getTopicsBySubject(subjectId)
            .first().size
        return if (totalTopics > 0) completedCount.toFloat() / totalTopics else 0f
    }

    suspend fun markTopicAsRevised(topicId: Long) {
        topicDao.markTopicAsStudied(topicId)
    }

    fun getDaysSinceLastRevision(lastStudied: Long?): Int {
        if (lastStudied == null) return Int.MAX_VALUE
        return ((System.currentTimeMillis() - lastStudied) / TimeUnit.DAYS.toMillis(1)).toInt()
    }
}