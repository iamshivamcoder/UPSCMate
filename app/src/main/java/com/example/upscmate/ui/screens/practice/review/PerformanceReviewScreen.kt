package com.example.upscmate.ui.screens.practice.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.practice.PracticeCard
import com.example.upscmate.ui.components.practice.PracticeTopBar
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceReviewScreen(navController: NavController) {
   var selectedTimePeriod by remember { mutableStateOf("Week") }

   Scaffold(
       topBar = {
           PracticeTopBar(
               title = "Performance Review",
               onBackClick = { navController.navigateUp() }
           )
       }
   ) { padding ->
       Column(
           modifier = Modifier
               .fillMaxSize()
               .padding(padding)
               .padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(16.dp)
       ) {
           // Time Period Selection
           Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.SpaceEvenly
           ) {
               listOf("Week", "Month", "Year").forEach { period ->
                   FilterChip(
                       selected = selectedTimePeriod == period,
                       onClick = { selectedTimePeriod = period },
                       label = { Text(period) },
                       colors = FilterChipDefaults.filterChipColors(
                           selectedContainerColor = ThemeConfig.AppColors.practice,
                           selectedLabelColor = MaterialTheme.colorScheme.surface
                       )
                   )
               }
           }

           // Stats Overview
           PracticeCard(
               color = ThemeConfig.AppColors.practice
           ) {
               Row(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(16.dp),
                   horizontalArrangement = Arrangement.SpaceAround
               ) {
                   StatItem(
                       value = "85%",
                       label = "Accuracy",
                       icon = Icons.Default.CheckCircle
                   )
                   StatItem(
                       value = "450",
                       label = "Questions",
                       icon = Icons.Default.Quiz
                   )
                   StatItem(
                       value = "12h",
                       label = "Time Spent",
                       icon = Icons.Default.Timer
                   )
               }
           }

           // Performance Chart
           PracticeCard(
               color = ThemeConfig.AppColors.practice,
               modifier = Modifier
                   .fillMaxWidth()
                   .height(200.dp)
           ) {
               Column(
                   modifier = Modifier.padding(16.dp)
               ) {
                   Text(
                       text = "Performance Trend",
                       style = MaterialTheme.typography.titleMedium,
                       color = ThemeConfig.AppColors.practice
                   )
                   Spacer(modifier = Modifier.height(8.dp))
                   // Chart implementation goes here
               }
           }

           // Subject-wise Performance
           PracticeCard(
               color = ThemeConfig.AppColors.practice
           ) {
               Column(
                   modifier = Modifier.padding(16.dp),
                   verticalArrangement = Arrangement.spacedBy(8.dp)
               ) {
                   Text(
                       text = "Subject Performance",
                       style = MaterialTheme.typography.titleMedium,
                       color = ThemeConfig.AppColors.practice
                   )
                   Spacer(modifier = Modifier.height(8.dp))
                   SubjectPerformanceItem(
                       subject = "History",
                       score = 85,
                       color = ThemeConfig.AppColors.success
                   )
                   SubjectPerformanceItem(
                       subject = "Geography",
                       score = 75,
                       color = ThemeConfig.AppColors.memory
                   )
                   SubjectPerformanceItem(
                       subject = "Economy",
                       score = 90,
                       color = ThemeConfig.AppColors.important
                   )
               }
           }

           // Areas for Improvement
           PracticeCard(
               color = ThemeConfig.AppColors.practice
           ) {
               Column(
                   modifier = Modifier.padding(16.dp),
                   verticalArrangement = Arrangement.spacedBy(8.dp)
               ) {
                   Text(
                       text = "Areas for Improvement",
                       style = MaterialTheme.typography.titleMedium,
                       color = ThemeConfig.AppColors.practice
                   )
                   ImprovementItem(
                       text = "Time management in Modern History questions",
                       icon = Icons.Default.Timer
                   )
                   ImprovementItem(
                       text = "Accuracy in Geography Map-based questions",
                       icon = Icons.Default.LocationOn
                   )
               }
           }
           // Metrics
           PracticeCard(
               color = ThemeConfig.AppColors.practice
           ) {
               Column(
                   modifier = Modifier
                       .padding(16.dp)
                       .fillMaxWidth(),
                   verticalArrangement = Arrangement.spacedBy(8.dp)
               ) {
                   Text(
                       text = "Metrics",
                       style = MaterialTheme.typography.titleMedium,
                       color = ThemeConfig.AppColors.practice
                   )
                   Spacer(modifier = Modifier.height(8.dp))
                   val metrics = listOf(
                       Metric("Metric 1", 50, 100),
                       Metric("Metric 2", 75, 100),
                       Metric("Metric 3", 90, 100)
                   )
                   metrics.forEach { metric ->
                       Column(
                           modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                       ) {
                           Text(
                               text = metric.name,
                               style = MaterialTheme.typography.bodyMedium,
                               color = MaterialTheme.colorScheme.onSurface
                           )
                           Spacer(modifier = Modifier.height(4.dp))
                           LinearProgressIndicator(
                               progress = { if (metric.maxValue > 0) (metric.value / metric.maxValue.toFloat()).coerceIn(0f, 1f) else 0f },
                               modifier = Modifier
                                   .fillMaxWidth()
                                   .height(8.dp)
                                   .clip(RoundedCornerShape(4.dp)),
                               trackColor = MaterialTheme.colorScheme.surfaceVariant,
                               color = ThemeConfig.AppColors.study,
                               strokeCap = StrokeCap.Round
                           )
                           HorizontalDivider()
                       }
                   }
               }
           }
       }
   }
}

