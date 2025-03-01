package com.example.upscmate.data.database.dao.practice

import androidx.room.*
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface MockTestDao {
    @Query("SELECT * FROM mock_tests ORDER BY createdAt DESC")
    fun getAllMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests WHERE id = :id")
    suspend fun getMockTestById(id: Long): MockTestEntity?

    @Query("SELECT * FROM mock_tests WHERE isCompleted = 0")
    fun getPendingMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests WHERE isCompleted = 1")
    fun getCompletedMockTests(): Flow<List<MockTestEntity>>

    @Query("""
        SELECT * FROM mock_tests 
        WHERE completedAt BETWEEN :startDate AND :endDate
        AND isCompleted = 1
        ORDER BY completedAt DESC
    """)
    fun getMockTestsByDateRange(startDate: Date, endDate: Date): Flow<List<MockTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTest(mockTest: MockTestEntity): Long

    @Update
    suspend fun updateMockTest(mockTest: MockTestEntity)

    @Delete
    suspend fun deleteMockTest(mockTest: MockTestEntity)

    @Query("DELETE FROM mock_tests WHERE id = :id")
    suspend fun deleteMockTestById(id: Long)
}