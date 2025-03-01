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
        timeTaken: Long
    ): Result<MockTest> = runCatching {
        val mockTest = repository.getMockTestById(mockTestId)?.let { mapper.mapToDomain(it) }
            ?: throw IllegalArgumentException("Mock test not found")

        val evaluatedTest = mockTest.copy(
            score = score,
            accuracy = accuracy,
            timeTaken = timeTaken,
            completedAt = Date(),
            isCompleted = true
        )

        repository.updateMockTest(mapper.mapToEntity(evaluatedTest))
        evaluatedTest
    }
}