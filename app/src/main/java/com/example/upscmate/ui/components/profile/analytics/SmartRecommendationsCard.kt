package com.example.upscmate.ui.components.profile.analytics

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Smart recommendation card that analyzes user data to provide personalized insights
 * This enhanced version uses real data instead of static recommendations
 */
@Composable
fun SmartRecommendationsCard(
    studyStats: Map<String, Float> = emptyMap(),
    subjectPerformance: Map<String, Float> = emptyMap(),
    accuracy: Float = 0f,
    streakDays: Int = 0,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    val recommendations = buildSmartRecommendations(
        studyStats = studyStats,
        subjectPerformance = subjectPerformance,
        accuracy = accuracy,
        streakDays = streakDays
    )
    
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.creativity.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.creativity
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Smart Insights",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.creativity,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(
                color = ThemeConfig.AppColors.creativity.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            )
            
            if (recommendations.isEmpty()) {
                Text(
                    text = "Start studying to receive personalized insights based on your performance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            } else {
                recommendations.forEach { recommendation ->
                    SmartRecommendationItem(
                        icon = recommendation.icon,
                        title = recommendation.title,
                        description = recommendation.description,
                        color = recommendation.color
                    )
                }
            }
        }
    }
}

/**
 * Individual recommendation item with icon, title and description
 */
@Composable
private fun SmartRecommendationItem(
    icon: ImageVector,
    title: String,
    description: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = color.copy(alpha = 0.1f),
            modifier = Modifier.padding(end = 12.dp, top = 2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .padding(8.dp)
                    .size(20.dp)
            )
        }
        
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Recommendation data class for holding smart insights
 */
private data class Recommendation(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val color: Color
)

/**
 * Generate intelligent recommendations based on actual user data
 */
private fun buildSmartRecommendations(
    studyStats: Map<String, Float>,
    subjectPerformance: Map<String, Float>,
    accuracy: Float,
    streakDays: Int
): List<Recommendation> {
    val recommendations = mutableListOf<Recommendation>()
    
    // Find weak subject if any exists
    subjectPerformance.entries
        .filter { it.value < 0.4f } // Progress less than 40%
        .minByOrNull { it.value }
        ?.let { weakSubject ->
            recommendations.add(
                Recommendation(
                    icon = Icons.Default.Warning,
                    title = "Weak Area: ${weakSubject.key}",
                    description = "This subject needs more attention with only ${(weakSubject.value * 100).toInt()}% completion.",
                    color = ThemeConfig.AppColors.important
                )
            )
        }
    
    // Study time pattern analysis
    if (studyStats.isNotEmpty()) {
        // Find best and worst study days
        val bestDay = studyStats.maxByOrNull { it.value }
        val worstDay = studyStats.minByOrNull { it.value }
        
        if (bestDay != null && worstDay != null && bestDay.value > 0f) {
            val bestLabel = if (bestDay.value >= 1f) "%.1f h".format(bestDay.value) else "${(bestDay.value * 60f).toInt()} min"
            val worstLabel = if (worstDay.value >= 1f) "%.1f h".format(worstDay.value) else "${(worstDay.value * 60f).toInt()} min"
            recommendations.add(
                Recommendation(
                    icon = Icons.Default.Schedule,
                    title = "Study Pattern",
                    description = "You study best on ${bestDay.key} ($bestLabel). Consider adding time on ${worstDay.key} ($worstLabel).",
                    color = ThemeConfig.AppColors.study
                )
            )
        }
    }
    
    // Accuracy-based recommendation
    if (accuracy > 0) {
        val (title, description, icon, color) = when {
            accuracy > 0.75f -> Quadruple(
                "Strong Performance",
                "Your ${(accuracy * 100).toInt()}% accuracy is excellent! Try more difficult questions next.",
                Icons.AutoMirrored.Filled.TrendingUp,
                ThemeConfig.AppColors.success
            )
            accuracy < 0.5f -> Quadruple(
                "Accuracy Needs Work",
                "Your ${(accuracy * 100).toInt()}% accuracy suggests reviewing fundamental concepts.",
                Icons.AutoMirrored.Filled.TrendingDown,
                ThemeConfig.AppColors.important
            )
            else -> Quadruple(
                "Average Performance",
                "Your ${(accuracy * 100).toInt()}% accuracy is good. Focus on improving weak areas.",
                Icons.AutoMirrored.Filled.ShowChart,
                ThemeConfig.AppColors.memory
            )
        }
        
        recommendations.add(
            Recommendation(
                icon = icon,
                title = title,
                description = description,
                color = color
            )
        )
    }
    
    // Consistency insights
    if (streakDays > 0) {
        val streakMessage = when {
            streakDays > 7 -> "Excellent consistency! Your ${streakDays}-day streak shows great dedication."
            streakDays > 3 -> "Good job maintaining a ${streakDays}-day streak. Keep building this habit!"
            else -> "You're on a ${streakDays}-day streak. Try to study consistently for better retention."
        }
        
        recommendations.add(
            Recommendation(
                icon = Icons.Default.StarOutline,
                title = "Streak Insights",
                description = streakMessage,
                color = ThemeConfig.AppColors.analysis
            )
        )
    }
    
    // If we still don't have recommendations, add a default one
    if (recommendations.isEmpty()) {
        recommendations.add(
            Recommendation(
                icon = Icons.Default.BrokenImage,
                title = "Not Enough Data",
                description = "Complete more study sessions, quizzes and tests to receive personalized insights.",
                color = ThemeConfig.AppColors.focus
            )
        )
    }
    
    return recommendations
}

// Helper class for multiple return values
private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)