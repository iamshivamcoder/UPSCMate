package com.example.upscmate.ui.components.study.flashcards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.delay

/**
 * A component that shows AI-suggested flashcards based on the current text input.
 * Suggestions appear as the user types, helping them create better flashcards.
 */
@Composable
fun AIFlashcardSuggestions(
    topic: String,
    onSuggestionAccepted: (AIFlashcard) -> Unit,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Simulated AI suggestions - in a real implementation this would come from an API call
    val suggestions = remember(topic) { simulateSuggestions(topic) }
    var showSuggestions by remember(topic) { mutableStateOf(topic.length > 3 && isVisible) }
    
    // Add a slight delay before showing suggestions to avoid flickering during typing
    LaunchedEffect(topic) {
        if (topic.length > 3 && isVisible) {
            delay(600) // Wait for user to finish typing
            showSuggestions = true
        } else {
            showSuggestions = false
        }
    }
    
    AnimatedVisibility(
        visible = showSuggestions && suggestions.isNotEmpty(),
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(200))
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = "AI Suggestions",
                        tint = ThemeConfig.AppColors.study,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "AI Flashcard Suggestions",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.study,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Divider(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                
                // Suggestions list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    // Performance: Added stable keys to items to prevent unnecessary recompositions
                    items(items = suggestions, key = { it.front + it.back }) { suggestion ->
                        SuggestionItem(
                            suggestion = suggestion,
                            onClick = { onSuggestionAccepted(suggestion) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionItem(
    suggestion: AIFlashcard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        // Difficulty indicator
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    when (suggestion.aiDifficulty) {
                        "EASY" -> ThemeConfig.AppColors.easy.copy(alpha = 0.2f)
                        "HARD" -> ThemeConfig.AppColors.hard.copy(alpha = 0.2f)
                        else -> ThemeConfig.AppColors.medium.copy(alpha = 0.2f)
                    }
                )
                .border(
                    width = 1.dp,
                    color = when (suggestion.aiDifficulty) {
                        "EASY" -> ThemeConfig.AppColors.easy.copy(alpha = 0.5f)
                        "HARD" -> ThemeConfig.AppColors.hard.copy(alpha = 0.5f)
                        else -> ThemeConfig.AppColors.medium.copy(alpha = 0.5f)
                    },
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            Text(
                text = when (suggestion.aiDifficulty) {
                    "EASY" -> "E"
                    "HARD" -> "H"
                    else -> "M"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when (suggestion.aiDifficulty) {
                    "EASY" -> ThemeConfig.AppColors.easy
                    "HARD" -> ThemeConfig.AppColors.hard
                    else -> ThemeConfig.AppColors.medium
                }
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = suggestion.front,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = suggestion.back,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        // Add button
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add suggestion",
            tint = ThemeConfig.AppColors.study,
            modifier = Modifier.size(20.dp)
        )
    }
}

// Sample suggestions generator - in a real implementation this would call an API
private fun simulateSuggestions(topic: String): List<AIFlashcard> {
    if (topic.length < 4) return emptyList()
    
    val suggestions = mutableStateListOf<AIFlashcard>()
    
    // Constitution related suggestions
    if (topic.contains("constitution", ignoreCase = true)) {
        suggestions.add(
            AIFlashcard(
                front = "What is the Preamble of the Indian Constitution?",
                back = "The Preamble is an introductory statement that sets out the guiding principles of the constitution, declaring India as a sovereign, socialist, secular, democratic republic.",
                aiDifficulty = "MEDIUM",
                keywords = listOf("Preamble", "sovereign", "socialist", "secular", "democratic")
            )
        )
        suggestions.add(
            AIFlashcard(
                front = "When was the Indian Constitution adopted?",
                back = "The Constitution of India was adopted on 26 November 1949 and came into effect on 26 January 1950.",
                aiDifficulty = "EASY",
                keywords = listOf("26 November 1949", "26 January 1950")
            )
        )
    }
    
    // History related suggestions
    if (topic.contains("history", ignoreCase = true) || topic.contains("freedom", ignoreCase = true)) {
        suggestions.add(
            AIFlashcard(
                front = "What was the significance of the Quit India Movement?",
                back = "The Quit India Movement (August 1942) was a civil disobedience movement launched by Gandhi for immediate independence of India and played a crucial role in weakening the British resolve to hold onto India.",
                aiDifficulty = "HARD",
                keywords = listOf("Quit India Movement", "Gandhi", "August 1942", "civil disobedience")
            )
        )
    }
    
    // Geography related suggestions
    if (topic.contains("geography", ignoreCase = true) || topic.contains("river", ignoreCase = true)) {
        suggestions.add(
            AIFlashcard(
                front = "Name the major rivers that form the Himalayan River System",
                back = "The Himalayan River System includes the Indus, Ganga, and Brahmaputra river systems originating from the Himalayan mountain ranges.",
                aiDifficulty = "MEDIUM",
                keywords = listOf("Himalayan River System", "Indus", "Ganga", "Brahmaputra")
            )
        )
    }
    
    // Economics related suggestions
    if (topic.contains("economics", ignoreCase = true) || topic.contains("economy", ignoreCase = true)) {
        suggestions.add(
            AIFlashcard(
                front = "What are the key objectives of fiscal policy in India?",
                back = "Fiscal policy in India aims at economic growth, price stability, full employment, reducing inequality in income distribution, and efficient allocation of resources.",
                aiDifficulty = "HARD",
                keywords = listOf("fiscal policy", "economic growth", "price stability", "inequality")
            )
        )
    }
    
    // Default suggestions for other topics
    if (suggestions.isEmpty()) {
        suggestions.add(
            AIFlashcard(
                front = "Define the term: $topic",
                back = "This would include the key definition and important characteristics of $topic in the UPSC context.",
                aiDifficulty = "MEDIUM",
                keywords = listOf(topic)
            )
        )
        suggestions.add(
            AIFlashcard(
                front = "What is the significance of $topic in the Indian context?",
                back = "This would describe the historical, political, or socioeconomic importance of $topic in relation to Indian governance or society.",
                aiDifficulty = "EASY",
                keywords = listOf(topic, "Indian context", "significance")
            )
        )
    }
    
    return suggestions
}