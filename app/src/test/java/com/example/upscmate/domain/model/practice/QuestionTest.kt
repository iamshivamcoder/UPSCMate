package com.example.upscmate.domain.model.practice

import org.junit.Assert.assertEquals
import org.junit.Test

class QuestionTest {

    @Test
    fun testQuestionCreation() {
        val question = Question(
            id = "1",
            index = 1,
            text = "What is the capital of India?",
            options = listOf("Mumbai", "New Delhi", "Chennai", "Kolkata"),
            correctOptionIndex = 1,
            topicId = 100L,
            difficulty = 2,
            explanation = "New Delhi is the capital."
        )

        assertEquals("1", question.id)
        assertEquals(1, question.index)
        assertEquals("What is the capital of India?", question.text)
        assertEquals(4, question.options.size)
        assertEquals(1, question.correctOptionIndex)
        assertEquals(100L, question.topicId)
        assertEquals(2, question.difficulty)
        assertEquals("New Delhi is the capital.", question.explanation)
    }
}
