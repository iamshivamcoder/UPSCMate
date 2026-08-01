package com.example.upscmate.ui.components.common.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.upscmate.domain.model.progress.ProgressSummary
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.common.ProgressViewModel
import com.example.upscmate.util.Resource
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Reusable progress widget that can be embedded in different screens
 * Shows an overview of the user's progress with a card UI
 */
@Composable
fun ProgressOverviewWidget(
    modifier: Modifier = Modifier,
    onViewDetailsClick: () -> Unit,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progressState = uiState.progressSummary
    
    // Use derivedStateOf to minimize recompositions
    val progressPercent = remember(progressState) {
        viewModel.getOverallProgressPercent()
    }
    
    // LaunchedEffect to refresh data if stale, but use a key to prevent continuous reloading
    LaunchedEffect(Unit) {
        // Load progress data only once when the widget is first displayed
        viewModel.loadProgressData()
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with title and progress percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.focus
                )
                
                // Progress percentage
                Text(
                    text = "$progressPercent%",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.focus
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Main progress bar
            when (progressState) {
                is Resource.Success<*> -> {
                    val data = (progressState as Resource.Success<ProgressSummary>).data
                    val animatedProgress by animateFloatAsState(
                        targetValue = data.overallProgress,
                        label = "ProgressAnimation"
                    )
                    
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = ThemeConfig.AppColors.focus,
                        trackColor = ThemeConfig.AppColors.focus.copy(alpha = 0.2f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Topics count
                    Text(
                        text = "${data.completedTopics}/${data.totalTopics} topics completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                is Resource.Loading<*> -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Loading state
                    Text(
                        text = "Loading progress data...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                is Resource.Error<*> -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Error state
                    val errorMessage = (progressState as Resource.Error<*>).message
                    Text(
                        text = if (errorMessage.contains("sign in")) "Please sign in to view progress" else "Error loading progress",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Category progress (Prelims, Mains, Optional)
            if (progressState is Resource.Success<*>) {
                val data = (progressState as Resource.Success<ProgressSummary>).data
                
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val studyColor = ThemeConfig.AppColors.study
                    val practiceColor = ThemeConfig.AppColors.practice
                    val analysisColor = ThemeConfig.AppColors.analysis
                    
                    val categories = remember(data) {
                        listOf(
                            Triple("Prelims", data.prelimsProgress, studyColor),
                            Triple("Mains", data.mainsProgress, practiceColor),
                            Triple("Optional", data.optionalProgress, analysisColor)
                        )
                    }
                    
                    categories.forEach { (name, progress, color) ->
                        CategoryProgressRow(
                            name = name,
                            progress = progress,
                            color = color
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // View details button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewDetailsClick() }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "View Details",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = ThemeConfig.AppColors.focus
                )
                
                Spacer(modifier = Modifier.width(4.dp))
                
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "View details",
                    tint = ThemeConfig.AppColors.focus,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}

/**
 * A row showing progress for a specific category (Prelims, Mains, Optional)
 */
@Composable
fun CategoryProgressRow(
    name: String,
    progress: Float,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val progressPercent = remember(progress) { (progress * 100).toInt() }
    
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(64.dp)
        )
        
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
        
        Text(
            text = "$progressPercent%",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = color,
            modifier = Modifier
                .padding(start = 8.dp)
                .width(36.dp),
            textAlign = TextAlign.End
        )
    }
}