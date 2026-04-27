package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatPercentage_returnsCorrectFormat() {
        assertEquals("50.0%", FormatUtils.formatPercentage(0.5f))
        assertEquals("100.0%", FormatUtils.formatPercentage(1.0f))
        assertEquals("0.0%", FormatUtils.formatPercentage(0.0f))
        assertEquals("33.3%", FormatUtils.formatPercentage(0.333f))
        assertEquals("33.33%", FormatUtils.formatPercentage(0.3333f, 2))
    }

    @Test
    fun formatScore_returnsCorrectFormat() {
        assertEquals("5/10", FormatUtils.formatScore(5, 10))
        assertEquals("0/0", FormatUtils.formatScore(0, 0))
    }

    @Test
    fun formatDuration_returnsCorrectFormat() {
        // 1000 ms = 1 second
        assertEquals("00:01", FormatUtils.formatDuration(1000))
        assertEquals("01:00", FormatUtils.formatDuration(60000))
        assertEquals("01:00:00", FormatUtils.formatDuration(3600000))
        assertEquals("01:01:01", FormatUtils.formatDuration(3661000))
    }
}
