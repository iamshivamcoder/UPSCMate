package com.example.upscmate.ui.components.study.flashcards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.FlashcardTemplateType
import com.example.upscmate.data.model.study.flashcard.getFlashcardTemplateInfo
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun FlashcardItem(flashcard: AIFlashcard, templateType: FlashcardTemplateType) {
    var showAnswer by remember { mutableStateOf(false) }
    
    // Use the shared template info function
    val templateInfo = getFlashcardTemplateInfo(templateType)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (templateType == FlashcardTemplateType.MINIMAL) 1.dp else 4.dp
        ),
        onClick = { showAnswer = !showAnswer }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = templateInfo.backgroundGradient)
        ) {
            // Template decoration elements
            templateInfo.decorationContent()
            
            // Card content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (showAnswer) "Answer" else "Question",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = templateInfo.textColor
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    KeywordHighlightText(
                        text = if (showAnswer) flashcard.back else flashcard.front,
                        keywords = flashcard.keywords,
                        style = if ((showAnswer && flashcard.back.length < 100) || 
                               (!showAnswer && flashcard.front.length < 100))
                            MaterialTheme.typography.headlineSmall
                        else 
                            MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        highlightColor = templateInfo.accentColor,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Tap to ${if (showAnswer) "show question" else "show answer"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = templateInfo.textColor.copy(alpha = 0.7f)
                    )
                    
                    // Show hint if available and we're showing the question
                    if (!showAnswer && flashcard.hint != null && flashcard.hint.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hint: ${flashcard.hint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = templateInfo.accentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// Helper to check if text contains complex terms that might benefit from a memory aid
fun containsComplexTerms(text: String): Boolean {
    val complexTerms = listOf(
        "constitution", "amendment", "article", "parliamentary", "federation", "sovereignty",
        "legislature", "judiciary", "executive", "fundamental", "committee", "commission",
        "protocol", "treaty", "convention", "biodiversity", "sustainable", "ecosystem",
        "international", "constitutional", "development", "governance", "jurisdiction"
    )

    return complexTerms.any { term ->
        text.contains(term, ignoreCase = true)
    }
}

// Generate a simple mnemonic or memory aid based on the card content
fun generateMnemonic(question: String, answer: String): String {
    // Extract key words from question and answer
    val content = "$question $answer"
    val words = content.split(" ", ".", ",", ":", ";", "(", ")")
        .filter { it.length > 4 }  // Only consider words longer than 4 chars
        .take(5)                    // Take up to 5 key words

    if (words.isEmpty()) return ""

    // Generate mnemonic based on pattern in content
    return when {
        content.contains("steps", ignoreCase = true) || content.contains(
            "process",
            ignoreCase = true
        ) -> {
            "Remember the sequence: " + words.mapIndexed { index, word ->
                "${index + 1}. ${word.take(3).uppercase()}"
            }.joinToString(" → ")
        }

        content.contains("concept", ignoreCase = true) || content.contains(
            "definition",
            ignoreCase = true
        ) -> {
            "Think of it as: " + words.take(3).joinToString(" + ") {
                it.take(1).uppercase() + it.drop(1)
            }
        }

        content.contains("year", ignoreCase = true) || content.contains(
            "date",
            ignoreCase = true
        ) -> {
            val years = content.split(" ")
                .filter { it.matches(Regex("\\d{4}")) }
                .take(3)

            if (years.isNotEmpty()) {
                "Remember: ${years.joinToString(", ")} - " +
                        words.take(2).joinToString(" & ") { it.take(3).uppercase() }
            } else {
                "Associate with: " + words.joinToString(" + ") { it.take(1).uppercase() }
            }
        }

        else -> {
            // Create an acronym from first letters
            val acronym = words.take(4)
                .map { it.first().uppercase() }
                .joinToString("")

            "Remember the acronym: $acronym (${words.take(4).joinToString(", ")})"
        }
    }
}
