package com.example.upscmate.ui.components.common.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.StudyStats
import kotlinx.coroutines.delay

@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable (ColumnScope.() -> Unit)
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        content()
    }
}

@Composable
fun ThemedColumnCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun ClickableThemedCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    onClick: () -> Unit,
    content: @Composable (ColumnScope.() -> Unit)
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun IconTitleCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice,
    content: @Composable ColumnScope.() -> Unit
) {
    ThemedColumnCard(
        modifier = modifier,
        color = color
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = color
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        content()
    }
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice
) {
    ClickableThemedCard(
        modifier = modifier.fillMaxWidth(),
        color = color,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = 0.7f)
                )
            }
        }
    }
}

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
    var animatedValue by remember { mutableIntStateOf(0) }
    val cleanValue = value.replace("null", "0")
    val targetValue = cleanValue.filter { it.isDigit() }.toIntOrNull() ?: 0

    // Animation logic
    LaunchedEffect(targetValue) {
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
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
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

                Spacer(modifier = Modifier.height(8.dp))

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
    studyStats: StudyStats,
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
