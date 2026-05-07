package com.example.upscmate.util.text

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatScore_formatsScoreCorrectly() {
        assertEquals("0/10", FormatUtils.formatScore(0, 10))
        assertEquals("5/10", FormatUtils.formatScore(5, 10))
        assertEquals("10/10", FormatUtils.formatScore(10, 10))
    }
}
