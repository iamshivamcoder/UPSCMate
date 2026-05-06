package com.example.upscmate.util.core

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {

    @Test
    fun testFormatTimeSeconds() {
        assertEquals("01:05", TimeUtils.formatTime(65))
        assertEquals("10:00", TimeUtils.formatTime(600))
        assertEquals("00:45", TimeUtils.formatTime(45))
    }
}
