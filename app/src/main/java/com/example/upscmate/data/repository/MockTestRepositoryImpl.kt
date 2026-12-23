package com.example.upscmate.data.repository

import com.example.upscmate.data.database.dao.practice.MockTestDao
import com.example.upscmate.data.database.entity.practice.MockTestAttemptEntity
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.domain.model.mocktest.MockTestQuestion
import com.example.upscmate.domain.repository.MockTestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import timber.log.Timber
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockTestRepositoryImpl @Inject constructor(
    private val mockTestDao: MockTestDao,
    private val mapper: MockTestMapper
) : MockTestRepository {
    
    override suspend fun createMockTest(mockTest: MockTest, questions: List<MockTestQuestion>): Long {
        return mockTestDao.createMockTestWithQuestions(
            mapper.mapToEntity(mockTest),
            questions.map { mapper.toQuestionEntity(it) }
        )
    }

    override suspend fun updateMockTest(mockTest: MockTest) {
        mockTestDao.updateMockTest(mapper.mapToEntity(mockTest))
    }

    override suspend fun deleteMockTest(mockTestId: Long) {
        mockTestDao.deleteMockTestById(mockTestId)
    }

    override suspend fun getMockTestById(mockTestId: Long): MockTest? {
        return try {
            val mockTest = mockTestDao.getMockTestById(mockTestId) ?: return null
            val questions = mockTestDao.getMockTestQuestions(mockTestId).first()
            val attempts = mockTestDao.getMockTestAttempts(mockTestId).first()
            
            // Log successful data retrieval
            Timber.tag("MockTestRepository").d("Retrieved mock test with ID: $mockTestId, with ${questions.size} questions and ${attempts.size} attempts")
            
            mapper.toDomain(mockTest, questions, attempts)
        } catch (e: Exception) {
            Timber.tag("MockTestRepository").e(e, "Error retrieving mock test with ID: $mockTestId")
            null
        }
    }

    override fun getAllMockTests(): Flow<List<MockTest>> {
        return mockTestDao.getAllMockTests()
            .map { mockTests ->
                Timber.tag("MockTestRepository").d("Fetched ${mockTests.size} mock tests")
                mockTests.mapNotNull { mockTest ->
                    try {
                        val questions = mockTestDao.getMockTestQuestions(mockTest.id).first()
                        val attempts = mockTestDao.getMockTestAttempts(mockTest.id).first()
                        mapper.toDomain(mockTest, questions, attempts)
                    } catch (e: Exception) {
                        Timber.tag("MockTestRepository").e(e, "Error mapping mock test ${mockTest.id}")
                        null
                    }
                }
            }
    }

    override fun getPendingMockTests(): Flow<List<MockTest>> {
        return mockTestDao.getPendingMockTests().map { mockTests ->
            mockTests.map { mockTest ->
                val questions = mockTestDao.getMockTestQuestions(mockTest.id).first()
                val attempts = mockTestDao.getMockTestAttempts(mockTest.id).first()
                mapper.toDomain(mockTest, questions, attempts)
            }
        }
    }

    override fun getCompletedMockTests(): Flow<List<MockTest>> {
        return mockTestDao.getCompletedMockTests().map { mockTests ->
            mockTests.map { mockTest ->
                val questions = mockTestDao.getMockTestQuestions(mockTest.id).first()
                val attempts = mockTestDao.getMockTestAttempts(mockTest.id).first()
                mapper.toDomain(mockTest, questions, attempts)
            }
        }
    }

    override suspend fun getMockTestQuestions(mockTestId: Long): Flow<List<MockTestQuestion>> {
        return mockTestDao.getMockTestQuestions(mockTestId)
            .map { questions -> questions.map { mapper.toQuestion(it) } }
    }

    override suspend fun getMockTestQuestionsByDifficulty(mockTestId: Long, difficulty: String): Flow<List<MockTestQuestion>> {
        return mockTestDao.getMockTestQuestionsByDifficulty(mockTestId, difficulty)
            .map { questions -> questions.map { mapper.toQuestion(it) } }
    }

    override suspend fun getMockTestQuestionsBySubject(mockTestId: Long, subject: String): Flow<List<MockTestQuestion>> {
        return mockTestDao.getMockTestQuestionsBySubject(mockTestId, subject)
            .map { questions -> questions.map { mapper.toQuestion(it) } }
    }

    override suspend fun recordAttempt(
        mockTestId: Long,
        questionId: Long,
        selectedOptionIndex: Int?,
        timeTaken: Long,
        isMarkedForReview: Boolean,
        isGuesswork: Boolean,
        confidence: Int?,
        notes: String?
    ) {
        try {
            // Use runCatching for better error handling
            val question = runCatching {
                mockTestDao.getMockTestQuestions(mockTestId).first()
                    .find { it.id == questionId }
            }.getOrNull() ?: run {
                Timber.tag("MockTestRepository").e("Question not found for mockTestId: $mockTestId, questionId: $questionId")
                throw IllegalStateException("Question not found for mockTestId: $mockTestId, questionId: $questionId")
            }

            val isCorrect = selectedOptionIndex?.let { it == question.correctOptionIndex }

            val attempt = MockTestAttemptEntity(
                mockTestId = mockTestId,
                questionId = questionId,
                selectedOptionIndex = selectedOptionIndex,
                isCorrect = isCorrect,
                timeTaken = timeTaken,
                isMarkedForReview = isMarkedForReview,
                isGuesswork = isGuesswork,
                confidence = confidence,
                notes = notes
            )

            val attemptId = mockTestDao.insertMockTestAttempt(attempt)
            Timber.tag("MockTestRepository").d("Recorded attempt (id: $attemptId) for question $questionId in test $mockTestId")
            
            // If the question was answered, update the test progress
            if (selectedOptionIndex != null) {
                updateTestProgress(mockTestId)
            }
            
        } catch (e: Exception) {
            Timber.tag("MockTestRepository").e(e, "Failed to record attempt")
            throw e
        }
    }

    /**
     * Updates the test progress metrics after an attempt is recorded
     */
    private suspend fun updateTestProgress(mockTestId: Long) {
        try {
            val mockTest = mockTestDao.getMockTestById(mockTestId) ?: return
            val questions = mockTestDao.getMockTestQuestions(mockTestId).first()
            val attempts = mockTestDao.getMockTestAttempts(mockTestId).first()
            
            val attemptedCount = attempts.count { it.selectedOptionIndex != null }
            val correctCount = attempts.count { it.isCorrect == true }
            val incorrectCount = attempts.count { it.isCorrect == false }
            val skippedCount = questions.size - attemptedCount
            
            val accuracy = if (attemptedCount > 0) {
                (correctCount.toFloat() / attemptedCount) * 100
            } else 0f
            
            // Only update necessary fields to avoid overriding other data
            val updatedTest = mockTest.copy(
                attemptedQuestions = attemptedCount,
                correctAnswers = correctCount,
                incorrectAnswers = incorrectCount,
                skippedQuestions = skippedCount,
                accuracy = accuracy,
                updatedAt = java.util.Date()
            )
            
            mockTestDao.updateMockTest(updatedTest)
            Timber.d("Updated test progress for $mockTestId: " +
                               "attempted=$attemptedCount, correct=$correctCount, accuracy=$accuracy%")
            
        } catch (e: Exception) {
            Timber.e(e, "Failed to update test progress")
        }
    }

    override suspend fun updateAttemptReview(
        mockTestId: Long,
        questionId: Long,
        isMarkedForReview: Boolean,
        notes: String?
    ) {
        val attempt = mockTestDao.getMockTestAttempt(mockTestId, questionId)
            ?: throw IllegalStateException("Attempt not found")

        mockTestDao.updateMockTestAttempt(attempt.copy(
            isMarkedForReview = isMarkedForReview,
            notes = notes
        ))
    }

    override suspend fun getMockTestAttempts(mockTestId: Long): Flow<Map<Long, MockTestQuestion>> {
        return combine(
            mockTestDao.getMockTestQuestions(mockTestId),
            mockTestDao.getMockTestAttempts(mockTestId)
        ) { questions, attempts ->
            questions.associate { question ->
                val attempt = attempts.find { it.questionId == question.id }
                question.id to mapper.toQuestion(question, attempt)
            }
        }
    }

    override suspend fun calculateTestScore(mockTestId: Long): Int {
        val mockTest = mockTestDao.getMockTestById(mockTestId)
            ?: throw IllegalStateException("Mock test not found")
        val questions = mockTestDao.getMockTestQuestions(mockTestId).first()
        val attempts = mockTestDao.getMockTestAttempts(mockTestId).first()

        val score = computeMockTestScore(
            items = questions.map { question ->
                val attempt = attempts.find { it.questionId == question.id }
                ScoreItem(
                    isCorrect = attempt?.isCorrect,
                    marks = question.marks ?: mockTest.marksPerQuestion,
                    negativeFraction = question.negativeMarks ?: mockTest.negativeMarking
                )
            }
        )
        return kotlin.math.round(score).toInt()
    }

    data class ScoreItem(
        val isCorrect: Boolean?,
        val marks: Int,
        val negativeFraction: Float
    )

    companion object {
        fun computeMockTestScore(items: List<ScoreItem>): Double {
            var score = 0.0
            items.forEach { item ->
                when (item.isCorrect) {
                    true -> score += item.marks.toDouble()
                    false -> score -= (item.negativeFraction.toDouble() * item.marks.toDouble())
                    null -> Unit
                }
            }
            return score
        }
    }

    override suspend fun calculateTestAccuracy(mockTestId: Long): Float {
        val attempts = mockTestDao.getMockTestAttempts(mockTestId).first()
        val totalAttempted = attempts.count { it.selectedOptionIndex != null }
        if (totalAttempted == 0) return 0f

        val correctAnswers = attempts.count { it.isCorrect == true }
        return (correctAnswers.toFloat() / totalAttempted) * 100
    }

    override suspend fun getSubjectWisePerformance(mockTestId: Long): Map<String, Float> {
        val questions = mockTestDao.getMockTestQuestions(mockTestId).first()
        val attempts = mockTestDao.getMockTestAttempts(mockTestId).first()

        return questions
            .groupBy { it.subject }
            .mapValues { (_, questions) ->
                val attempted = questions.count { question ->
                    attempts.any { it.questionId == question.id && it.selectedOptionIndex != null }
                }
                if (attempted == 0) 0f else {
                    val correct = questions.count { question ->
                        attempts.any { it.questionId == question.id && it.isCorrect == true }
                    }
                    (correct.toFloat() / attempted) * 100
                }
            }
    }

    override suspend fun getDifficultyWiseAccuracy(mockTestId: Long): Map<String, Float> {
        val questions = mockTestDao.getMockTestQuestions(mockTestId).first()
        val attempts = mockTestDao.getMockTestAttempts(mockTestId).first()

        return questions
            .groupBy { it.difficulty }
            .mapValues { (_, questions) ->
                val attempted = questions.count { question ->
                    attempts.any { it.questionId == question.id && it.selectedOptionIndex != null }
                }
                if (attempted == 0) 0f else {
                    val correct = questions.count { question ->
                        attempts.any { it.questionId == question.id && it.isCorrect == true }
                    }
                    (correct.toFloat() / attempted) * 100
                }
            }
    }
}