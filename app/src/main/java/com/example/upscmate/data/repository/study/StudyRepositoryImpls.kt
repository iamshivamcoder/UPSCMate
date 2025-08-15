package com.example.upscmate.data.repository.study

// Imports from StudyRepository.kt
import androidx.room.Transaction
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.manager.UserManager // Also in StudyProgressRepository.kt
import com.example.upscmate.data.model.Result // Also in StudyProgressRepository.kt, RevisionTrackingRepository.kt
import com.example.upscmate.data.model.ValidationResult
import com.example.upscmate.data.model.study.StudySessionValidation
import com.example.upscmate.util.core.FlowUtils.asResult // Also in StudyProgressRepository.kt, RevisionTrackingRepository.kt
import kotlinx.coroutines.Dispatchers // Also in RevisionRepository.kt, FlashcardRepositoryImpl.kt
import kotlinx.coroutines.flow.Flow // Also in RevisionRepository.kt, FlashcardRepositoryImpl.kt, StudyStreakRepositoryImpl.kt
import kotlinx.coroutines.flow.catch // Also in StudyProgressRepository.kt
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map // Also in RevisionRepository.kt, FlashcardRepositoryImpl.kt, StudyProgressRepository.kt
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import timber.log.Timber // Also in RevisionRepository.kt
import javax.inject.Inject // Also in RevisionRepository.kt, StudyProgressRepository.kt, RevisionTrackingRepository.kt, FlashcardRepositoryImpl.kt, StudyStreakRepositoryImpl.kt
import javax.inject.Singleton // Also in RevisionRepository.kt, StudyProgressRepository.kt, RevisionTrackingRepository.kt, FlashcardRepositoryImpl.kt, StudyStreakRepositoryImpl.kt

// Imports from RevisionRepository.kt
import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao // Also in RevisionTrackingRepository.kt
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
import com.example.upscmate.data.model.firestore.FirestoreTopicRevision
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.domain.model.study.calculateNextRevision
import com.example.upscmate.util.Resource // Specific to RevisionRepository.kt for its internal when/is check
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext // Also in FlashcardRepositoryImpl.kt
import java.util.Date // Also in StudyStreakRepositoryImpl.kt (but Calendar is used there)

// Imports from StudyProgressRepository.kt
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.util.core.FlowUtils.asNonNullResult
import kotlinx.coroutines.flow.first // Specific to StudyProgressRepository
// import kotlinx.coroutines.flow.* // Wildcard, covered by specific imports
import java.util.Calendar // Also in StudyStreakRepositoryImpl.kt
import java.util.concurrent.TimeUnit // Also in RevisionTrackingRepository.kt, StudyStreakRepositoryImpl.kt

// Imports from RevisionTrackingRepository.kt
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.flow // Specific to RevisionTrackingRepository

// Imports from FlashcardRepositoryImpl.kt
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.mapper.study.FlashcardMapper
import kotlinx.coroutines.CoroutineDispatcher

// Imports from StudyStreakRepositoryImpl.kt
import com.example.upscmate.domain.model.study.Badge
// import com.example.upscmate.domain.model.study.BadgeType // Not used in provided snippet
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.repository.StudyStreakRepository // Domain interface
// com.example.upscmate.domain.util.Result as DomainResult // Alias for domain.util.Result if needed, using FQN for now
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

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
                Timber.e(e, "Failed to schedule topic revision for topic $topicId")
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
                Timber.e(e, "Failed to mark topic as revised: $topicId")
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
                    Timber.e(resource.exception, "Error fetching due revisions from Firestore")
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
                    Timber.e(resource.exception, "Error fetching due revisions count from Firestore")
                    0
                }
                is Resource.Loading -> {
                    0
                }
            }
        }
    }
}

