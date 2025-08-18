package com.example.upscmate.data.model.study.flashcard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.serialization.Serializable

// From FlashCardModels.kt
/**
 * Enhanced enum with multiple flashcard template types
 */
enum class FlashcardTemplateType {
    DEFAULT,
    GRADIENT,
    MINIMAL,
    CLASSIC,
    MODERN
}

data class FlashCard(
    val id: Long = 0,
    val front: String,
    val back: String,
    val hint: String = "",
    val deckId: Long,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val lastReviewed: Long = System.currentTimeMillis(),
    val templateType: String = FlashcardTemplateType.DEFAULT.name
)

data class FlashCardDeck(
    val id: Long = 0,
    val name: String,
    val subject: String,
    val topic: String,
    val cards: List<FlashCard> = emptyList()
)

enum class Difficulty {
    EASY, MEDIUM, HARD
}

data class FlashCardState(
    val currentDeck: FlashCardDeck? = null,
    val currentCard: FlashCard? = null,
    val isCardFlipped: Boolean = false,
    val reviewedCards: Int = 0,
    val filterMode: DifficultyFilter = DifficultyFilter.ALL
)

enum class DifficultyFilter {
    ALL, EASY, MEDIUM, HARD, UNREVIEWED
}

// From AIFlashcardModels.kt
/**
 * Represents an AI-generated flashcard with front and back content
 */
@Serializable
data class AIFlashcard(
    val front: String,
    val back: String,
    val hint: String? = null,
    val selected: Boolean = true,
    val aiDifficulty: String = "MEDIUM", // Storing as string to avoid enum conflicts
    val keywords: List<String> = emptyList()  // For highlighting key concepts
)

/**
 * Represents a set of AI-generated flashcards on a specific topic
 */
@Serializable
data class AIFlashcardSet(
    val topic: String,
    val count: Int,
    val flashcards: List<AIFlashcard>
)

// From DeckCreationState.kt
data class DeckCreationState(
    val isCreatingDeck: Boolean = false,
    val isAddingCard: Boolean = false,
    val tempDeckName: String = "",
    val tempDeckSubject: String = "",
    val tempDeckTopic: String = "",
    val tempCardFront: String = "",
    val tempCardBack: String = "",
    val tempCardHint: String = "",
    val enableHint: Boolean = false
)

// From FlashcardTemplateHelper.kt
/**
 * Container for template visual properties
 */
data class FlashcardTemplateInfo(
    val backgroundGradient: Brush,
    val textColor: Color,
    val buttonColor: Color,
    val borderColor: Color,
    val accentColor: Color,
    val decorationContent: @Composable () -> Unit
)

/**
 * Returns the template properties based on the selected template type
 */
