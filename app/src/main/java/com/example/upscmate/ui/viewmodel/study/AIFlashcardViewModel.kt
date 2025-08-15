package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.data.model.study.flashcard.FlashCardDeck
import com.example.upscmate.data.model.study.flashcard.FlashcardTemplateType
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository // Added this import
import com.example.upscmate.domain.usecase.ai.GenerateFlashcardsUseCase
import com.example.upscmate.domain.util.Result
import com.example.upscmate.util.AIResponseProcessor
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlinx.coroutines.flow.*

@HiltViewModel
class AIFlashcardViewModel @Inject constructor(
    private val generateFlashcardsUseCase: GenerateFlashcardsUseCase,
    private val flashcardRepository: FlashcardRepository,
    private val topicRepository: TopicRepository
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
    
    // Cache the selected deck name
    private val _selectedDeckName = MutableStateFlow<String>("No deck selected")
    val selectedDeckName: StateFlow<String> = _selectedDeckName.asStateFlow()

    private val _templateType = MutableStateFlow<FlashcardTemplateType>(FlashcardTemplateType.DEFAULT)
    val templateType: StateFlow<FlashcardTemplateType> = _templateType.asStateFlow()

    fun updateTopic(newTopic: String) {
        _topic.value = newTopic
    }

    fun updateCount(newCount: Int) {
        if (newCount in 1..20) {
            _count.value = newCount
        }
    }

    fun updateTemplateType(newTemplateType: FlashcardTemplateType) {
        _templateType.value = newTemplateType
    }

    fun setSelectedDeckId(deckId: Long?) {
        _selectedDeckId.value = deckId

        // Update deck name when ID changes
        if (deckId != null && deckId > 0) {
            _selectedDeckName.value = "Deck #$deckId"
            // Try to load the actual name in background
            viewModelScope.launch {
                try {
                    // Get all flashcards by topic ID (which is used as deck ID)
                    val cards = flashcardRepository.getByTopic(deckId).firstOrNull()
                    if (cards != null && cards.isNotEmpty()) {
                        val topic = topicRepository.getTopicById(deckId)
                        if (topic != null) {
                            _selectedDeckName.value = topic.name
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error retrieving deck name for ID: $deckId")
                }
            }
        } else {
            _selectedDeckName.value = "No deck selected"
        }
    }

    fun getDeckName(): String {
        return _selectedDeckName.value
    }

    fun generateFlashcards() {
        val currentTopic = _topic.value
        val currentCount = _count.value
        val currentTemplateType = _templateType.value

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
        _templateType.value = FlashcardTemplateType.DEFAULT
    }

    fun saveFlashcards(flashcards: List<AIFlashcard>, deckId: Long) {
        Timber.d("Saving ${flashcards.size} flashcards to deck $deckId")

        viewModelScope.launch {
            try {
                // Determine whether to create a new deck or use an existing one
                val actualDeckId = if (deckId > 0) {
                    // Use the provided deck ID
                    _selectedDeckId.value = deckId
                    Timber.d("Using existing deck with ID: $deckId")
                    deckId
                } else {
                    // Create a new deck/topic with the current topic name
                    val topicName = if (_topic.value.length > 30)
                        _topic.value.substring(0, 27) + "..."
                    else
                        _topic.value
                    
                    // Default parent subject ID if needed
                    val subjectId = 16L // General Studies topic
                    
                    // Create topic entity
                    val topicEntity = TopicEntity(
                        id = System.currentTimeMillis(), // Generate a unique ID
                        subjectId = subjectId,
                        name = topicName,
                        description = "AI-generated flashcards for $topicName",
                        importance = 2,
                        status = TopicStatus.NOT_STARTED,
                        lastStudied = System.currentTimeMillis(),
                        level = 1
                    )
                    
                    // First ensure that the subject exists
                    topicRepository.ensureSubjectsInMainTable()
                    
                    // Create the topic
                    val newTopicId = topicRepository.insertTopic(topicEntity)
                    Timber.d("Created new topic: $topicName with ID: $newTopicId")
                    
                    newTopicId
                }

                // Convert AIFlashcard to FlashCard - now using topic ID
                val convertedCards = flashcards.map { aiFlashcard ->
                    FlashCard(
                        id = 0, // The database will assign an ID
                        front = aiFlashcard.front,
                        back = aiFlashcard.back,
                        deckId = actualDeckId, // Now correctly using topic ID
                        difficulty = Difficulty.MEDIUM, // Default difficulty
                        lastReviewed = System.currentTimeMillis(),
                        hint = aiFlashcard.hint ?: "",
                        templateType = _templateType.value.name // Store the selected template
                    )
                }

                // Save the converted cards to the flashcard repository
                val savedIds = flashcardRepository.saveFlashcards(convertedCards)
                Timber.d("Successfully saved ${savedIds.size} flashcards to database")
                
                // Reset the state after saving
                _generationState.value = FlashcardGenerationState.Initial
            } catch (e: Exception) {
                _generationState.value = FlashcardGenerationState.Error(
                    e.message ?: "An unexpected error occurred"
                )
                Timber.e(e, "Unexpected error during saving flashcards")
            }
        }
    }
}