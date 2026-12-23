package com.example.upscmate.data.repository.practice

import com.example.upscmate.data.repository.MockTestRepositoryImpl
import com.example.upscmate.data.repository.MockTestRepositoryImpl.ScoreItem
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MockTestScoringTest {

    @Test
    fun `negative marking accumulates in double precision instead of truncating 0_66 to 0`() {
        val items = listOf(
            ScoreItem(isCorrect = true, marks = 2, negativeFraction = 0.33f),
            ScoreItem(isCorrect = false, marks = 2, negativeFraction = 0.33f),
            ScoreItem(isCorrect = false, marks = 2, negativeFraction = 0.33f),
            ScoreItem(isCorrect = false, marks = 2, negativeFraction = 0.33f),
            ScoreItem(isCorrect = null, marks = 2, negativeFraction = 0.33f)
        )

        // +2.0 - 3 * (0.33 * 2.0) = +2.0 - 1.98 = 0.02 (old code returned 2!)
        val score = MockTestRepositoryImpl.computeMockTestScore(items)
        assertThat(score).isWithin(0.01).of(0.02)
    }

    @Test
    fun `all wrong answers produce negative score`() {
        val items = List(10) {
            ScoreItem(isCorrect = false, marks = 2, negativeFraction = 0.33f)
        }

        val score = MockTestRepositoryImpl.computeMockTestScore(items)
        assertThat(score).isWithin(0.01).of(-6.6)
    }
}
