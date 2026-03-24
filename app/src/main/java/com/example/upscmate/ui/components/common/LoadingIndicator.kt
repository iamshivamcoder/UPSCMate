package com.example.upscmate.ui.components.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * A professionally styled loading indicator with animation and optional text.
 * 
 * @param modifier Modifier for customizing the indicator's appearance
 * @param color The color of the progress indicator (defaults to app focus color)
 * @param message Optional loading message to display below the spinner
 * @param showBackground Whether to show a background surface behind the loader
 */
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.focus,
    message: String? = null,
    showBackground: Boolean = false
) {
    // Animation for the pulse effect
    val scale = remember { Animatable(1f) }
    
    // Track animation cycles to change loading dots
    var dotCount by remember { mutableStateOf(1) }
    
    LaunchedEffect(key1 = Unit) {
        // Pulsing scale animation
        scale.animateTo(
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(600),
                repeatMode = RepeatMode.Reverse
            )
        )
    }
    
    // Update dot count for ellipsis animation
    LaunchedEffect(key1 = Unit) {
        while (true) {
            delay(500)
            dotCount = (dotCount % 3) + 1
        }
    }

    val content = @Composable {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(scale.value),
                contentAlignment = Alignment.Center
            ) {
                // Background circle
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.1f))
                )
                
                // Spinner
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp),
                    color = color,
                    strokeWidth = 4.dp,
                    strokeCap = StrokeCap.Round
                )
            }
            
            if (message != null) {
                val dots = ".".repeat(dotCount)
                Text(
                    text = "$message$dots",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = color,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
    
    if (showBackground) {
        Surface(
            modifier = modifier,
            color = ThemeConfig.AppColors.getSurfaceColor(1).copy(alpha = 0.9f),
            shape = MaterialTheme.shapes.medium
        ) {
            content()
        }
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}