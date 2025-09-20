package com.example.upscmate.domain.usecase.practice

// Consolidated Imports:
import com.example.upscmate.domain.repository.MockTestRepository
import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.domain.model.mocktest.MockTestQuestion // From CreateMockTestUseCase.kt
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import java.util.Date // From EvaluateMockTestUseCase.kt
import javax.inject.Inject
import javax.inject.Singleton

// Content from CreateMockTestUseCase.kt
@Singleton
class CreateMockTestUseCase @Inject constructor(
    private val repository: MockTestRepository,
    private val mapper: MockTestMapper
) {
    suspend operator fun invoke(mockTest: MockTest, questions: List<MockTestQuestion>): Result<Long> = runCatching {
        repository.createMockTest(mockTest, questions)
    }
}

// Content from EvaluateMockTestUseCase.kt
@Singleton
class EvaluateMockTestUseCase @Inject constructor(
    private val repository: MockTestRepository,
    private val mapper: MockTestMapper
) {
    suspend operator fun invoke(mockTestId: Long): Result<MockTest> = runCatching {
        // Calculate test score and performance metrics
        val score = repository.calculateTestScore(mockTestId)
        val accuracy = repository.calculateTestAccuracy(mockTestId)
        val subjectWisePerformance = repository.getSubjectWisePerformance(mockTestId)
        val difficultyWiseAccuracy = repository.getDifficultyWiseAccuracy(mockTestId)

        // Get the mock test
        val mockTest = repository.getMockTestById(mockTestId)
            ?: throw IllegalArgumentException("Mock test not found")

        // Update the mock test with calculated results
        val updatedEntity = mockTest.mockTestEntity.copy(
            score = score,
            accuracy = accuracy,
            isCompleted = true,
            subjectWisePerformance = subjectWisePerformance,
            difficultyWiseAccuracy = difficultyWiseAccuracy
        )
        repository.updateMockTest(mockTest.copy(mockTestEntity = updatedEntity))

        // Return the updated mock test
        val updatedMockTest = mockTest.copy(mockTestEntity = updatedEntity)
        updatedMockTest
    }
}
