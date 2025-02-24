package com.example.upscmate.ui.utils

import com.example.upscmate.ui.screens.study.flashcards.FlashCard
import java.util.regex.Pattern

object TextToFlashCardGenerator {
    private val BE_VERBS = Pattern.compile("\\b(is|are|was|were)\\b", Pattern.CASE_INSENSITIVE)
    private val DEFINITION_WORDS = Pattern.compile("\\b(means|refers to|defined as)\\b", Pattern.CASE_INSENSITIVE)
    private val DATE_PATTERN = Pattern.compile("\\b\\d{4}\\b")
    private val COMMON_STARTERS = Pattern.compile(
        "^(The|A|An|In|On|At|During|While|When|If|Because|Although|However|Therefore|Thus|Moreover|Furthermore|Additionally|Also|)\\s*",
        Pattern.CASE_INSENSITIVE
    )

    fun generateFromText(text: String, subject: String, topic: String): List<FlashCard> {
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
                            FlashCard(
                                front = "What/Who ${parts[1].trim()}?",
                                back = parts[0].trim(),
                                topic = topic,
                                subject = subject
                            )
                        )
                    }
                }
                
                // For sentences with key definition indicators
                DEFINITION_WORDS.matcher(sentence).find() -> {
                    val parts = sentence.split(DEFINITION_WORDS.toRegex(), 2)
                    if (parts.size == 2) {
                        flashcards.add(
                            FlashCard(
                                front = "Define: ${parts[0].trim()}",
                                back = parts[1].trim(),
                                topic = topic,
                                subject = subject
                            )
                        )
                    }
                }
                
                // For sentences with dates
                DATE_PATTERN.matcher(sentence).find() -> {
                    val matcher = DATE_PATTERN.matcher(sentence)
                    if (matcher.find()) {
                        flashcards.add(
                            FlashCard(
                                front = "What significant event happened in ${matcher.group()}?",
                                back = sentence,
                                topic = topic,
                                subject = subject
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
                        FlashCard(
                            front = "Explain: ${
                                cleanSentence.split(" ").take(5).joinToString(" ") + "..."
                            }",
                            back = sentence,
                            topic = topic,
                            subject = subject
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