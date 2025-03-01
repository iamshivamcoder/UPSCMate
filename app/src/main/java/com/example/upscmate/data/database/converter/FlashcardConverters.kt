/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Type converter for flashcard-related enums
 * 
 * Location Rule: This file must remain in data/database/converter/
 * Naming Rule: Must follow pattern {Feature}Converters.kt
 */

package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty

class FlashcardConverters {
    @TypeConverter
    fun fromFlashcardDifficulty(value: FlashcardDifficulty?): String? =
        value?.name

    @TypeConverter
    fun toFlashcardDifficulty(value: String?): FlashcardDifficulty? =
        value?.let { FlashcardDifficulty.valueOf(it) }
}