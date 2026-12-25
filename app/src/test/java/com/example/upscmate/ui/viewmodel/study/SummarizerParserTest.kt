package com.example.upscmate.ui.viewmodel.study

import org.junit.Assert.assertEquals
import org.junit.Test

class SummarizerParserTest {

    @Test
    fun `extracts summary, exam insights, and related topics`() {
        val response = """
            SUMMARY:
            Fundamental Rights guarantee civil liberties in India.

            EXAM INSIGHTS:
            High-yield for Prelims Articles 12-35 and GS Paper II Mains.

            RELATED TOPICS:
            - Directive Principles of State Policy
            - Basic Structure Doctrine
            * Constitutional Remedies
        """.trimIndent()

        val parsed = parseSummarizerResponse(response)
        assertEquals("Fundamental Rights guarantee civil liberties in India.", parsed.summary)
        assertEquals("High-yield for Prelims Articles 12-35 and GS Paper II Mains.", parsed.examInsights)
        assertEquals(
            listOf(
                "Directive Principles of State Policy",
                "Basic Structure Doctrine",
                "Constitutional Remedies"
            ),
            parsed.relatedTopics
        )
    }

    @Test
    fun `falls back gracefully when headers are missing`() {
        val raw = "Plain summary without section headers."
        val parsed = parseSummarizerResponse(raw)
        assertEquals(raw, parsed.summary)
        assertEquals("", parsed.examInsights)
        assertEquals(emptyList<String>(), parsed.relatedTopics)
    }
}
