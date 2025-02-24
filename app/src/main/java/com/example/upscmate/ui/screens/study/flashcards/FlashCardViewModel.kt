package com.example.upscmate.ui.screens.study.flashcards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.max

data class DeckCreationState(
    val isCreatingDeck: Boolean = false,
    val isAddingCard: Boolean = false,
    val selectedDeck: FlashCardDeck? = null,
    val tempDeckName: String = "",
    val tempDeckSubject: String = "",
    val tempDeckTopic: String = "",
    val tempCardFront: String = "",
    val tempCardBack: String = ""
)

class FlashCardViewModel : ViewModel() {
    private val _state = MutableStateFlow(FlashCardState())
    val state: StateFlow<FlashCardState> = _state.asStateFlow()

    private val _decks = MutableStateFlow<List<FlashCardDeck>>(emptyList())
    val decks: StateFlow<List<FlashCardDeck>> = _decks.asStateFlow()

    private val _creationState = MutableStateFlow(DeckCreationState())
    val creationState: StateFlow<DeckCreationState> = _creationState.asStateFlow()

    // Sample decks for testing - replace with actual data source later
    init {
        createSampleDecks()
    }

    private fun createSampleDecks() {
        val sampleDecks = listOf(
            FlashCardDeck(
                name = "Indian History Basics",
                subject = "History",
                topic = "Ancient India",
                cards = listOf(
                    FlashCard(
                        front = "What was the first major urban civilization in India?",
                        back = "The Indus Valley Civilization (Harappan Civilization)",
                        topic = "Ancient India",
                        subject = "History"
                    ),
                    FlashCard(
                        front = "Who was the founder of the Mauryan Empire?",
                        back = "Chandragupta Maurya",
                        topic = "Ancient India",
                        subject = "History"
                    )
                )
            ),
            FlashCardDeck(
                name = "Indian Geography",
                subject = "Geography",
                topic = "Physical Geography",
                cards = listOf(
                    FlashCard(
                        front = "What is the southernmost point of mainland India?",
                        back = "Kanyakumari",
                        topic = "Physical Geography",
                        subject = "Geography"
                    )
                )
            )
        )
        _decks.value = sampleDecks
    }

    // Deck Creation Functions
    fun showDeckCreationDialog() {
        _creationState.value = DeckCreationState(isCreatingDeck = true)
    }

    fun hideDeckCreationDialog() {
        _creationState.value = DeckCreationState()
    }

    fun updateTempDeckName(name: String) {
        _creationState.update { it.copy(tempDeckName = name) }
    }

    fun updateTempDeckSubject(subject: String) {
        _creationState.update { it.copy(tempDeckSubject = subject) }
    }

    fun updateTempDeckTopic(topic: String) {
        _creationState.update { it.copy(tempDeckTopic = topic) }
    }

    fun createNewDeck() {
        val currentState = _creationState.value
        if (currentState.tempDeckName.isBlank() || 
            currentState.tempDeckSubject.isBlank() || 
            currentState.tempDeckTopic.isBlank()) {
            return
        }

        val newDeck = FlashCardDeck(
            name = currentState.tempDeckName,
            subject = currentState.tempDeckSubject,
            topic = currentState.tempDeckTopic,
            cards = emptyList()
        )

        _decks.update { currentDecks -> currentDecks + newDeck }
        _creationState.value = DeckCreationState()
    }

    // Card Creation Functions
    fun showCardCreationDialog(deck: FlashCardDeck) {
        _creationState.value = DeckCreationState(
            isAddingCard = true,
            selectedDeck = deck
        )
    }

    fun hideCardCreationDialog() {
        _creationState.value = DeckCreationState()
    }

    fun updateTempCardFront(front: String) {
        _creationState.update { it.copy(tempCardFront = front) }
    }

    fun updateTempCardBack(back: String) {
        _creationState.update { it.copy(tempCardBack = back) }
    }

    fun addCardToDeck() {
        val currentState = _creationState.value
        val selectedDeck = currentState.selectedDeck ?: return
        
        if (currentState.tempCardFront.isBlank() || currentState.tempCardBack.isBlank()) {
            return
        }

        val newCard = FlashCard(
            front = currentState.tempCardFront,
            back = currentState.tempCardBack,
            topic = selectedDeck.topic,
            subject = selectedDeck.subject
        )

        val updatedDeck = selectedDeck.copy(
            cards = selectedDeck.cards + newCard
        )

        _decks.update { currentDecks ->
            currentDecks.map { deck ->
                if (deck.id == selectedDeck.id) updatedDeck else deck
            }
        }

        // Reset creation state
        _creationState.value = DeckCreationState()
    }

    fun selectDeck(deck: FlashCardDeck) {
        val shuffledCards = deck.cards.shuffled()
        _state.value = FlashCardState(
            currentDeck = deck,
            currentCard = shuffledCards.firstOrNull(),
            remainingCards = shuffledCards.size - 1,
            reviewedCards = 0,
            currentStreak = 0
        )
    }

    fun flipCard() {
        _state.value = _state.value.copy(
            isCardFlipped = !_state.value.isCardFlipped
        )
    }

    fun markCardDifficulty(difficulty: Difficulty) {
        val currentState = _state.value
        val currentCard = currentState.currentCard ?: return
        
        // Update card review status
        currentCard.apply {
            this.difficulty = difficulty
            lastReviewed = Date()
            reviewCount++
            // Simple spaced repetition: easy = 3 days, medium = 2 days, hard = 1 day
            nextReviewDate = Date(System.currentTimeMillis() + when(difficulty) {
                Difficulty.EASY -> 3
                Difficulty.MEDIUM -> 2
                Difficulty.HARD -> 1
            } * 24 * 60 * 60 * 1000L)
        }

        // Move to next card
        val currentDeck = currentState.currentDeck ?: return
        val remainingCards = currentDeck.cards.filter { it != currentCard }
        
        if (remainingCards.isEmpty()) {
            // Deck completed
            _state.value = currentState.copy(
                currentCard = null,
                isCardFlipped = false,
                remainingCards = 0,
                reviewedCards = currentState.reviewedCards + 1,
                currentStreak = currentState.currentStreak + 1
            )
        } else {
            // Next card
            _state.value = currentState.copy(
                currentCard = remainingCards.random(),
                isCardFlipped = false,
                remainingCards = remainingCards.size - 1,
                reviewedCards = currentState.reviewedCards + 1,
                currentStreak = currentState.currentStreak + 1
            )
        }
    }

    fun resetDeck() {
        val currentDeck = _state.value.currentDeck ?: return
        selectDeck(currentDeck)
    }

    fun exitDeck() {
        _state.value = FlashCardState()
    }
}