package com.example.upscmate.domain.usecase.ai

import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.domain.util.Result
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Use case for performing AI-powered search
 */
class SearchWithAIUseCase @Inject constructor(
    private val aiRepository: AIRepository
) {

    suspend fun execute(parameters: String): Result<String> = withContext(Dispatchers.IO) {
        return@withContext aiRepository.searchWithAI(parameters)
    }
}