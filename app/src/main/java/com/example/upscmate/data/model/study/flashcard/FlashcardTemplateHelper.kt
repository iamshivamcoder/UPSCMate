package com.example.upscmate.data.model.study.flashcard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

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
    // Default template - blue/purple gradient
    FlashcardTemplateType.DEFAULT -> {
        val primaryColor = ThemeConfig.AppColors.study
        val secondaryColor = ThemeConfig.AppColors.memory
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.linearGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.05f),
                    primaryColor.copy(alpha = 0.08f)
                )
            ),
            textColor = ThemeConfig.AppColors.study,
            buttonColor = ThemeConfig.AppColors.study,
            borderColor = ThemeConfig.AppColors.study,
            accentColor = ThemeConfig.AppColors.focus,
            decorationContent = {
                // Subtle decorations in corners
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.05f))
                    )
                }
            }
        )
    }
    
    // Gradient template - warm orange/yellow gradient
    FlashcardTemplateType.GRADIENT -> {
        val primaryColor = ThemeConfig.AppColors.important
        val secondaryColor = ThemeConfig.AppColors.creativity
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.linearGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = 0.12f),
                    primaryColor.copy(alpha = 0.08f)
                )
            ),
            textColor = Color(0xFF3D2C1F), // Deep warm brown for text
            buttonColor = primaryColor,
            borderColor = secondaryColor,
            accentColor = primaryColor,
            decorationContent = {
                // Decorative element in the background
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = primaryColor.copy(alpha = 0.1f),
                        modifier = Modifier
                            .padding(24.dp)
                            .size(100.dp)
                            .alpha(0.15f)
                            .blur(4.dp)
                    )
                }
            }
        )
    }
    
    // Minimal template - clean professional look with subtle accents
    FlashcardTemplateType.MINIMAL -> {
        val primaryColor = ThemeConfig.AppColors.expert
        val secondaryColor = ThemeConfig.AppColors.analysis
        
        FlashcardTemplateInfo(
            backgroundGradient = Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFF8F9FA)
                )
            ),
            textColor = Color(0xFF212121), // Near black
            buttonColor = primaryColor,
            borderColor = secondaryColor,
            accentColor = secondaryColor,
            decorationContent = {
                // Minimal top bar accent
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.4f)
                            .size(width = 80.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.6f),
                                        secondaryColor.copy(alpha = 0.6f)
                                    )
                                )
                            )
                    )
                }
            }
        )
    }
}