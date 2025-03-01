package com.example.upscmate.domain.usecase.practice

import com.example.upscmate.data.repository.practice.MockTestRepository
import com.example.upscmate.domain.model.practice.MockTest
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import javax.inject.Inject

class CreateMockTestUseCase @Inject constructor(
    private val repository: MockTestRepository,
    private val mapper: MockTestMapper
) {
    suspend operator fun invoke(mockTest: MockTest): Result<Long> = runCatching {
        repository.insertMockTest(mapper.mapToEntity(mockTest))
    }
}