package com.example.upscmate.util.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TimeUtilsTest {

    @Test
    fun testFormatTimeFromSeconds() {
        assertEquals("00:00", TimeUtils.formatTime(0))
        assertEquals("00:59", TimeUtils.formatTime(59))
        assertEquals("01:00", TimeUtils.formatTime(60))
        assertEquals("01:05", TimeUtils.formatTime(65))
        assertEquals("60:00", TimeUtils.formatTime(3600))
        assertEquals("61:01", TimeUtils.formatTime(3661))
    }

    @Test
    fun testFormatDateFallback() {
        // Mock Android DateUtils behavior by letting it throw Exception as DateUtils isn't mocked here
        // The fallback uses SimpleDateFormat
        val calendar = Calendar.getInstance()
        calendar.set(2023, Calendar.JANUARY, 15)
        val timestamp = calendar.timeInMillis

        // Since we are running in a normal JVM, DateUtils.formatDateTime will throw RuntimeException ("Method not mocked")
        // It should fallback to SimpleDateFormat("MMM dd, yyyy")
        // Note: Locale might change the output slightly, so we expect "Jan 15, 2023" for English locale
        val formattedDate = TimeUtils.formatDate(timestamp)
        // Check if it matches Jan 15, 2023
        assertEquals("Jan 15, 2023", formattedDate)
    }

    @Test
    fun testFormatTimeFallback() {
        val calendar = Calendar.getInstance()
        calendar.set(2023, Calendar.JANUARY, 15, 14, 30) // 2:30 PM
        val timestamp = calendar.timeInMillis

        val formattedTime = TimeUtils.formatTime(timestamp)
        assertEquals("2:30 PM", formattedTime)
    }
}
