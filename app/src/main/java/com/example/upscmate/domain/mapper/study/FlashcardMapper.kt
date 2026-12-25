/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Mapper for converting between flashcard entity and domain models
 * 
 * Location Rule: This file must remain in domain/mapper/study/
 * Naming Rule: Must follow pattern {Feature}Mapper.kt
 */

package com.example.upscmate.domain.mapper.study

import com.example.upscmate.data.database.entity.study.FlashcardEntity
import com.example.upscmate.domain.model.study.Flashcard
import javax.inject.Inject

class FlashcardMapper @Inject constructor() {
    fun mapToDomain(entity: FlashcardEntity): Flashcard =
        Flashcard(
            id = entity.id,
            front = entity.front,
            back = entity.back,
            topicId = entity.topicId,
            difficulty = entity.difficulty,
            nextReviewDate = entity.nextReviewDate,
            reviewCount = entity.reviewCount,
            lastReviewed = entity.lastReviewed,
            confidenceLevel = entity.confidenceLevel,
            hint = entity.hint,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun mapToEntity(domain: Flashcard): FlashcardEntity =
        FlashcardEntity(
            id = domain.id,
            front = domain.front,
            back = domain.back,
            topicId = domain.topicId,
            difficulty = domain.difficulty,
            nextReviewDate = domain.nextReviewDate,
            reviewCount = domain.reviewCount,
            lastReviewed = domain.lastReviewed,
            confidenceLevel = domain.confidenceLevel,
            hint = domain.hint,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
}