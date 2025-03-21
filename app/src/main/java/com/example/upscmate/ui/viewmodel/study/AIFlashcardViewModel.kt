package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.domain.usecase.ai.GenerateFlashcardsUseCase
import com.example.upscmate.domain.util.Result
import com.example.upscmate.util.AIResponseProcessor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class AIFlashcardViewModel @Inject constructor(
    private val generateFlashcardsUseCase: GenerateFlashcardsUseCase
) : ViewModel() {

    // UI states
    sealed class FlashcardGenerationState {
        object Initial : FlashcardGenerationState()
        object Loading : FlashcardGenerationState()
        data class Success(val flashcards: AIFlashcardSet) : FlashcardGenerationState()
        data class Error(val message: String) : FlashcardGenerationState()
    }

    private val _generationState = MutableStateFlow<FlashcardGenerationState>(FlashcardGenerationState.Initial)
    val generationState: StateFlow<FlashcardGenerationState> = _generationState.asStateFlow()

    private val _topic = MutableStateFlow("")
    val topic: StateFlow<String> = _topic.asStateFlow()

    private val _count = MutableStateFlow(10)
    val count: StateFlow<Int> = _count.asStateFlow()

    // Selected deck ID to add flashcards to
    private val _selectedDeckId = MutableStateFlow<Long?>(null)
    val selectedDeckId: StateFlow<Long?> = _selectedDeckId.asStateFlow()

    fun updateTopic(newTopic: String) {
        _topic.value = newTopic
    }

    fun updateCount(newCount: Int) {
        if (newCount in 1..20) {
            _count.value = newCount
        }
    }

    fun setSelectedDeckId(deckId: Long?) {
        _selectedDeckId.value = deckId
    }

    fun generateFlashcards() {
        val currentTopic = _topic.value
        val currentCount = _count.value

        if (currentTopic.isBlank()) {
            _generationState.value = FlashcardGenerationState.Error("Please enter a topic")
            return
        }

        _generationState.value = FlashcardGenerationState.Loading

        viewModelScope.launch {
            try {
                val result = generateFlashcardsUseCase.invoke(currentTopic, currentCount)
                
                when (result) {
                    is Result.Success -> {
                        val flashcardSet = AIResponseProcessor.parseFlashcardsFromResponse(result.data)
                        
                        if (flashcardSet != null) {
                            _generationState.value = FlashcardGenerationState.Success(flashcardSet)
                        } else {
                            _generationState.value = FlashcardGenerationState.Error(
                                "Failed to parse the generated flashcards"
                            )
                        }
                    }
                    is Result.Error -> {
                        _generationState.value = FlashcardGenerationState.Error(
                            result.message
                        )
                        Timber.e(result.exception, "Error generating flashcards for topic: $currentTopic")
                    }
                    is Result.Loading -> {
                        _generationState.value = FlashcardGenerationState.Loading
                    }
                }
            } catch (e: Exception) {
                _generationState.value = FlashcardGenerationState.Error(
                    e.message ?: "An unexpected error occurred"
                )
                Timber.e(e, "Unexpected error during flashcard generation for topic: $currentTopic")
            }
        }
    }

    fun clearState() {
        _generationState.value = FlashcardGenerationState.Initial
        _topic.value = ""
        _count.value = 10
        _selectedDeckId.value = null
    }

    fun saveFlashcards(flashcards: List<AIFlashcard>, deckId: Long) {
        // In a complete implementation, this would save the generated flashcards to the database
        // This can be expanded later when needed
        
        // For now, we just log that we would save these flashcards
        Timber.d("Would save ${flashcards.size} flashcards to deck $deckId")

        viewModelScope.launch {
            // Convert AIFlashcard to FlashCard and save them
            val convertedCards = flashcards.map { aiFlashcard ->
                FlashCard(
                    id = 0, // The database will assign an ID
                    front = aiFlashcard.front,
                    back = aiFlashcard.back,
                    deckId = deckId,
                    difficulty = Difficulty.MEDIUM, // Default difficulty
                    lastReviewed = System.currentTimeMillis()
                )
            }

            // This is where you'd save to the repository in a full implementation
            // flashcardRepository.addCardsToDataBase(convertedCards, deckId)

            // For now, simulate success
            _generationState.value = FlashcardGenerationState.Initial

            // Clear input fields after saving
            clearState()
        }
    }
}