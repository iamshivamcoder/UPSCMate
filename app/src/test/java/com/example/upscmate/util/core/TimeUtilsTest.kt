package com.example.upscmate.util.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TimeUtilsTest {

    @Test
    fun formatTime_seconds_returnsCorrectFormat() {
        assertEquals("00:00", TimeUtils.formatTime(0))
        assertEquals("00:05", TimeUtils.formatTime(5))
        assertEquals("01:00", TimeUtils.formatTime(60))
        assertEquals("01:05", TimeUtils.formatTime(65))
        assertEquals("10:00", TimeUtils.formatTime(600))
        assertEquals("60:00", TimeUtils.formatTime(3600))
    }
}
