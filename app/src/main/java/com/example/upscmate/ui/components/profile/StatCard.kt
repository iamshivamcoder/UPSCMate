package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.delay

/**
 * An enhanced card component displaying a statistic with an icon, value, and title
 *
 * @param title The label describing what this statistic represents
 * @param value The value of the statistic to display
 * @param icon The icon representing this statistic type
 * @param color The accent color for the card theme
 * @param isAnimated Whether to animate the value when displayed
 * @param modifier Optional modifier for the card
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color = ThemeConfig.AppColors.practice,
    isAnimated: Boolean = true,
    modifier: Modifier = Modifier
) {
    var animatedValue by remember { mutableStateOf(0) }
    val cleanValue = value.replace("null", "0")
    val targetValue = cleanValue.filter { it.isDigit() }.toIntOrNull() ?: 0

    // Animation logic
    androidx.compose.runtime.LaunchedEffect(targetValue) {
        if (isAnimated) {
            val animationDuration = 1000 // 1 second
            val stepDuration = animationDuration / targetValue.coerceAtLeast(1)

            for (i in 0..targetValue) {
                animatedValue = i
                delay(stepDuration.toLong().coerceAtMost(50))
            }
        } else {
            animatedValue = targetValue
        }
    }

    // Format value with prefix/suffix if present
    val prefix = if (value.isNotEmpty() && !value[0].isDigit()) value.takeWhile { !it.isDigit() } else ""
    val suffix = if (value.isNotEmpty() && !value.last().isDigit()) value.takeLastWhile { !it.isDigit() } else ""
    val displayValue = if (isAnimated) "$prefix$animatedValue$suffix" else value

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(16.dp))
                .shadow(8.dp)
        ) {
            // Top gradient decoration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                color,
                                color.copy(alpha = 0.7f),
                                color.copy(alpha = 0.3f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(32.dp)
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = displayValue,
                    style = MaterialTheme.typography.titleLarge,
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize * 1.2
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * A StatCard component that loads data from the ProfileViewModel
 */
@Composable
fun ProfileStatCard(
    statType: ProfileStatType,
    studyStats: com.example.upscmate.ui.viewmodel.profile.StudyStats,
    icon: ImageVector,
    color: Color = ThemeConfig.AppColors.practice,
    modifier: Modifier = Modifier
) {
    // Get the appropriate stat value based on type
    val (title, value) = when (statType) {
        ProfileStatType.STUDY_HOURS -> "Study Hours" to "${studyStats.studyHours}h"
        ProfileStatType.QUESTIONS -> "Questions" to "${studyStats.questionsAnswered}"
        ProfileStatType.TESTS -> "Tests" to "${studyStats.testsCompleted}"
        ProfileStatType.STREAK -> "Day Streak" to "${studyStats.streakDays}"
    }

    StatCard(
        title = title,
        value = value,
        icon = icon,
        color = color,
        modifier = modifier
    )
}

enum class ProfileStatType {
    STUDY_HOURS,
    QUESTIONS,
    TESTS,
    STREAK
}