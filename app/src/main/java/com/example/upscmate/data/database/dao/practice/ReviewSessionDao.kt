package com.example.upscmate.data.database.dao.practice

import androidx.room.*
import com.example.upscmate.data.database.entity.practice.ReviewSessionEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface ReviewSessionDao {
    @Query("SELECT * FROM review_sessions ORDER BY createdAt DESC")
    fun getAllReviewSessions(): Flow<List<ReviewSessionEntity>>

    @Query("SELECT * FROM review_sessions WHERE id = :id")
    suspend fun getReviewSessionById(id: Long): ReviewSessionEntity?

    @Query("SELECT * FROM review_sessions WHERE mockTestId = :mockTestId")
    fun getReviewSessionsForTest(mockTestId: Long): Flow<List<ReviewSessionEntity>>

    @Query("SELECT * FROM review_sessions WHERE isCompleted = 0")
    fun getIncompleteReviewSessions(): Flow<List<ReviewSessionEntity>>

    @Query("""
        SELECT * FROM review_sessions 
        WHERE startTime BETWEEN :startDate AND :endDate
        ORDER BY startTime DESC
    """)
    fun getReviewSessionsByDateRange(startDate: Date, endDate: Date): Flow<List<ReviewSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewSession(reviewSession: ReviewSessionEntity): Long

    @Update
    suspend fun updateReviewSession(reviewSession: ReviewSessionEntity)

    @Delete
    suspend fun deleteReviewSession(reviewSession: ReviewSessionEntity)

    @Query("DELETE FROM review_sessions WHERE mockTestId = :mockTestId")
    suspend fun deleteReviewSessionsForTest(mockTestId: Long)
}