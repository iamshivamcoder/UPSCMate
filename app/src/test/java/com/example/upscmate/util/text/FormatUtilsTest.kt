package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun testFormatDuration() {
        assertEquals("00:00", FormatUtils.formatDuration(0))
        assertEquals("00:05", FormatUtils.formatDuration(5000))
        assertEquals("01:00", FormatUtils.formatDuration(60000))
        assertEquals("01:05", FormatUtils.formatDuration(65000))
        assertEquals("01:00:00", FormatUtils.formatDuration(3600000))
        assertEquals("01:01:05", FormatUtils.formatDuration(3665000))
    }
}
