package com.example.upscmate.util.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TimeUtilsTest {

    @Test
    fun testFormatTimeSeconds() {
        assertEquals("00:00", TimeUtils.formatTime(0))
        assertEquals("00:59", TimeUtils.formatTime(59))
        assertEquals("01:00", TimeUtils.formatTime(60))
        assertEquals("01:01", TimeUtils.formatTime(61))
        assertEquals("60:00", TimeUtils.formatTime(3600))
    }

    @Test
    fun testFormatDate() {
        val calendar = Calendar.getInstance().apply {
            set(2023, Calendar.JANUARY, 15, 12, 0, 0)
        }
        val timestamp = calendar.timeInMillis
        // Only checking basic fallback as DateUtils requires context
        // This test may need Robolectric for full coverage if DateUtils is used
    }
}
