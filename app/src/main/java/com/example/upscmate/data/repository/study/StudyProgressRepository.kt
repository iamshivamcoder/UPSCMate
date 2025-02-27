package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.model.Result
import com.example.upscmate.utils.FlowExtensions.asResult
import com.example.upscmate.utils.FlowExtensions.asNonNullResult
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Singleton
class StudyProgressRepository @Inject constructor(
    private val studyProgressDao: StudyProgressDao
) {
    // Constants
    companion object {
        private const val DEFAULT_USER_ID = 1L
        private val MILLIS_PER_DAY = TimeUnit.DAYS.toMillis(1)
    }

    // Get current study goal
    fun getCurrentGoal(): Flow<Result<StudyGoalEntity?>> =
        studyProgressDao.getCurrentGoal(DEFAULT_USER_ID).asResult()

    // Create or update study goal
    suspend fun setStudyGoal(dailyMinutes: Int, weeklyMinutes: Int): Result<Long> {
        return try {
            val goal = StudyGoalEntity(
                userId = DEFAULT_USER_ID,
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

    // Get today's progress
    fun getTodayProgress(): Flow<Result<DailyProgressEntity?>> =
        studyProgressDao.getDailyProgress(
            getNormalizedDay(System.currentTimeMillis()),
            DEFAULT_USER_ID
        ).asResult()

    // Get last 7 days progress
    fun getWeeklyProgress(): Flow<Result<List<DailyProgressEntity>>> =
        studyProgressDao.getLastSevenDaysProgress(DEFAULT_USER_ID).asResult()

    // Update daily progress
    suspend fun updateDailyProgress(
        totalMinutes: Int,
        focusMinutes: Int,
        breakMinutes: Int,
        sessionsCompleted: Int
    ): Result<Unit> {
        return try {
            val currentGoal = studyProgressDao.getCurrentGoal(DEFAULT_USER_ID).first()
            val todayDate = getNormalizedDay(System.currentTimeMillis())
            
            val progress = DailyProgressEntity(
                date = todayDate,
                userId = DEFAULT_USER_ID,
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

    // Get current streak
    fun getCurrentStreak(): Flow<Result<Int>> {
        val currentTime = System.currentTimeMillis()
        val thirtyDaysAgo = currentTime - (30 * MILLIS_PER_DAY)
        
        return studyProgressDao.getStreakCount(
            DEFAULT_USER_ID,
            thirtyDaysAgo,
            currentTime
        ).map<Int, Result<Int>> { Result.Success(it) }
        .catch { e -> emit(Result.Error(Exception(e))) }
    }

    // Get total study time for date range
    fun getTotalStudyTime(startDate: Long, endDate: Long): Flow<Result<Int>> =
        studyProgressDao.getTotalStudyTime(DEFAULT_USER_ID, startDate, endDate)
            .asNonNullResult()

    // Helper function to normalize time to start of day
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