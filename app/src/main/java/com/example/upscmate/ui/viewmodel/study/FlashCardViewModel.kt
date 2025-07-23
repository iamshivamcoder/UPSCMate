package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.study.flashcard.DeckCreationState
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.DifficultyFilter
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.data.model.study.flashcard.FlashCardDeck
import com.example.upscmate.data.model.study.flashcard.FlashCardState
import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.repository.StudyStreakRepository
import com.example.upscmate.domain.util.Result
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FlashCardViewModel @Inject constructor(
    private val streakRepository: StudyStreakRepository,
    private val flashcardRepository: FlashcardRepository,
    private val topicRepository: TopicRepository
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
    
    // Flag to track if user wants to navigate to leaderboard
    private val _navigateToLeaderboard = MutableStateFlow(false)
    val navigateToLeaderboard: StateFlow<Boolean> = _navigateToLeaderboard.asStateFlow()
    
    // Function to set navigation flag
    fun setNavigateToLeaderboard(value: Boolean) {
        _navigateToLeaderboard.value = value
    }

    init {
        // Initialize with placeholder data until streakRepository is fully set up
        _studyStreak.value = StudyStreak(0, 0, 0)
        _newBadges.value = emptyList()

        // Load decks from database
        loadDecks()
    }

    private fun loadDecks() {
        viewModelScope.launch {
            try {
                val flashcards = flashcardRepository.getAll().first()
                val groupedByTopic = flashcards.groupBy { it.topicId }

                val loadedDecks = groupedByTopic.map { (topicId, cards) ->
                    val topicName = cards.firstOrNull()?.front?.take(20) ?: "Deck $topicId"
                    FlashCardDeck(
                        id = topicId,
                        name = topicName,
                        subject = "UPSC",
                        topic = "Study",
                        cards = cards.map { flashcard ->
                            FlashCard(
                                id = flashcard.id,
                                front = flashcard.front,
                                back = flashcard.back,
                                deckId = topicId,
                                difficulty = when (flashcard.difficulty) {
                                    com.example.upscmate.data.database.entity.study.FlashcardDifficulty.EASY -> Difficulty.EASY
                                    com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM -> Difficulty.MEDIUM
                                    com.example.upscmate.data.database.entity.study.FlashcardDifficulty.HARD -> Difficulty.HARD
                                },
                                lastReviewed = flashcard.lastReviewed ?: System.currentTimeMillis()
                            )
                        }
                    )
                }

                _decks.value = loadedDecks
            } catch (e: Exception) {
                // Handle error
            }
        }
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
            // Update card difficulty in database
            val domainFlashcard = Flashcard(
                id = currentCard.id,
                front = currentCard.front,
                back = currentCard.back,
                topicId = deck.id,
                difficulty = when (difficulty) {
                    Difficulty.EASY -> com.example.upscmate.data.database.entity.study.FlashcardDifficulty.EASY
                    Difficulty.MEDIUM -> com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM
                    Difficulty.HARD -> com.example.upscmate.data.database.entity.study.FlashcardDifficulty.HARD
                },
                nextReviewDate = System.currentTimeMillis() + (24 * 60 * 60 * 1000), // Review in 1 day
                confidenceLevel = 0
            )
            flashcardRepository.update(domainFlashcard)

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
            tempCardBack = "",
            tempCardHint = "",
            enableHint = false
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

    fun updateTempCardHint(hint: String) {
        _creationState.value = _creationState.value.copy(tempCardHint = hint)
    }

    fun toggleHintEnabled(enabled: Boolean) {
        _creationState.value = _creationState.value.copy(enableHint = enabled)
    }

    fun setFilterMode(filter: DifficultyFilter) {
        _state.value = _state.value.copy(filterMode = filter)
    }

    fun createNewDeck() {
        val state = _creationState.value
        viewModelScope.launch {
            // Create a new topic entry in the database
            val topicEntity = com.example.upscmate.data.database.entity.syllabus.TopicEntity(
                id = 0, // Auto-generated
                subjectId = 1, // Default subject ID
                name = state.tempDeckName,
                description = "Flashcard deck for ${state.tempDeckSubject}",
                importance = 2,
                status = com.example.upscmate.data.database.entity.syllabus.TopicStatus.NOT_STARTED,
                lastStudied = System.currentTimeMillis()
            )

            try {
                val topicId = topicRepository.insertTopic(topicEntity)

                val newDeck = FlashCardDeck(
                    id = topicId,
                    name = state.tempDeckName,
                    subject = state.tempDeckSubject,
                    topic = state.tempDeckTopic
                )
                _decks.value = _decks.value + newDeck
                hideDeckCreationDialog()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun addCardToDeck(deck: FlashCardDeck) {
        val state = _creationState.value
        viewModelScope.launch {
            try {
                // Create a domain model flashcard
                val domainFlashcard = Flashcard(
                    id = 0,
                    front = state.tempCardFront,
                    back = state.tempCardBack,
                    topicId = deck.id,
                    difficulty = com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM,
                    nextReviewDate = System.currentTimeMillis() + (24 * 60 * 60 * 1000), // Review in 1 day
                    confidenceLevel = 0
                )

                // Save to database
                val newId = flashcardRepository.create(domainFlashcard)

                // Update in-memory state
                val newCard = FlashCard(
                    id = newId,
                    front = state.tempCardFront,
                    back = state.tempCardBack,
                    hint = if (state.enableHint) state.tempCardHint else "",
                    deckId = deck.id
                )
                val updatedDeck = deck.copy(cards = deck.cards + newCard)
                _decks.value = _decks.value.map { if (it.id == deck.id) updatedDeck else it }

                // If this deck is currently selected, update the current deck too
                if (_state.value.currentDeck?.id == deck.id) {
                    _state.value = _state.value.copy(
                        currentDeck = updatedDeck
                    )
                }

                hideCardCreationDialog()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    private fun getNextCard(deck: FlashCardDeck, reviewedCount: Int): FlashCard? {
        val filteredCards = getFilteredCards(deck)
        return if (reviewedCount < filteredCards.size) {
            filteredCards[reviewedCount]
        } else {
            null
        }
    }

    private fun getFilteredCards(deck: FlashCardDeck): List<FlashCard> {
        return when (_state.value.filterMode) {
            DifficultyFilter.ALL -> deck.cards
            DifficultyFilter.EASY -> deck.cards.filter { it.difficulty == Difficulty.EASY }
            DifficultyFilter.MEDIUM -> deck.cards.filter { it.difficulty == Difficulty.MEDIUM }
            DifficultyFilter.HARD -> deck.cards.filter { it.difficulty == Difficulty.HARD }
            DifficultyFilter.UNREVIEWED -> deck.cards.filter { it.lastReviewed == 0L }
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