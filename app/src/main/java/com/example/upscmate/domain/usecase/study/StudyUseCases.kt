package com.example.upscmate.domain.usecase.study

// Consolidated Imports:
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.usecase.FlowUseCase
import com.example.upscmate.domain.usecase.UseCase
import kotlinx.coroutines.flow.first // From GetDueFlashcardsUseCase.kt
import kotlinx.coroutines.flow.single // From GetFlashcardUseCase.kt
import javax.inject.Inject

// Content from GetFlashcardUseCase.kt
class GetFlashcardByIdUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<Long, Flashcard?>() {
    override suspend fun execute(parameters: Long): Flashcard? =
        repository.getById(parameters)
}

class GetAllFlashcardsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, List<Flashcard>>() {
    override suspend fun execute(parameters: Unit): List<Flashcard> =
        repository.getAll().single()
}

class GetFlashcardsByTopicUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {
    override suspend fun execute(parameters: Long): List<Flashcard> =
        repository.getByTopic(parameters).single()
}

class GetFlashcardsBySubjectUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {
    override suspend fun execute(parameters: Long): List<Flashcard> =
        repository.getBySubject(parameters).single()
}

// Content from CreateFlashcardUseCase.kt
data class CreateFlashcardParams(
    val front: String,
    val back: String,
    val topicId: Long,
    val difficulty: FlashcardDifficulty = FlashcardDifficulty.MEDIUM
)

class CreateFlashcardUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<CreateFlashcardParams, Long>() {

    override suspend fun execute(parameters: CreateFlashcardParams): Long {
        val flashcard = Flashcard(
            front = parameters.front,
            back = parameters.back,
            topicId = parameters.topicId,
            difficulty = parameters.difficulty,
            nextReviewDate = calculateInitialReviewDate(),
            reviewCount = 0,
            lastReviewed = null,
            confidenceLevel = 0
        )
        
        return repository.create(flashcard)
    }

    private fun calculateInitialReviewDate(): Long {
        // Initial review in 1 hour
        return System.currentTimeMillis() + (1 * 60 * 60 * 1000)
    }
}

// Content from DeleteFlashcardUseCase.kt
class DeleteFlashcardUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<Long, Unit>() {

    override suspend fun execute(parameters: Long) {
        // Check if flashcard exists before attempting to delete
        repository.getById(parameters)
            ?: throw IllegalArgumentException("Flashcard not found with id: $parameters")
            
        repository.delete(parameters)
    }
}

// Content from UpdateFlashcardUseCase.kt
data class UpdateFlashcardParams(
    val id: Long,
    val front: String? = null,
    val back: String? = null,
    val topicId: Long? = null,
    val difficulty: FlashcardDifficulty? = null
)

class UpdateFlashcardUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<UpdateFlashcardParams, Unit>() {

    override suspend fun execute(parameters: UpdateFlashcardParams) {
        val existingFlashcard = repository.getById(parameters.id)
            ?: throw IllegalArgumentException("Flashcard not found with id: ${parameters.id}")
            
        val updatedFlashcard = existingFlashcard.copy(
            front = parameters.front ?: existingFlashcard.front,
            back = parameters.back ?: existingFlashcard.back,
            topicId = parameters.topicId ?: existingFlashcard.topicId,
            difficulty = parameters.difficulty ?: existingFlashcard.difficulty,
            updatedAt = System.currentTimeMillis()
        )
        
        repository.update(updatedFlashcard)
    }
}

data class UpdateFlashcardReviewParams(
    val id: Long,
    val confidenceLevel: Int,
    val difficulty: FlashcardDifficulty
)

class UpdateFlashcardReviewUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<UpdateFlashcardReviewParams, Unit>() {

    override suspend fun execute(parameters: UpdateFlashcardReviewParams) {
        repository.updateReviewStatus(
            id = parameters.id,
            reviewTime = System.currentTimeMillis(),
            confidenceLevel = parameters.confidenceLevel,
            difficulty = parameters.difficulty
        )
    }
}

// Content from GetDueFlashcardsUseCase.kt
class GetDueFlashcardsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, List<Flashcard>>() {

    override suspend fun execute(parameters: Unit): List<Flashcard> =
        repository.getDueForReview(System.currentTimeMillis()).first()
}

// Optional: Get count of due flashcards for quick status check
class GetDueFlashcardsCountUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, Int>() {

    override suspend fun execute(parameters: Unit): Int =
        repository.getDueForReview(System.currentTimeMillis()).first().size
}

// For topic-specific review sessions
class GetDueFlashcardsByTopicUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {

    override suspend fun execute(parameters: Long): List<Flashcard> =
        repository.getByTopic(parameters)
            .first()
            .filter { 
                it.nextReviewDate <= System.currentTimeMillis() 
            }
} // added closing brace here