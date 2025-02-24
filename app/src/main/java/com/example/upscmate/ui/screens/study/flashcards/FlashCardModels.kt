package com.example.upscmate.ui.screens.study.flashcards

import java.util.*

data class FlashCard(
    val id: String = UUID.randomUUID().toString(),
    val front: String,
    val back: String,
    val topic: String,
    val subject: String,
    var difficulty: Difficulty = Difficulty.MEDIUM,
    var lastReviewed: Date? = null,
    var nextReviewDate: Date? = null,
    var reviewCount: Int = 0
)

data class FlashCardDeck(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val subject: String,
    val topic: String,
    val cards: List<FlashCard> = emptyList()
)

enum class Difficulty {
    EASY, MEDIUM, HARD
}

data class ReviewStatus(
    val cardId: String,
    val reviewDate: Date = Date(),
    val difficulty: Difficulty,
    val timeSpent: Long // in milliseconds
)

data class FlashCardState(
    val currentDeck: FlashCardDeck? = null,
    val currentCard: FlashCard? = null,
    val isCardFlipped: Boolean = false,
    val remainingCards: Int = 0,
    val reviewedCards: Int = 0,
    val currentStreak: Int = 0
)