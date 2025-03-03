package com.example.upscmate.data.database.dao.study

import androidx.room.*
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MockTestDao {
    @Insert
    suspend fun insertMockTest(mockTest: MockTestEntity): Long

    @Update
    suspend fun updateMockTest(mockTest: MockTestEntity)

    @Query("SELECT * FROM mock_tests WHERE id = :id")
    suspend fun getMockTestById(id: Long): MockTestEntity?

    @Query("SELECT * FROM mock_tests ORDER BY createdAt DESC")
    fun getAllMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests WHERE isCompleted = 0")
    fun getPendingTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests WHERE isCompleted = 1")
    fun getCompletedTests(): Flow<List<MockTestEntity>>

    @Transaction
    suspend fun startTest(id: Long): MockTestEntity? {
        val test = getMockTestById(id) ?: return null
        if (test.startedAt != null) return test

        val updatedTest = test.copy(startedAt = java.util.Date())
        updateMockTest(updatedTest)
        return updatedTest
    }

    @Transaction
    suspend fun completeTest(
        id: Long,
        score: Int,
        accuracy: Float,
    ): MockTestEntity? {
        val test = getMockTestById(id) ?: return null
        if (test.isCompleted) return test

        val updatedTest = test.copy(
            completedAt = java.util.Date(),
            isCompleted = true,
            score = score,
            accuracy = accuracy
        )
        updateMockTest(updatedTest)
        return updatedTest
    }
}