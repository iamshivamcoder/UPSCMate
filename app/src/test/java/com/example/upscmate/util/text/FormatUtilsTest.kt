package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormatUtilsTest {

    @Test
    fun testFormatPercentage() {
        assertEquals("50.0%", FormatUtils.formatPercentage(0.5f))
        assertEquals("50.00%", FormatUtils.formatPercentage(0.5f, 2))
        assertEquals("33.3%", FormatUtils.formatPercentage(0.333f))
    }

    @Test
    fun testFormatScore() {
        assertEquals("5/10", FormatUtils.formatScore(5, 10))
    }

    @Test
    fun testFormatDuration() {
        // 1 hour, 1 min, 1 sec = 3600000 + 60000 + 1000 = 3661000
        assertEquals("01:01:01", FormatUtils.formatDuration(3661000))
        // 5 min, 10 sec = 300000 + 10000 = 310000
        assertEquals("05:10", FormatUtils.formatDuration(310000))
    }
}
