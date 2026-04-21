package com.example.upscmate.domain.model.practice

import org.junit.Assert.assertEquals
import org.junit.Test

class PracticeModelsTest {

    @Test
    fun testQuestionDifficultyFromString() {
        assertEquals(QuestionDifficulty.EASY, QuestionDifficulty.fromString("EASY"))
        assertEquals(QuestionDifficulty.MEDIUM, QuestionDifficulty.fromString("MEDIUM"))
        assertEquals(QuestionDifficulty.HARD, QuestionDifficulty.fromString("HARD"))
        // Fallback
        assertEquals(QuestionDifficulty.MEDIUM, QuestionDifficulty.fromString("UNKNOWN"))
    }
}
