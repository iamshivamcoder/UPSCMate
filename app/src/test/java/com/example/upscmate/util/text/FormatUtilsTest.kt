package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun testFormatPercentage() {
        assertEquals("50.0%", FormatUtils.formatPercentage(0.5f, 1))
        assertEquals("33.33%", FormatUtils.formatPercentage(0.3333f, 2))
    }

    @Test
    fun testFormatScore() {
        assertEquals("10/20", FormatUtils.formatScore(10, 20))
    }

    @Test
    fun testFormatDuration() {
        assertEquals("00:00", FormatUtils.formatDuration(0))
        assertEquals("00:05", FormatUtils.formatDuration(5000))
        assertEquals("01:00", FormatUtils.formatDuration(60000))
        assertEquals("01:05", FormatUtils.formatDuration(65000))
        assertEquals("15:30", FormatUtils.formatDuration((15 * 60 * 1000L) + (30 * 1000L)))
        assertEquals("01:00:00", FormatUtils.formatDuration(3600000))
        assertEquals("01:01:01", FormatUtils.formatDuration((60 * 60 * 1000L) + (60 * 1000L) + 1000L))
        assertEquals("01:01:05", FormatUtils.formatDuration(3665000))
    }
}
