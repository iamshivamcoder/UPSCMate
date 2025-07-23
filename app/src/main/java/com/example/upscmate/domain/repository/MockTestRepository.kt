package com.example.upscmate.domain.repository

import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.domain.model.mocktest.MockTestQuestion
import kotlinx.coroutines.flow.Flow
import java.util.Date

interface MockTestRepository {
    // Mock Test Operations
    suspend fun createMockTest(mockTest: MockTest, questions: List<MockTestQuestion>): Long
    suspend fun updateMockTest(mockTest: MockTest)
    suspend fun deleteMockTest(mockTestId: Long)
    suspend fun getMockTestById(mockTestId: Long): MockTest?
    fun getAllMockTests(): Flow<List<MockTest>>
    fun getPendingMockTests(): Flow<List<MockTest>>
    fun getCompletedMockTests(): Flow<List<MockTest>>
    
    // Question Operations
    suspend fun getMockTestQuestions(mockTestId: Long): Flow<List<MockTestQuestion>>
    suspend fun getMockTestQuestionsByDifficulty(mockTestId: Long, difficulty: String): Flow<List<MockTestQuestion>>
    suspend fun getMockTestQuestionsBySubject(mockTestId: Long, subject: String): Flow<List<MockTestQuestion>>
    
    // Attempt Operations
    suspend fun recordAttempt(
        mockTestId: Long,
        questionId: Long,
        selectedOptionIndex: Int?,
        timeTaken: Long,
        isMarkedForReview: Boolean,
        isGuesswork: Boolean,
        confidence: Int?,
        notes: String?
    )
    
    suspend fun updateAttemptReview(
        mockTestId: Long,
        questionId: Long,
        isMarkedForReview: Boolean,
        notes: String?
    )
    
    suspend fun getMockTestAttempts(mockTestId: Long): Flow<Map<Long, MockTestQuestion>>
    
    // Analytics Operations
    suspend fun calculateTestScore(mockTestId: Long): Int
    suspend fun calculateTestAccuracy(mockTestId: Long): Float
    suspend fun getSubjectWisePerformance(mockTestId: Long): Map<String, Float>
    suspend fun getDifficultyWiseAccuracy(mockTestId: Long): Map<String, Float>
}