package com.example.upscmate.domain.usecase.practice

import com.example.upscmate.data.repository.practice.MockTestRepository
import com.example.upscmate.domain.model.practice.MockTest
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import java.util.Date
import javax.inject.Inject

class EvaluateMockTestUseCase @Inject constructor(
    private val repository: MockTestRepository,
    private val mapper: MockTestMapper
) {
    suspend operator fun invoke(
        mockTestId: Long,
        score: Int,
        accuracy: Float,
        timeTaken: Long,
        attemptedQuestions: Int,
        correctAnswers: Int,
        incorrectAnswers: Int,
        skippedQuestions: Int,
        averageTimePerQuestion: Float?,
        subjectWisePerformance: Map<String, Float>?,
        difficultyWiseAccuracy: Map<String, Float>?
    ): Result<MockTest> = runCatching {
        val mockTest = repository.getMockTestById(mockTestId)?.let { mapper.mapToDomain(it) }
            ?: throw IllegalArgumentException("Mock test not found")

        val evaluatedTest = mockTest.copy(
            score = score,
            accuracy = accuracy,
            timeTaken = timeTaken,
            completedAt = Date(),
            isCompleted = true,
            attemptedQuestions = attemptedQuestions,
            correctAnswers = correctAnswers,
            incorrectAnswers = incorrectAnswers,
            skippedQuestions = skippedQuestions,
            averageTimePerQuestion = averageTimePerQuestion,
            subjectWisePerformance = subjectWisePerformance,
            difficultyWiseAccuracy = difficultyWiseAccuracy
        )

        repository.updateMockTest(mapper.mapToEntity(evaluatedTest))
        evaluatedTest
    }
}