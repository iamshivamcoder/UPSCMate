package com.example.upscmate.data.repository.study
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.domain.mapper.study.FlashcardMapper
import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.repository.StudyStreakRepository
import com.example.upscmate.util.core.FlowUtils.asNonNullResult
import com.example.upscmate.util.core.FlowUtils.asResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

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

    override suspend fun getStudyStreak(): kotlin.Result<StudyStreak> {
        val userId =
            auth.currentUser?.uid
                ?: return kotlin.Result.failure(Exception("User not authenticated"))
        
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

                kotlin.Result.success(streak)
            } else {
                kotlin.Result.success(StudyStreak(0, 0, 0))
            }
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }
    }

    override fun getStudyStreakFlow(): Flow<StudyStreak> {
        return _studyStreakFlow.asStateFlow()
    }

    override suspend fun recordStudyActivity(): kotlin.Result<StudyStreak> {
        val userId =
            auth.currentUser?.uid
                ?: return kotlin.Result.failure(Exception("User not authenticated"))
        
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
                        diffInDays == 1L -> existingCurrentStreak + 1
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

            return kotlin.Result.success(updatedStreak)
        } catch (e: Exception) {
            return kotlin.Result.failure(e)
        }
    }

    override suspend fun checkAndGrantBadges(): kotlin.Result<List<Badge>> {
        val userId =
            auth.currentUser?.uid
                ?: return kotlin.Result.failure(Exception("User not authenticated"))
        
        try {
            val streakResult = getStudyStreak()
            var currentStreakValue = 0
            streakResult.fold(
                onSuccess = { currentStreakValue = it.currentStreak },
                onFailure = { return kotlin.Result.failure(it) }
            )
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

            return kotlin.Result.success(newBadges)
        } catch (e: Exception) {
            return kotlin.Result.failure(e)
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

    override suspend fun markBadgeAsViewed(badgeId: String): kotlin.Result<Unit> {
        val userId =
            auth.currentUser?.uid
                ?: return kotlin.Result.failure(Exception("User not authenticated"))
        
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("badges")
                .document(badgeId)
                .update("isNew", false)
                .await()

            kotlin.Result.success(Unit)
        } catch (e: Exception) {
            return kotlin.Result.failure(e)
        }
    }

    override suspend fun getAllBadges(): kotlin.Result<List<Badge>> {
        val userId =
            auth.currentUser?.uid
                ?: return kotlin.Result.failure(Exception("User not authenticated"))
        
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("badges")
                .get()
                .await()
                
            val badges = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Badge::class.java)
            }

            kotlin.Result.success(badges)
        } catch (e: Exception) {
            return kotlin.Result.failure(e)
        }
    }

    override suspend fun getNewBadges(): kotlin.Result<List<Badge>> {
        val userId =
            auth.currentUser?.uid
                ?: return kotlin.Result.failure(Exception("User not authenticated"))
        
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

            kotlin.Result.success(badges)
        } catch (e: Exception) {
            return kotlin.Result.failure(e)
        }
    }
}