@Composable
fun getFlashcardTemplateInfo(templateType: FlashcardTemplateType): FlashcardTemplateInfo = when(templateType) {
    // Default template - blue/purple gradient with improved depth
    FlashcardTemplateType.DEFAULT -> {
        val primaryColor = ThemeConfig.AppColors.study
        val secondaryColor = ThemeConfig.AppColors.memory
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.linearGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.08f),
                    secondaryColor.copy(alpha = 0.12f),
                    primaryColor.copy(alpha = 0.08f)
                )
            ),
            textColor = ThemeConfig.AppColors.study,
            buttonColor = ThemeConfig.AppColors.study,
            borderColor = primaryColor,
            accentColor = ThemeConfig.AppColors.focus,
            decorationContent = {
                // Enhanced decorations in corners
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top right decoration
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.08f))
                    )
                    
                    // Bottom left subtle pattern
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(24.dp)
                            .size(80.dp)
                            .alpha(0.1f)
                            .blur(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timelapse,
                            contentDescription = null,
                            tint = secondaryColor,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }
            }
        )
    }
    
    // Gradient template - warm rich gradient with improved visual interest
    FlashcardTemplateType.GRADIENT -> {
        val primaryColor = ThemeConfig.AppColors.important
        val secondaryColor = ThemeConfig.AppColors.creativity
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.linearGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = 0.15f),
                    primaryColor.copy(alpha = 0.12f),
                    secondaryColor.copy(alpha = 0.08f)
                )
            ),
            textColor = Color(0xFF3D2C1F), // Deep warm brown for text
            buttonColor = primaryColor,
            borderColor = secondaryColor,
            accentColor = primaryColor,
            decorationContent = {
                // Multiple decorative elements for more visual interest
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Bottom right star
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = primaryColor.copy(alpha = 0.12f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .size(90.dp)
                            .alpha(0.2f)
                            .blur(3.dp)
                    )
                    
                    // Top left smaller star
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = secondaryColor.copy(alpha = 0.15f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(20.dp)
                            .size(40.dp)
                            .alpha(0.25f)
                            .rotate(45f)
                    )
                    
                    // Center background element
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 120.dp)
                            .size(150.dp)
                            .alpha(0.06f)
                            .blur(8.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        secondaryColor.copy(alpha = 0.3f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }
        )
    }
    
    // Minimal template - clean modern look with subtle accents
    FlashcardTemplateType.MINIMAL -> {
        val primaryColor = ThemeConfig.AppColors.expert
        val secondaryColor = ThemeConfig.AppColors.analysis
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFF8F9FA),
                    Color(0xFFF0F2F5)
                )
            ),
            textColor = Color(0xFF212121), // Near black
            buttonColor = primaryColor,
            borderColor = secondaryColor.copy(alpha = 0.5f),
            accentColor = secondaryColor,
            decorationContent = {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top accent bar
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .size(width = 100.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.7f),
                                        secondaryColor.copy(alpha = 0.7f)
                                    )
                                )
                            )
                    )
                    
                    // Bottom subtle accent
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                            .size(width = 60.dp, height = 2.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.3f),
                                        secondaryColor.copy(alpha = 0.3f)
                                    )
                                )
                            )
                    )
                    
                    // Right side subtle dot
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.15f))
                    )
                }
            }
        )
    }
    
    // Classic template - paper-like texture with a traditional look
    FlashcardTemplateType.CLASSIC -> {
        val primaryColor = Color(0xFF5D4037) // Brown
        val secondaryColor = Color(0xFFD7CCC8) // Light brown/paper
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.verticalGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = 0.4f),
                    secondaryColor.copy(alpha = 0.3f),
                    secondaryColor.copy(alpha = 0.5f)
                )
            ),
            textColor = Color(0xFF3E2723), // Dark brown
            buttonColor = primaryColor,
            borderColor = primaryColor.copy(alpha = 0.7f),
            accentColor = primaryColor.copy(alpha = 0.8f),
            decorationContent = {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Paper texture effect (using subtle patterns)
                    for (i in 0..10) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(0.03f)
                                .padding((i * 20).dp, 0.dp)
                                .size(2.dp, 1000.dp)
                                .background(primaryColor.copy(alpha = 0.2f))
                        )
                    }
                    
                    // Corner fold effect
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(40.dp)
                            .clip(CircleShape)
                            .rotate(-45f)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        secondaryColor.copy(alpha = 0.4f),
                                        primaryColor.copy(alpha = 0.1f)
                                    )
                                )
                            )
                    )
                }
            }
        )
    }
    
    // Modern template - sleek design with vibrant accents
    FlashcardTemplateType.MODERN -> {
        val primaryColor = ThemeConfig.AppColors.focus
        val secondaryColor = ThemeConfig.AppColors.study
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF212121).copy(alpha = 0.04f),
                    Color(0xFF424242).copy(alpha = 0.08f),
                    Color(0xFF212121).copy(alpha = 0.05f)
                )
            ),
            textColor = Color(0xFF212121),
            buttonColor = primaryColor,
            borderColor = primaryColor.copy(alpha = 0.7f),
            accentColor = secondaryColor,
            decorationContent = {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Modern geometric elements
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .size(70.dp)
                            .alpha(0.07f)
                            .rotate(30f)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        primaryColor,
                                        secondaryColor
                                    )
                                )
                            )
                    )
                    
                    // Bottom right element
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .size(50.dp)
                            .alpha(0.07f)
                            .rotate(-15f)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        secondaryColor,
                                        primaryColor
                                    )
                                )
                            )
                    )
                    
                    // Center accent
                    Icon(
                        imageVector = Icons.Default.LightMode,
                        contentDescription = null,
                        tint = primaryColor.copy(alpha = 0.05f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(150.dp)
                            .alpha(0.08f)
                            .blur(5.dp)
                    )
                }
            }
        )
    }
}