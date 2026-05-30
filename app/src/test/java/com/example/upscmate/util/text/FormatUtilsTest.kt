package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun testFormatPercentage() {
        assertEquals("50.0%", FormatUtils.formatPercentage(0.5f))
        assertEquals("100.0%", FormatUtils.formatPercentage(1.0f))
        assertEquals("33.3%", FormatUtils.formatPercentage(0.33333f))
        assertEquals("66.67%", FormatUtils.formatPercentage(0.66666f, 2))
    }

    @Test
    fun testFormatNumber() {
        assertEquals("1,000", FormatUtils.formatNumber(1000))
        assertEquals("10,000", FormatUtils.formatNumber(10000))
        assertEquals("1,000,000", FormatUtils.formatNumber(1000000))
        assertEquals("100", FormatUtils.formatNumber(100))
    }

    @Test
    fun testFormatDuration() {
        assertEquals("00:01", FormatUtils.formatDuration(1000))
        assertEquals("01:00", FormatUtils.formatDuration(60000))
        assertEquals("01:00:00", FormatUtils.formatDuration(3600000))
        assertEquals("01:30:05", FormatUtils.formatDuration(5405000))
    fun testFormatDuration() {
        assertEquals("00:00", FormatUtils.formatDuration(0))
        assertEquals("00:05", FormatUtils.formatDuration(5000))
        assertEquals("01:00", FormatUtils.formatDuration(60000))
        assertEquals("01:05", FormatUtils.formatDuration(65000))
        assertEquals("01:00:00", FormatUtils.formatDuration(3600000))
        assertEquals("01:01:05", FormatUtils.formatDuration(3665000))
    }
}
