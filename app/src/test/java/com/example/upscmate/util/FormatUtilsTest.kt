package com.example.upscmate.util

import com.example.upscmate.util.text.FormatUtils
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
        // 1 hour, 1 minute, 1 second
        val millis: Long = (1 * 60 * 60 * 1000) + (1 * 60 * 1000) + 1000
        assertEquals("01:01:01", FormatUtils.formatDuration(millis))

        // 15 minutes, 30 seconds
        val millisMin: Long = (15 * 60 * 1000) + (30 * 1000)
        assertEquals("15:30", FormatUtils.formatDuration(millisMin))
    }
}
