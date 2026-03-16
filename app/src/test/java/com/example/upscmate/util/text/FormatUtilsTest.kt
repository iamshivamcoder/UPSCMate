package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormatUtilsTest {

    @Test
    fun testFormatPercentage() {
        Locale.setDefault(Locale.US)
        assertEquals("50.0%", FormatUtils.formatPercentage(0.5f))
        assertEquals("50.00%", FormatUtils.formatPercentage(0.5f, 2))
        assertEquals("100.0%", FormatUtils.formatPercentage(1.0f))
        assertEquals("33.3%", FormatUtils.formatPercentage(0.333f))
    }

    @Test
    fun testFormatNumber() {
        Locale.setDefault(Locale.US)
        assertEquals("1,000", FormatUtils.formatNumber(1000))
        assertEquals("1,000,000", FormatUtils.formatNumber(1000000L))
        assertEquals("500", FormatUtils.formatNumber(500))
    }

    @Test
    fun testFormatScore() {
        assertEquals("5/10", FormatUtils.formatScore(5, 10))
        assertEquals("0/100", FormatUtils.formatScore(0, 100))
    }

    @Test
    fun testFormatDuration() {
        Locale.setDefault(Locale.US)
        // 45 seconds
        assertEquals("00:45", FormatUtils.formatDuration(45000L))
        // 5 minutes, 30 seconds
        assertEquals("05:30", FormatUtils.formatDuration(330000L))
        // 1 hour, 15 minutes, 10 seconds
        assertEquals("01:15:10", FormatUtils.formatDuration(4510000L))
    }
}
