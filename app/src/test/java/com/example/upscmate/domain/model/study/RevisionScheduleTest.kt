package com.example.upscmate.domain.model.study

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Date

class RevisionScheduleTest {

    private fun daysBetween(start: Date, end: Date): Int {
        val diffMs = end.time - start.time
        return Math.round(diffMs.toDouble() / (24L * 60 * 60 * 1000)).toInt()
    }

    @Test
    fun `low confidence on first review enforces at least 1 day`() {
        val base = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1, 10, 0, 0) }.time
        val next = calculateNextRevision(repetitionCount = 0, confidenceLevel = 0.1f, lastRevisionDate = base)
        assertEquals(1, daysBetween(base, next))
    }

    @Test
    fun `respects initial interval and multiplier settings`() {
        val base = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1, 10, 0, 0) }.time
        val next = calculateNextRevision(
            repetitionCount = 0,
            confidenceLevel = 0.7f,
            lastRevisionDate = base,
            initialIntervalDays = 3,
            intervalMultiplier = 2.0f,
            useSpacedRepetition = true,
            adaptToPerformance = true
        )
        assertEquals(6, daysBetween(base, next))
    }

    @Test
    fun `fixed interval when spaced repetition and performance adaptation disabled`() {
        val base = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1, 10, 0, 0) }.time
        val next = calculateNextRevision(
            repetitionCount = 5,
            confidenceLevel = 0.95f,
            lastRevisionDate = base,
            initialIntervalDays = 4,
            intervalMultiplier = 1.0f,
            useSpacedRepetition = false,
            adaptToPerformance = false
        )
        assertEquals(4, daysBetween(base, next))
    }
}
