package com.example.upscmate.data.database.dao.practice

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.practice.MockTestAttemptEntity
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import com.example.upscmate.data.database.entity.practice.MockTestQuestionEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface MockTestDao {
    @Query("SELECT * FROM mock_tests_new ORDER BY createdAt DESC")
    fun getAllMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests_new WHERE id = :id")
    suspend fun getMockTestById(id: Long): MockTestEntity?

    @Query("SELECT * FROM mock_tests_new WHERE isCompleted = 0")
    fun getPendingMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests_new WHERE isCompleted = 1")
    fun getCompletedMockTests(): Flow<List<MockTestEntity>>

    @Query("""
        SELECT * FROM mock_tests_new 
        WHERE completedAt BETWEEN :startDate AND :endDate
        AND isCompleted = 1
        ORDER BY completedAt DESC
    """)
    fun getMockTestsByDateRange(startDate: Date, endDate: Date): Flow<List<MockTestEntity>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertMockTest(mockTest: MockTestEntity): Long

    @Update
    suspend fun updateMockTest(mockTest: MockTestEntity)

    @Delete
    suspend fun deleteMockTest(mockTest: MockTestEntity)

    @Query("DELETE FROM mock_tests_new WHERE id = :id")
    suspend fun deleteMockTestById(id: Long)

    // Mock Test Question Operations
    @Query("SELECT * FROM mock_test_questions WHERE mockTestId = :mockTestId ORDER BY orderNumber")
    fun getMockTestQuestions(mockTestId: Long): Flow<List<MockTestQuestionEntity>>

    @Query("SELECT * FROM mock_test_questions WHERE mockTestId = :mockTestId AND difficulty = :difficulty ORDER BY orderNumber")
    fun getMockTestQuestionsByDifficulty(mockTestId: Long, difficulty: String): Flow<List<MockTestQuestionEntity>>

    @Query("SELECT * FROM mock_test_questions WHERE mockTestId = :mockTestId AND subject = :subject ORDER BY orderNumber")
    fun getMockTestQuestionsBySubject(mockTestId: Long, subject: String): Flow<List<MockTestQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertMockTestQuestion(question: MockTestQuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertMockTestQuestions(questions: List<MockTestQuestionEntity>)

    @Update
    suspend fun updateMockTestQuestion(question: MockTestQuestionEntity)

    @Delete
    suspend fun deleteMockTestQuestion(question: MockTestQuestionEntity)

    @Query("DELETE FROM mock_test_questions WHERE mockTestId = :mockTestId")
    suspend fun deleteMockTestQuestions(mockTestId: Long)

    // Mock Test Attempt Operations
    @Query("SELECT * FROM mock_test_attempts WHERE mockTestId = :mockTestId")
    fun getMockTestAttempts(mockTestId: Long): Flow<List<MockTestAttemptEntity>>

    @Query("SELECT * FROM mock_test_attempts WHERE mockTestId = :mockTestId AND questionId = :questionId")
    suspend fun getMockTestAttempt(mockTestId: Long, questionId: Long): MockTestAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertMockTestAttempt(attempt: MockTestAttemptEntity): Long

    @Update
    suspend fun updateMockTestAttempt(attempt: MockTestAttemptEntity)

    @Delete
    suspend fun deleteMockTestAttempt(attempt: MockTestAttemptEntity)

    @Query("DELETE FROM mock_test_attempts WHERE mockTestId = :mockTestId")
    suspend fun deleteMockTestAttempts(mockTestId: Long)

    // Transactions
    @Transaction
    suspend fun createMockTestWithQuestions(mockTest: MockTestEntity, questions: List<MockTestQuestionEntity>): Long {
        val mockTestId = insertMockTest(mockTest)
        insertMockTestQuestions(questions.map { it.copy(mockTestId = mockTestId) })
        return mockTestId
    }

    @Transaction
    suspend fun updateMockTestWithQuestions(mockTest: MockTestEntity, questions: List<MockTestQuestionEntity>) {
        updateMockTest(mockTest)
        deleteMockTestQuestions(mockTest.id)
        insertMockTestQuestions(questions.map { it.copy(mockTestId = mockTest.id) })
    }

    @Transaction
    suspend fun deleteMockTestWithQuestionsAndAttempts(mockTestId: Long) {
        deleteMockTestAttempts(mockTestId)
        deleteMockTestQuestions(mockTestId)
        deleteMockTestById(mockTestId)
    }
}