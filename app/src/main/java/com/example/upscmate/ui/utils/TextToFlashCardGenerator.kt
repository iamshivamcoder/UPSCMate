package com.example.upscmate.ui.utils

import com.example.upscmate.data.model.study.flashcard.FlashCard
import java.util.regex.Pattern

object TextToFlashCardGenerator {
    private val BE_VERBS = Pattern.compile("\\b(is|are|was|were)\\b", Pattern.CASE_INSENSITIVE)
    private val DEFINITION_WORDS = Pattern.compile("\\b(means|refers to|defined as)\\b", Pattern.CASE_INSENSITIVE)
    private val DATE_PATTERN = Pattern.compile("\\b\\d{4}\\b")
    private val COMMON_STARTERS = Pattern.compile(
        "^(The|A|An|In|On|At|During|While|When|If|Because|Although|However|Therefore|Thus|Moreover|Furthermore|Additionally|Also|)\\s*",
        Pattern.CASE_INSENSITIVE
    )

    fun createFlashCard(
        front: String,
        back: String,
        deckId: Long
    ): FlashCard {
        return FlashCard(
            id = System.currentTimeMillis(),
            front = front,
            back = back,
            deckId = deckId
        )
    }

    fun generateFromText(text: String, deckId: Long): List<FlashCard> {
        // Split text into sentences
        val sentences = text.split("""[.!?]""".toRegex())
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val flashcards = mutableListOf<FlashCard>()

        sentences.forEach { sentence ->
            // Simple question generation based on sentence structure
            when {
                // For sentences with "is", "are", "was", "were"
                BE_VERBS.matcher(sentence).find() -> {
                    val parts = sentence.split(BE_VERBS.toRegex(), 2)
                    if (parts.size == 2) {
                        flashcards.add(
                            createFlashCard(
                                front = "What/Who ${parts[1].trim()}?",
                                back = parts[0].trim(),
                                deckId = deckId
                            )
                        )
                    }
                }
                
                // For sentences with key definition indicators
                DEFINITION_WORDS.matcher(sentence).find() -> {
                    val parts = sentence.split(DEFINITION_WORDS.toRegex(), 2)
                    if (parts.size == 2) {
                        flashcards.add(
                            createFlashCard(
                                front = "Define: ${parts[0].trim()}",
                                back = parts[1].trim(),
                                deckId = deckId
                            )
                        )
                    }
                }
                
                // For sentences with dates
                DATE_PATTERN.matcher(sentence).find() -> {
                    val matcher = DATE_PATTERN.matcher(sentence)
                    if (matcher.find()) {
                        flashcards.add(
                            createFlashCard(
                                front = "What significant event happened in ${matcher.group()}?",
                                back = sentence,
                                deckId = deckId
                            )
                        )
                    }
                }
                
                // For general facts
                else -> {
                    // Remove common starting words for better questions
                    val cleanSentence = COMMON_STARTERS.matcher(sentence)
                        .replaceFirst("")
                        .trim()
                    
                    flashcards.add(
                        createFlashCard(
                            front = "Explain: ${
                                cleanSentence.split(" ").take(5).joinToString(" ") + "..."
                            }",
                            back = sentence,
                            deckId = deckId
                        )
                    )
                }
            }
        }

        return flashcards
    }

    private fun Pattern.toRegex(): Regex {
        return this.pattern().toRegex(RegexOption.IGNORE_CASE)
    }
}