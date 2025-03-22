package com.example.upscmate.data.model.study.flashcard

data class DeckCreationState(
    val isCreatingDeck: Boolean = false,
    val isAddingCard: Boolean = false,
    val tempDeckName: String = "",
    val tempDeckSubject: String = "",
    val tempDeckTopic: String = "",
    val tempCardFront: String = "",
    val tempCardBack: String = "",
    val tempCardHint: String = "",
    val enableHint: Boolean = false
)