data class Metric(val name: String, val value: Int, val maxValue: Int)

@Composable
private fun StatItem(
   value: String,
   label: String,
   icon: ImageVector
) {
   Column(
       horizontalAlignment = Alignment.CenterHorizontally
   ) {
       Icon(
           imageVector = icon,
           contentDescription = null,
           tint = ThemeConfig.AppColors.practice,
           modifier = Modifier.size(24.dp)
       )
       Text(
           text = value,
           style = MaterialTheme.typography.titleLarge,
           color = ThemeConfig.AppColors.practice
       )
       Text(
           text = label,
           style = MaterialTheme.typography.bodySmall,
           color = ThemeConfig.AppColors.practice.copy(alpha = 0.7f)
       )
   }
}

@Composable
private fun SubjectPerformanceItem(
   subject: String,
   score: Int,
   color: Color
) {
   Row(
       modifier = Modifier.fillMaxWidth(),
       horizontalArrangement = Arrangement.SpaceBetween,
       verticalAlignment = Alignment.CenterVertically
   ) {
       Text(
           text = subject,
           style = MaterialTheme.typography.bodyMedium,
           color = ThemeConfig.AppColors.practice
       )
       Row(
           verticalAlignment = Alignment.CenterVertically,
           horizontalArrangement = Arrangement.spacedBy(8.dp)
       ) {
           LinearProgressIndicator(
               modifier = Modifier.width(100.dp),
               progress = { score / 100f },
               color = color,
               trackColor = color.copy(alpha = 0.2f)
           )
           Text(
               text = "$score%",
               style = MaterialTheme.typography.bodyMedium,
               color = color
           )
       }
   }
}

@Composable
private fun ImprovementItem(
   text: String,
   icon: ImageVector
) {
   Row(
       modifier = Modifier.fillMaxWidth(),
       horizontalArrangement = Arrangement.spacedBy(16.dp),
       verticalAlignment = Alignment.CenterVertically
   ) {
       Icon(
           imageVector = icon,
           contentDescription = null,
           tint = ThemeConfig.AppColors.practice.copy(alpha = 0.7f),
           modifier = Modifier.size(20.dp)
       )
       Text(
           text = text,
           style = MaterialTheme.typography.bodyMedium,
           color = ThemeConfig.AppColors.practice
       )
   }
}