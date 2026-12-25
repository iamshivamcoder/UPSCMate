/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Domain model for flashcard data
 * 
 * Location Rule: This file must remain in domain/model/study/
 * Naming Rule: Must follow pattern {Feature}.kt
 */

package com.example.upscmate.domain.model.study

import com.example.upscmate.data.database.entity.study.FlashcardDifficulty

data class Flashcard(
    val id: Long = 0,
    val front: String,
    val back: String,
    val topicId: Long,
    val difficulty: FlashcardDifficulty,
    val nextReviewDate: Long,
    val reviewCount: Int = 0,
    val lastReviewed: Long? = null,
    val confidenceLevel: Int = 0,
    val hint: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)