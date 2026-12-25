package com.example.upscmate.ui.viewmodel.study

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
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.ui.viewmodel.common.BaseViewModel
import com.example.upscmate.ui.viewmodel.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for Flashcard screen
 */
data class FlashCardUiState(
    val state: FlashCardState = FlashCardState(),
    val decks: List<FlashCardDeck> = emptyList(),
    val creationState: DeckCreationState = DeckCreationState(),
    val studyStreak: StudyStreak = StudyStreak(0, 0, 0),
    val newBadges: List<Badge> = emptyList(),
    val navigateToLeaderboard: Boolean = false,
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val message: String? = null
) : UiState {
    override fun copyCommon(
        isLoading: Boolean,
        error: String?,
        message: String?
    ): UiState = copy(
        isLoading = isLoading,
        error = error,
        message = message
    )
}

/**
 * ViewModel for Flashcard functionality
 * MIGRATED TO BaseViewModel
 */
@HiltViewModel
class FlashCardViewModel @Inject constructor(
    private val streakRepository: StudyStreakRepository,
    private val flashcardRepository: FlashcardRepository,
    private val topicRepository: TopicRepository
) : BaseViewModel<FlashCardUiState>(FlashCardUiState()) {

    private var totalReviewedCardsSession = 0

    init {
        loadDecks()
    }

    // Function to set navigation flag
    fun setNavigateToLeaderboard(value: Boolean) {
        updateState { it.copy(navigateToLeaderboard = value) }
    }

    private fun loadDecks() = launch {
        try {
            val flashcards = flashcardRepository.getAll().first()
            val groupedByTopic = flashcards.groupBy { it.topicId }

            val loadedDecks = groupedByTopic.map { (topicId, cards) ->
                val topicName = topicRepository.getTopicById(topicId)?.name
                    ?: cards.firstOrNull()?.front?.take(20)
                    ?: "Deck $topicId"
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
                            hint = flashcard.hint.orEmpty(),
                            deckId = topicId,
                            difficulty = when (flashcard.difficulty) {
                                com.example.upscmate.data.database.entity.study.FlashcardDifficulty.EASY -> Difficulty.EASY
                                com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM -> Difficulty.MEDIUM
                                com.example.upscmate.data.database.entity.study.FlashcardDifficulty.HARD -> Difficulty.HARD
                            },
                            lastReviewed = flashcard.lastReviewed ?: 0L
                        )
                    }
                )
            }

            updateState { it.copy(decks = loadedDecks) }
        } catch (e: Exception) {
            Timber.e(e, "Error loading decks")
        }
    }

    fun selectDeck(deck: FlashCardDeck) {
        updateState { state ->
            state.copy(
                state = state.state.copy(
                    currentDeck = deck,
                    currentCard = deck.cards.firstOrNull(),
                    isCardFlipped = false,
                    reviewedCards = 0
                )
            )
        }
    }

    fun exitDeck() {
        updateState { state ->
            state.copy(
                state = state.state.copy(
                    currentDeck = null,
                    currentCard = null,
                    isCardFlipped = false,
                    reviewedCards = 0
                )
            )
        }
    }

    fun flipCard() {
        updateState { state ->
            state.copy(
                state = state.state.copy(isCardFlipped = !state.state.isCardFlipped)
            )
        }
    }

    fun markCardDifficulty(difficulty: Difficulty) {
        val currentState = uiState.value.state
        val currentCard = currentState.currentCard ?: return
        val deck = currentState.currentDeck ?: return
        
        launch {
            val existing = flashcardRepository.getByTopic(deck.id).first()
                .firstOrNull { it.id == currentCard.id }
            val mappedDifficulty = when (difficulty) {
                Difficulty.EASY -> com.example.upscmate.data.database.entity.study.FlashcardDifficulty.EASY
                Difficulty.MEDIUM -> com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM
                Difficulty.HARD -> com.example.upscmate.data.database.entity.study.FlashcardDifficulty.HARD
            }
            val nextIntervalDays = when (difficulty) {
                Difficulty.EASY -> 7L
                Difficulty.MEDIUM -> 3L
                Difficulty.HARD -> 1L
            }
            val nextReviewDate = System.currentTimeMillis() + (nextIntervalDays * 24 * 60 * 60 * 1000L)
            val domainFlashcard = (existing ?: Flashcard(
                id = currentCard.id,
                front = currentCard.front,
                back = currentCard.back,
                topicId = deck.id,
                difficulty = mappedDifficulty,
                nextReviewDate = nextReviewDate
            )).copy(
                difficulty = mappedDifficulty,
                lastReviewed = System.currentTimeMillis(),
                nextReviewDate = nextReviewDate,
                confidenceLevel = when (difficulty) {
                    Difficulty.EASY -> ((existing?.confidenceLevel ?: 0) + 1).coerceAtMost(5)
                    Difficulty.MEDIUM -> existing?.confidenceLevel ?: 0
                    Difficulty.HARD -> ((existing?.confidenceLevel ?: 0) - 1).coerceAtLeast(0)
                },
                reviewCount = (existing?.reviewCount ?: 0) + 1
            )
            flashcardRepository.update(domainFlashcard)

            val nextCard = getNextCard(deck, currentState.reviewedCards + 1)
            updateState { state ->
                state.copy(
                    state = state.state.copy(
                        currentCard = nextCard,
                        isCardFlipped = false,
                        reviewedCards = state.state.reviewedCards + 1
                    )
                )
            }

            totalReviewedCardsSession++
        }
    }

    fun resetDeck() {
        val deck = uiState.value.state.currentDeck ?: return
        updateState { state ->
            state.copy(
                state = state.state.copy(
                    currentCard = deck.cards.firstOrNull(),
                    isCardFlipped = false,
                    reviewedCards = 0
                )
            )
        }
        totalReviewedCardsSession = 0
    }

    fun showDeckCreationDialog() {
        updateState { it.copy(creationState = it.creationState.copy(isCreatingDeck = true)) }
    }

    fun hideDeckCreationDialog() {
        updateState { it.copy(
            creationState = it.creationState.copy(
                isCreatingDeck = false,
                tempDeckName = "",
                tempDeckSubject = "",
                tempDeckTopic = ""
            )
        )}
    }

    fun showCardCreationDialog() {
        updateState { it.copy(creationState = it.creationState.copy(isAddingCard = true)) }
    }

    fun hideCardCreationDialog() {
        updateState { it.copy(
            creationState = it.creationState.copy(
                isAddingCard = false,
                tempCardFront = "",
                tempCardBack = "",
                tempCardHint = "",
                enableHint = false
            )
        )}
    }

    fun updateTempDeckName(name: String) {
        updateState { it.copy(creationState = it.creationState.copy(tempDeckName = name)) }
    }

    fun updateTempDeckSubject(subject: String) {
        updateState { it.copy(creationState = it.creationState.copy(tempDeckSubject = subject)) }
    }

    fun updateTempDeckTopic(topic: String) {
        updateState { it.copy(creationState = it.creationState.copy(tempDeckTopic = topic)) }
    }

    fun updateTempCardFront(front: String) {
        updateState { it.copy(creationState = it.creationState.copy(tempCardFront = front)) }
    }

    fun updateTempCardBack(back: String) {
        updateState { it.copy(creationState = it.creationState.copy(tempCardBack = back)) }
    }

    fun updateTempCardHint(hint: String) {
        updateState { it.copy(creationState = it.creationState.copy(tempCardHint = hint)) }
    }

    fun toggleHintEnabled(enabled: Boolean) {
        updateState { it.copy(creationState = it.creationState.copy(enableHint = enabled)) }
    }

    fun setFilterMode(filter: DifficultyFilter) {
        updateState { it.copy(state = it.state.copy(filterMode = filter)) }
    }

    fun createNewDeck() {
        val creationState = uiState.value.creationState
        launch {
            val generatedId = System.currentTimeMillis()
            val topicEntity = com.example.upscmate.data.database.entity.syllabus.TopicEntity(
                id = generatedId,
                subjectId = 1,
                name = creationState.tempDeckName,
                description = "Flashcard deck for ${creationState.tempDeckSubject}",
                importance = 2,
                status = com.example.upscmate.data.database.entity.syllabus.TopicStatus.NOT_STARTED,
                lastStudied = generatedId
            )

            try {
                val insertedId = topicRepository.insertTopic(topicEntity)
                val topicId = if (insertedId > 0L) {
                    insertedId
                } else {
                    topicRepository.getTopicByName(creationState.tempDeckName)?.id ?: return@launch
                }

                val newDeck = FlashCardDeck(
                    id = topicId,
                    name = creationState.tempDeckName,
                    subject = creationState.tempDeckSubject,
                    topic = creationState.tempDeckTopic
                )
                updateState { it.copy(decks = it.decks + newDeck) }
                hideDeckCreationDialog()
            } catch (e: Exception) {
                Timber.e(e, "Error creating deck")
            }
        }
    }

    fun addCardToDeck(deck: FlashCardDeck) {
        val creationState = uiState.value.creationState
        launch {
            try {
                val hintText = if (creationState.enableHint) creationState.tempCardHint.takeIf { it.isNotBlank() } else null
                val domainFlashcard = Flashcard(
                    id = 0,
                    front = creationState.tempCardFront,
                    back = creationState.tempCardBack,
                    topicId = deck.id,
                    difficulty = com.example.upscmate.data.database.entity.study.FlashcardDifficulty.MEDIUM,
                    nextReviewDate = System.currentTimeMillis() + (24 * 60 * 60 * 1000),
                    confidenceLevel = 0,
                    hint = hintText
                )

                val newId = flashcardRepository.create(domainFlashcard)

                val newCard = FlashCard(
                    id = newId,
                    front = creationState.tempCardFront,
                    back = creationState.tempCardBack,
                    hint = hintText.orEmpty(),
                    deckId = deck.id,
                    lastReviewed = 0L
                )
                val updatedDeck = deck.copy(cards = deck.cards + newCard)
                updateState { state ->
                    val updatedDecks = state.decks.map { if (it.id == deck.id) updatedDeck else it }
                    val updatedState = if (state.state.currentDeck?.id == deck.id) {
                        state.state.copy(currentDeck = updatedDeck)
                    } else {
                        state.state
                    }
                    state.copy(decks = updatedDecks, state = updatedState)
                }

                hideCardCreationDialog()
            } catch (e: Exception) {
                Timber.e(e, "Error adding card")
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
        return when (uiState.value.state.filterMode) {
            DifficultyFilter.ALL -> deck.cards
            DifficultyFilter.EASY -> deck.cards.filter { it.difficulty == Difficulty.EASY }
            DifficultyFilter.MEDIUM -> deck.cards.filter { it.difficulty == Difficulty.MEDIUM }
            DifficultyFilter.HARD -> deck.cards.filter { it.difficulty == Difficulty.HARD }
            DifficultyFilter.UNREVIEWED -> deck.cards.filter { it.lastReviewed == 0L }
        }
    }

    /**
     * Mark all badges as viewed
     */
    fun markAllBadgesAsViewed() {
        updateState { it.copy(newBadges = emptyList()) }
    }
}