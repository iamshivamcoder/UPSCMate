package com.example.upscmate.ui.components.common.content

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.syllabus.ContentBlock
import java.util.UUID
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Renderer for flashcard content
 */
class FlashcardRenderer : ContentRenderer {
    override fun canRender(contentType: String): Boolean {
        return contentType == "FLASHCARD"
    }
    
    @Composable
    override fun Render(
        contentBlock: ContentBlock,
        modifier: Modifier,
        onInteraction: (ContentInteraction) -> Unit
    ) {
        val content = contentBlock.content
        // Parse Q&A format: "Q: Question|A: Answer"
        val parts = content.split("|")
        val question = parts.firstOrNull()?.removePrefix("Q:")?.trim() ?: "No question provided"
        val answer = parts.getOrNull(1)?.removePrefix("A:")?.trim() ?: "No answer provided"
        
        // Generate a stable ID for this flashcard
        val cardId = remember { UUID.nameUUIDFromBytes(content.toByteArray()).toString() }
        
        // Card flip state
        var isShowingAnswer by remember { mutableStateOf(false) }
        
        // Animation for card flip
        val rotation by animateFloatAsState(
            targetValue = if (isShowingAnswer) 180f else 0f,
            animationSpec = tween(500)
        )
        
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(200.dp)
                .clickable {
                    isShowingAnswer = !isShowingAnswer
                    onInteraction(ContentInteraction.FlipCard(cardId))
                },
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isShowingAnswer) 
                    MaterialTheme.colorScheme.primaryContainer
                else 
                    MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                // Question side
                if (!isShowingAnswer) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashlightOn,
                            contentDescription = "Flashcard",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = question,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Tap to see answer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Answer side (rotated 180 degrees so it appears correct after card flip)
                if (isShowingAnswer) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .graphicsLayer { rotationY = 180f }, // This ensures text isn't mirrored
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Answer:",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = answer,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        
                        // Confidence rating
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "How well did you know this?",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { onInteraction(ContentInteraction.RateConfidence(cardId, 1)) }) {
                                Icon(
                                    imageVector = Icons.Default.SentimentVeryDissatisfied,
                                    contentDescription = "Not at all",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            IconButton(onClick = { onInteraction(ContentInteraction.RateConfidence(cardId, 2)) }) {
                                Icon(
                                    imageVector = Icons.Default.SentimentDissatisfied,
                                    contentDescription = "Barely",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                )
                            }
                            IconButton(onClick = { onInteraction(ContentInteraction.RateConfidence(cardId, 3)) }) {
                                Icon(
                                    imageVector = Icons.Default.SentimentSatisfied,
                                    contentDescription = "Somewhat",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onInteraction(ContentInteraction.RateConfidence(cardId, 4)) }) {
                                Icon(
                                    imageVector = Icons.Default.SentimentVerySatisfied,
                                    contentDescription = "Very well",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}