package com.example.upscmate.domain.usecase.practice

import com.example.upscmate.domain.repository.MockTestRepository
import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.domain.model.mocktest.MockTestQuestion
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CreateMockTestUseCase @Inject constructor(
    private val repository: MockTestRepository,
    private val mapper: MockTestMapper
) {
    suspend operator fun invoke(mockTest: MockTest, questions: List<MockTestQuestion>): Result<Long> = runCatching {
        repository.createMockTest(mockTest, questions)
    }
}