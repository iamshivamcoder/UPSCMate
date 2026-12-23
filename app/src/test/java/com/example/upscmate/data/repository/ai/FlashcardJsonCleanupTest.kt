package com.example.upscmate.data.repository.ai

import com.example.upscmate.data.repository.GeminiAIRepositoryImpl
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FlashcardJsonCleanupTest {

    @Test
    fun `cleanFlashcardsJson does not produce double closing braces`() {
        val raw = """
            ```json
            {
              "flashcards": [
                {"front": "Q1", "back": "A1"}
              ]
            }
            ```
        """.trimIndent()

        val cleaned = GeminiAIRepositoryImpl.cleanFlashcardsJson(raw)
        assertThat(cleaned).startsWith("{")
        assertThat(cleaned).endsWith("}")
        assertThat(cleaned.endsWith("}}")).isFalse()
        assertThat(cleaned.count { it == '{' }).isEqualTo(cleaned.count { it == '}' })
    }

    @Test
    fun `cleanFlashcardsJson wraps bare array into flashcards object`() {
        val raw = """[{"front": "Q1", "back": "A1"}]"""

        val cleaned = GeminiAIRepositoryImpl.cleanFlashcardsJson(raw)
        assertThat(cleaned).isEqualTo("""{"flashcards": [{"front": "Q1", "back": "A1"}]}""")
    }

    @Test
    fun `cleanFlashcardsJson strips leading and trailing commentary`() {
        val raw = """Here are your cards: {"flashcards": [{"front": "Q", "back": "A"}]} Hope this helps!"""

        val cleaned = GeminiAIRepositoryImpl.cleanFlashcardsJson(raw)
        assertThat(cleaned).isEqualTo("""{"flashcards": [{"front": "Q", "back": "A"}]}""")
    }
}
