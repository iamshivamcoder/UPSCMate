package com.example.upscmate.domain.usecase.ai

import com.example.upscmate.data.model.Result // Changed import
import com.example.upscmate.domain.repository.AIRepository
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Use case for performing AI-powered search
 */
class SearchWithAIUseCase @Inject constructor(
    private val aiRepository: AIRepository
) {

    suspend fun execute(parameters: String): Result<String> = withContext(Dispatchers.IO) { // Should now refer to com.example.upscmate.data.model.Result
        return@withContext aiRepository.searchWithAI(parameters)
    }
}