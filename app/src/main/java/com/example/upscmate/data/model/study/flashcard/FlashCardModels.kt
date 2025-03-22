package com.example.upscmate.data.model.study.flashcard

import java.util.*

data class FlashCard(
    val id: Long = 0,
    val front: String,
    val back: String,
    val hint: String = "",
    val deckId: Long,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val lastReviewed: Long = System.currentTimeMillis()
)

data class FlashCardDeck(
    val id: Long = 0,
    val name: String,
    val subject: String,
    val topic: String,
    val cards: List<FlashCard> = emptyList()
)

enum class Difficulty {
    EASY, MEDIUM, HARD
}

data class FlashCardState(
    val currentDeck: FlashCardDeck? = null,
    val currentCard: FlashCard? = null,
    val isCardFlipped: Boolean = false,
    val reviewedCards: Int = 0,
    val filterMode: DifficultyFilter = DifficultyFilter.ALL
)

enum class DifficultyFilter {
    ALL, EASY, MEDIUM, HARD, UNREVIEWED
}