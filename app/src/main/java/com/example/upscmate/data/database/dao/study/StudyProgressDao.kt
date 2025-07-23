package com.example.upscmate.data.database.dao.study

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.study.DailyProgressEntity

@Dao
interface StudyProgressDao {
    // Study Goals
    @Query("SELECT * FROM study_goals WHERE isActive = 1 AND userId = :userId LIMIT 1")
    fun getCurrentGoal(userId: String): Flow<StudyGoalEntity?> // Changed userId to String

    @Insert
    suspend fun insertGoal(goal: StudyGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: StudyGoalEntity)

    // Daily Progress
    @Query("SELECT * FROM daily_progress WHERE date = :date AND userId = :userId")
    fun getDailyProgress(date: Long, userId: String): Flow<DailyProgressEntity?> // Changed userId to String

    @Query("""
        SELECT * FROM daily_progress 
        WHERE date BETWEEN :startDate AND :endDate 
        AND userId = :userId 
        ORDER BY date DESC
    """)
    fun getProgressRange(startDate: Long, endDate: Long, userId: String): Flow<List<DailyProgressEntity>> // Changed userId to String

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyProgress(progress: DailyProgressEntity)

    @Query("""
        SELECT COUNT(*) FROM daily_progress 
        WHERE userId = :userId 
        AND goalAchieved = 1 
        AND date >= :startDate 
        AND date <= :endDate
    """)
    fun getStreakCount(userId: String, startDate: Long, endDate: Long): Flow<Int> // Changed userId to String

    @Query("""
        SELECT SUM(totalStudyTime) 
        FROM daily_progress 
        WHERE userId = :userId 
        AND date >= :startDate 
        AND date <= :endDate
    """)
    fun getTotalStudyTime(userId: String, startDate: Long, endDate: Long): Flow<Int?> // Changed userId to String

    @Transaction
    @Query("""
        SELECT * FROM daily_progress 
        WHERE userId = :userId 
        ORDER BY date DESC 
        LIMIT 7
    """)
    fun getLastSevenDaysProgress(userId: String): Flow<List<DailyProgressEntity>> // Changed userId to String
}