@Singleton
class StudyProgressRepository @Inject constructor(
    private val studyProgressDao: StudyProgressDao,
    private val userManager: UserManager 
) {
    companion object {
        private val MILLIS_PER_DAY = TimeUnit.DAYS.toMillis(1)
        private const val DEFAULT_USER_ID = "demo_user_11"
    }

    private val currentUserId: String
        get() = userManager.currentUserId ?: DEFAULT_USER_ID

    fun getCurrentGoal(): Flow<Result<StudyGoalEntity?>> =
        studyProgressDao.getCurrentGoal(currentUserId).asResult()

    suspend fun setStudyGoal(dailyMinutes: Int, weeklyMinutes: Int): Result<Long> {
        return try {
            val goal = StudyGoalEntity(
                userId = currentUserId,
                dailyTimeTarget = dailyMinutes,
                weeklyTimeTarget = weeklyMinutes,
                startDate = System.currentTimeMillis()
            )
            val goalId = studyProgressDao.insertGoal(goal)
            Result.Success(goalId)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getTodayProgress(): Flow<Result<DailyProgressEntity?>> =
        studyProgressDao.getDailyProgress(
            getNormalizedDay(System.currentTimeMillis()),
            currentUserId
        ).asResult()

    fun getWeeklyProgress(): Flow<Result<List<DailyProgressEntity>>> =
        studyProgressDao.getLastSevenDaysProgress(currentUserId).asResult()

    suspend fun updateDailyProgress(
        totalMinutes: Int,
        focusMinutes: Int,
        breakMinutes: Int,
        sessionsCompleted: Int
    ): Result<Unit> {
        return try {
            val currentGoal = studyProgressDao.getCurrentGoal(currentUserId).first()
            val todayDate = getNormalizedDay(System.currentTimeMillis())
            
            val progress = DailyProgressEntity(
                date = todayDate,
                userId = currentUserId,
                totalStudyTime = totalMinutes,
                focusTime = focusMinutes,
                breakTime = breakMinutes,
                sessionsCompleted = sessionsCompleted,
                goalAchieved = currentGoal?.let { totalMinutes >= it.dailyTimeTarget } ?: false
            )
            
            studyProgressDao.upsertDailyProgress(progress)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    fun getCurrentStreak(): Flow<Result<Int>> {
        val currentTime = System.currentTimeMillis()
        val thirtyDaysAgo = currentTime - (30 * MILLIS_PER_DAY)
        
        return studyProgressDao.getStreakCount(
            currentUserId,
            thirtyDaysAgo,
            currentTime
        ).map<Int, Result<Int>> { Result.Success(it) }
        .catch { e -> emit(Result.Error(Exception(e))) }
    }

    fun getTotalStudyTime(startDate: Long, endDate: Long): Flow<Result<Int>> =
        studyProgressDao.getTotalStudyTime(currentUserId, startDate, endDate)
            .asNonNullResult()

    private fun getNormalizedDay(timeMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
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
                    val daysSinceStart = (System.currentTimeMillis() - (it.lastStudied ?: 0)) / TimeUnit.DAYS.toMillis(1)
                    val progressValue = (it.revisionCount.toFloat() / 5f).coerceIn(0f, 1f)
                    if (daysSinceStart > 30) progressValue * 0.8f else progressValue
                }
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

@Singleton
class FlashcardRepositoryImpl @Inject constructor(
    private val flashcardDao: FlashcardDao,
    private val mapper: FlashcardMapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : FlashcardRepository {

    override suspend fun getById(id: Long): Flashcard? = withContext(dispatcher) {
        flashcardDao.getById(id)?.let { mapper.mapToDomain(it) }
    }

    override fun getAll(): Flow<List<Flashcard>> =
        flashcardDao.getAll().map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getByTopic(topicId: Long): Flow<List<Flashcard>> =
        flashcardDao.getByTopic(topicId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getDueForReview(currentTime: Long): Flow<List<Flashcard>> =
        flashcardDao.getDueForReview(currentTime).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getByDifficulty(difficulty: FlashcardDifficulty): Flow<List<Flashcard>> =
        flashcardDao.getByDifficulty(difficulty.name).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getBySubject(subjectId: Long): Flow<List<Flashcard>> =
        flashcardDao.getBySubject(subjectId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getCountByTopic(topicId: Long): Flow<Int> =
        flashcardDao.getCountByTopic(topicId)

    override suspend fun create(flashcard: Flashcard): Long = withContext(dispatcher) {
        flashcardDao.insert(mapper.mapToEntity(flashcard))
    }

    override suspend fun update(flashcard: Flashcard) = withContext(dispatcher) {
        flashcardDao.update(mapper.mapToEntity(flashcard))
    }

    override suspend fun delete(id: Long) = withContext(dispatcher) {
        flashcardDao.deleteById(id)
    }

    override suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long,
        confidenceLevel: Int,
        difficulty: FlashcardDifficulty
    ) = withContext(dispatcher) {
        val nextReviewDate = calculateNextReviewDate(reviewTime, confidenceLevel)
        
        flashcardDao.updateReviewStatus(
            id = id,
            reviewTime = reviewTime,
            nextReviewDate = nextReviewDate,
            confidenceLevel = confidenceLevel,
            difficulty = difficulty.name
        )
    }

    override suspend fun saveFlashcards(flashcards: List<FlashCard>): List<Long> =
        withContext(dispatcher) {
            val domainFlashcards = flashcards.map { flashcard ->
                com.example.upscmate.domain.model.study.Flashcard(
                    id = 0, 
                    front = flashcard.front,
                    back = flashcard.back,
                    topicId = flashcard.deckId, 
                    difficulty = when (flashcard.difficulty) {
                        com.example.upscmate.data.model.study.flashcard.Difficulty.EASY ->
                            com.example.upscmate.data.database.entity.study.FlashcardDifficulty.EASY

                        com.example.upscmate.data.model.study.flashcard.Difficulty.MEDIUM ->
                            com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM

                        com.example.upscmate.data.model.study.flashcard.Difficulty.HARD ->
                            com.example.upscmate.data.database.entity.study.FlashcardDifficulty.HARD
                    },
                    confidenceLevel = 0,
                    reviewCount = 0,
                    lastReviewed = flashcard.lastReviewed,
                    nextReviewDate = calculateNextReviewDate(System.currentTimeMillis(), 0)
                )
            }

            val ids = mutableListOf<Long>()
            for (fcard in domainFlashcards) {
                ids.add(create(fcard))
            }

            return@withContext ids
        }

    private fun calculateNextReviewDate(currentTime: Long, confidenceLevel: Int): Long {
        val baseIntervalHours = when (confidenceLevel) {
            0 -> 1 
            1 -> 4 
            2 -> 8 
            3 -> 24 
            4 -> 72 
            5 -> 168 
            else -> 24
        }
        
        return currentTime + (baseIntervalHours * 60 * 60 * 1000)
    }
}

@Singleton
class StudyStreakRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : StudyStreakRepository {

    private val _studyStreakFlow = MutableStateFlow(StudyStreak(0, 0, 0))
    
    init {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val currentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                        val longestStreak = document.getLong("longestStreak")?.toInt() ?: 0
                        val lastStudyDate = document.getTimestamp("lastStudyDate")?.toDate()
                        
                        val lastStudyTimestamp = lastStudyDate?.time ?: 0
                        
                        _studyStreakFlow.value = StudyStreak(
                            currentStreak = currentStreak,
                            longestStreak = longestStreak,
                            lastStudyDate = lastStudyTimestamp
                        )
                    }
                }
                .addOnFailureListener {
                    // Error loading study streak - silent fail
                }
        }
    }

    override suspend fun getStudyStreak(): com.example.upscmate.domain.util.Result<StudyStreak> { 
        val userId =
            auth.currentUser?.uid ?: return com.example.upscmate.domain.util.Result.Error(Exception("User not authenticated"))
        
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .get()
                .await()
            
            if (document.exists()) {
                val currentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                val longestStreak = document.getLong("longestStreak")?.toInt() ?: 0
                val lastStudyDate = document.getTimestamp("lastStudyDate")?.toDate()

                val lastStudyTimestamp = lastStudyDate?.time ?: 0
                
                val streak = StudyStreak(
                    currentStreak = currentStreak,
                    longestStreak = longestStreak,
                    lastStudyDate = lastStudyTimestamp
                )
                
                com.example.upscmate.domain.util.Result.Success(streak)
            } else {
                com.example.upscmate.domain.util.Result.Success(StudyStreak(0, 0, 0))
            }
        } catch (e: Exception) {
            com.example.upscmate.domain.util.Result.Error(e)
        }
    }

    override fun getStudyStreakFlow(): Flow<StudyStreak> {
        return _studyStreakFlow.asStateFlow()
    }

    override suspend fun recordStudyActivity(): com.example.upscmate.domain.util.Result<StudyStreak> { 
        val userId =
            auth.currentUser?.uid ?: return com.example.upscmate.domain.util.Result.Error(Exception("User not authenticated"))
        
        try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .get()
                .await()
            
            val calendar = Calendar.getInstance()
            val today = calendar.time
            
            val currentStreakValue: Int
            val longestStreakValue: Int
            
            if (document.exists()) {
                val lastStudyDate = document.getTimestamp("lastStudyDate")?.toDate()
                val existingCurrentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                val existingLongestStreak = document.getLong("longestStreak")?.toInt() ?: 0
                
                if (lastStudyDate != null) {
                    val diffInMillis = today.time - lastStudyDate.time
                    val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                    
                    currentStreakValue = when {
                        diffInDays == 0L -> existingCurrentStreak
                        diffInDays == 1L -> existingCurrent Streak + 1
                        else -> 1
                    }
                } else {
                    currentStreakValue = 1
                }
                
                longestStreakValue = maxOf(existingLongestStreak, currentStreakValue)
            } else {
                currentStreakValue = 1
                longestStreakValue = 1
            }
            
            firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .set(mapOf(
                    "currentStreak" to currentStreakValue,
                    "longestStreak" to longestStreakValue,
                    "lastStudyDate" to today
                ))
                .await()
            
            val updatedStreak = StudyStreak(
                currentStreak = currentStreakValue,
                longestStreak = longestStreakValue,
                lastStudyDate = today.time
            )
            
            _studyStreakFlow.value = updatedStreak
            
            return com.example.upscmate.domain.util.Result.Success(updatedStreak)
        } catch (e: Exception) {
            return com.example.upscmate.domain.util.Result.Error(e)
        }
    }

    override suspend fun checkAndGrantBadges(): com.example.upscmate.domain.util.Result<List<Badge>> { 
        val userId =
            auth.currentUser?.uid ?: return com.example.upscmate.domain.util.Result.Error(Exception("User not authenticated"))
        
        try {
            val streakResult = getStudyStreak()
            if (streakResult is com.example.upscmate.domain.util.Result.Error) {
                return com.example.upscmate.domain.util.Result.Error(
                    Exception("Failed to check badges"),
                    streakResult.message 
                )
            }
            
            val currentStreakValue = (streakResult as com.example.upscmate.domain.util.Result.Success).data.currentStreak
            val newBadges = mutableListOf<Badge>()
            
            when {
                currentStreakValue >= 30 -> {
                    addBadgeIfNew(userId, Badge.createStreak(30))?.let {
                        newBadges.add(it)
                    }
                }
                currentStreakValue >= 14 -> {
                    addBadgeIfNew(userId, Badge.createStreak(14))?.let {
                        newBadges.add(it)
                    }
                }
                currentStreakValue >= 7 -> {
                    addBadgeIfNew(userId, Badge.createStreak(7))?.let {
                        newBadges.add(it)
                    }
                }
                currentStreakValue >= 3 -> {
                    addBadgeIfNew(userId, Badge.createStreak(3))?.let {
                        newBadges.add(it)
                    }
                }
            }
            
            return com.example.upscmate.domain.util.Result.Success(newBadges)
        } catch (e: Exception) {
            return com.example.upscmate.domain.util.Result.Error(e)
        }
    }

    private suspend fun addBadgeIfNew(userId: String, badge: Badge): Badge? {
        val badgeDoc = firestore.collection("users")
            .document(userId)
            .collection("badges")
            .document(badge.id)
            .get()
            .await()
            
        if (!badgeDoc.exists()) {
            firestore.collection("users")
                .document(userId)
                .collection("badges")
                .document(badge.id)
                .set(badge)
                .await()
                
            return badge
        }
        
        return null
    }

    override suspend fun markBadgeAsViewed(badgeId: String): com.example.upscmate.domain.util.Result<Unit> { 
        val userId =
            auth.currentUser?.uid ?: return com.example.upscmate.domain.util.Result.Error(Exception("User not authenticated"))
        
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("badges")
                .document(badgeId)
                .update("isNew", false)
                .await()
                
            com.example.upscmate.domain.util.Result.Success(Unit)
        } catch (e: Exception) {
            return com.example.upscmate.domain.util.Result.Error(e)
        }
    }

    override suspend fun getAllBadges(): com.example.upscmate.domain.util.Result<List<Badge>> { 
        val userId =
            auth.currentUser?.uid ?: return com.example.upscmate.domain.util.Result.Error(Exception("User not authenticated"))
        
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("badges")
                .get()
                .await()
                
            val badges = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Badge::class.java)
            }
            
            com.example.upscmate.domain.util.Result.Success(badges)
        } catch (e: Exception) {
            return com.example.upscmate.domain.util.Result.Error(e)
        }
    }

    override suspend fun getNewBadges(): com.example.upscmate.domain.util.Result<List<Badge>> { 
        val userId =
            auth.currentUser?.uid ?: return com.example.upscmate.domain.util.Result.Error(Exception("User not authenticated"))
        
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("badges")
                .whereEqualTo("isNew", true)
                .get()
                .await()
                
            val badges = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Badge::class.java)
            }
            
            com.example.upscmate.domain.util.Result.Success(badges)
        } catch (e: Exception) {
            return com.example.upscmate.domain.util.Result.Error(e)
        }
    }
}
