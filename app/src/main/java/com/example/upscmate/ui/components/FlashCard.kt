package com.example.upscmate.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbsUpDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.screens.study.flashcards.FlashCard
import com.example.upscmate.ui.screens.study.flashcards.Difficulty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashCardView(
    card: FlashCard,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f
    )

    Box(
        modifier = modifier
            .padding(16.dp)
            .aspectRatio(3f/4f)
    ) {
        // Card Shadow
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = ThemeConfig.AppColors.memory.copy(alpha = 0.2f)
        ) { }

        // Main Card
        Card(
            onClick = onFlip,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(2.dp, ThemeConfig.AppColors.memory.copy(alpha = 0.2f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (!isFlipped) 
                            MaterialTheme.colorScheme.surface
                        else 
                            ThemeConfig.AppColors.memory.copy(alpha = 0.05f)
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Subject and Topic
                    Text(
                        text = "${card.subject} • ${card.topic}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ThemeConfig.AppColors.memory.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Card Content
                    Text(
                        text = if (!isFlipped) card.front else card.back,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 24.sp,
                            lineHeight = 32.sp
                        ),
                        textAlign = TextAlign.Center,
                        color = ThemeConfig.AppColors.memory,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.graphicsLayer {
                            rotationY = if (isFlipped) 180f else 0f
                        }
                    )

                    // Hint Text
                    Text(
                        text = "Tap to flip",
                        style = MaterialTheme.typography.labelSmall,
                        color = ThemeConfig.AppColors.memory.copy(alpha = 0.5f),
                        modifier = Modifier
                            .padding(top = 24.dp)
                            .graphicsLayer {
                                rotationY = if (isFlipped) 180f else 0f
                            }
                    )
                }
            }
        }
    }
}

@Composable
fun DifficultyButtonView(
    difficulty: Difficulty,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (color, icon, label) = when (difficulty) {
        Difficulty.EASY -> Triple(
            ThemeConfig.AppColors.easy,
            Icons.Default.ThumbUp,
            "Easy"
        )
        Difficulty.MEDIUM -> Triple(
            ThemeConfig.AppColors.medium,
            Icons.Default.ThumbsUpDown,
            "Medium"
        )
        Difficulty.HARD -> Triple(
            ThemeConfig.AppColors.hard,
            Icons.Default.ThumbDown,
            "Hard"
        )
    }

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
            .height(48.dp)
            .width(120.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
    }
}