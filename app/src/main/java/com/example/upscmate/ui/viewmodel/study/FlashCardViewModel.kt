package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.study.flashcard.DeckCreationState
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.data.model.study.flashcard.FlashCardDeck
import com.example.upscmate.data.model.study.flashcard.FlashCardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashCardViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(FlashCardState())
    val state: StateFlow<FlashCardState> = _state.asStateFlow()

    private val _decks = MutableStateFlow<List<FlashCardDeck>>(emptyList())
    val decks: StateFlow<List<FlashCardDeck>> = _decks.asStateFlow()

    private val _creationState = MutableStateFlow(DeckCreationState())
    val creationState: StateFlow<DeckCreationState> = _creationState.asStateFlow()

    fun selectDeck(deck: FlashCardDeck) {
        _state.value = _state.value.copy(
            currentDeck = deck,
            currentCard = deck.cards.firstOrNull(),
            isCardFlipped = false,
            reviewedCards = 0
        )
    }

    fun exitDeck() {
        _state.value = _state.value.copy(
            currentDeck = null,
            currentCard = null,
            isCardFlipped = false,
            reviewedCards = 0
        )
    }

    fun flipCard() {
        _state.value = _state.value.copy(isCardFlipped = !_state.value.isCardFlipped)
    }

    fun markCardDifficulty(difficulty: Difficulty) {
        val state = _state.value
        val currentCard = state.currentCard ?: return
        val deck = state.currentDeck ?: return
        
        viewModelScope.launch {
            // TODO: Update card difficulty in database
            val nextCard = getNextCard(deck, state.reviewedCards + 1)
            _state.value = state.copy(
                currentCard = nextCard,
                isCardFlipped = false,
                reviewedCards = state.reviewedCards + 1
            )
        }
    }

    fun resetDeck() {
        val deck = _state.value.currentDeck ?: return
        _state.value = _state.value.copy(
            currentCard = deck.cards.firstOrNull(),
            isCardFlipped = false,
            reviewedCards = 0
        )
    }

    fun showDeckCreationDialog() {
        _creationState.value = _creationState.value.copy(isCreatingDeck = true)
    }

    fun hideDeckCreationDialog() {
        _creationState.value = _creationState.value.copy(
            isCreatingDeck = false,
            tempDeckName = "",
            tempDeckSubject = "",
            tempDeckTopic = ""
        )
    }

    fun showCardCreationDialog(deck: FlashCardDeck) {
        _creationState.value = _creationState.value.copy(isAddingCard = true)
    }

    fun hideCardCreationDialog() {
        _creationState.value = _creationState.value.copy(
            isAddingCard = false,
            tempCardFront = "",
            tempCardBack = ""
        )
    }

    fun updateTempDeckName(name: String) {
        _creationState.value = _creationState.value.copy(tempDeckName = name)
    }

    fun updateTempDeckSubject(subject: String) {
        _creationState.value = _creationState.value.copy(tempDeckSubject = subject)
    }

    fun updateTempDeckTopic(topic: String) {
        _creationState.value = _creationState.value.copy(tempDeckTopic = topic)
    }

    fun updateTempCardFront(front: String) {
        _creationState.value = _creationState.value.copy(tempCardFront = front)
    }

    fun updateTempCardBack(back: String) {
        _creationState.value = _creationState.value.copy(tempCardBack = back)
    }

    fun createNewDeck() {
        val state = _creationState.value
        viewModelScope.launch {
            // TODO: Save deck to database
            val newDeck = FlashCardDeck(
                name = state.tempDeckName,
                subject = state.tempDeckSubject,
                topic = state.tempDeckTopic
            )
            _decks.value = _decks.value + newDeck
            hideDeckCreationDialog()
        }
    }

    fun addCardToDeck(deck: FlashCardDeck) {
        val state = _creationState.value
        viewModelScope.launch {
            // TODO: Save card to database
            val newCard = FlashCard(
                front = state.tempCardFront,
                back = state.tempCardBack,
                deckId = deck.id
            )
            val updatedDeck = deck.copy(cards = deck.cards + newCard)
            _decks.value = _decks.value.map { if (it.id == deck.id) updatedDeck else it }
            hideCardCreationDialog()
        }
    }

    private fun getNextCard(deck: FlashCardDeck, reviewedCount: Int): FlashCard? {
        return if (reviewedCount < deck.cards.size) {
            deck.cards[reviewedCount]
        } else {
            null
        }
    }
}