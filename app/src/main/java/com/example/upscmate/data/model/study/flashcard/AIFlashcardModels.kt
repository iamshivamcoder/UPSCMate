package com.example.upscmate.data.model.study.flashcard

import kotlinx.serialization.Serializable

/**
 * Represents an AI-generated flashcard with front and back content
 */
@Serializable
data class AIFlashcard(
    val front: String,
    val back: String,
    val hint: String? = null,
    val selected: Boolean = true
)

/**
 * Represents a set of AI-generated flashcards on a specific topic
 */
@Serializable
data class AIFlashcardSet(
    val topic: String,
    val count: Int,
    val flashcards: List<AIFlashcard>
)