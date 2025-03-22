package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.study.flashcard.DeckCreationState
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.data.model.study.flashcard.FlashCardDeck
import com.example.upscmate.data.model.study.flashcard.FlashCardState
import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.repository.StudyStreakRepository
import com.example.upscmate.domain.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashCardViewModel @Inject constructor(
    private val streakRepository: StudyStreakRepository
) : ViewModel() {
    private val _state = MutableStateFlow(FlashCardState())
    val state: StateFlow<FlashCardState> = _state.asStateFlow()

    private val _decks = MutableStateFlow<List<FlashCardDeck>>(emptyList())
    val decks: StateFlow<List<FlashCardDeck>> = _decks.asStateFlow()

    private val _creationState = MutableStateFlow(DeckCreationState())
    val creationState: StateFlow<DeckCreationState> = _creationState.asStateFlow()

    private val _studyStreak = MutableStateFlow(StudyStreak(0, 0, 0))
    val studyStreak: StateFlow<StudyStreak> = _studyStreak.asStateFlow()

    private val _newBadges = MutableStateFlow<List<Badge>>(emptyList())
    val newBadges: StateFlow<List<Badge>> = _newBadges.asStateFlow()

    private var totalReviewedCardsSession = 0

    init {
        // Initialize with placeholder data until streakRepository is fully set up
        _studyStreak.value = StudyStreak(0, 0, 0)
        _newBadges.value = emptyList()
    }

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

            // Increment total reviewed cards
            totalReviewedCardsSession++
        }
    }

    fun resetDeck() {
        val deck = _state.value.currentDeck ?: return
        _state.value = _state.value.copy(
            currentCard = deck.cards.firstOrNull(),
            isCardFlipped = false,
            reviewedCards = 0
        )

        // Reset session counter
        totalReviewedCardsSession = 0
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

    /**
     * Mark a badge as viewed (no longer new)
     */
    fun markBadgeAsViewed(badgeId: String) {
        viewModelScope.launch {
            // Update the newBadges list
            _newBadges.value = _newBadges.value.filter { it.id != badgeId }
        }
    }

    /**
     * Mark all badges as viewed
     */
    fun markAllBadgesAsViewed() {
        viewModelScope.launch {
            _newBadges.value = emptyList()
        }
    }
}