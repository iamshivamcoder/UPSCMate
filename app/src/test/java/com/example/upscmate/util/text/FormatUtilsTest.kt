package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormatUtilsTest {

    @Test
    fun testFormatPercentage() {
        assertEquals("50.0%", FormatUtils.formatPercentage(0.50f, 1))
        assertEquals("75.55%", FormatUtils.formatPercentage(0.7555f, 2))
    }

    @Test
    fun testFormatScore() {
        assertEquals("8/10", FormatUtils.formatScore(8, 10))
    }

    @Test
    fun testFormatDuration() {
        // 1 minute 30 seconds
        assertEquals("01:30", FormatUtils.formatDuration(90000L))
        // 1 hour 1 minute 30 seconds
        assertEquals("01:01:30", FormatUtils.formatDuration(3690000L))
    }
}
