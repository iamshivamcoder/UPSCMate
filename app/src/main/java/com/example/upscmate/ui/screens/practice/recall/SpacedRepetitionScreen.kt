// ... existing code ...
package com.example.upscmate.ui.screens.practice.recall

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.buttons.PrimaryButton
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacedRepetitionScreen(navController: NavController) {
   Scaffold(
       topBar = {
           TopAppBar(
               title = { 
                   Text(
                       "Spaced Repetition",
                       color = ThemeConfig.AppColors.practice,
                       style = MaterialTheme.typography.titleLarge.copy(
                           fontWeight = FontWeight.Bold
                       )
                   )
               },
               navigationIcon = {
                   IconButton(onClick = { navController.navigateUp() }) {
                       Icon(
                           imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                           contentDescription = "Back",
                           tint = ThemeConfig.AppColors.practice
                       )
                   }
               },
               colors = TopAppBarDefaults.topAppBarColors(
                   containerColor = MaterialTheme.colorScheme.surface
               )
           )
       }
   ) { padding ->
       Column(
           modifier = Modifier
               .fillMaxSize()
               .padding(padding)
               .padding(16.dp),
           horizontalAlignment = Alignment.CenterHorizontally,
           verticalArrangement = Arrangement.spacedBy(16.dp)
       ) {
            // Header description
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = ThemeConfig.AppColors.practice.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Spaced Repetition Learning",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ThemeConfig.AppColors.practice
                    )
                    Text(
                        "Review content at increasing intervals to optimize long-term memory retention. " +
                        "This scientifically-proven method helps you remember more with less study time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.textSecondary
                    )
                }
            }
            
            // Spacing options
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Select Learning Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ThemeConfig.AppColors.textPrimary
                    )
                    
                    // Options
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpacingScheduleItem(
                            title = "Standard (1-3-7 Schedule)",
                            description = "Review after 1 day, 3 days, and then 7 days",
                            color = ThemeConfig.AppColors.practice,
                            isSelected = true
                        )
                        
                        SpacingScheduleItem(
                            title = "Intensive (1-2-4-7 Schedule)",
                            description = "More frequent reviews for difficult topics",
                            color = ThemeConfig.AppColors.practice,
                            isSelected = false
                        )
                        
                        SpacingScheduleItem(
                            title = "Extended (2-5-14 Schedule)",
                            description = "Longer intervals for better retention",
                            color = ThemeConfig.AppColors.practice,
                            isSelected = false
                        )
                    }
                }
            }
            
            // Subject selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Select Subjects",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ThemeConfig.AppColors.textPrimary
                    )
                    
                    // Subject chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubjectChip(text = "History", selected = true)
                        SubjectChip(text = "Polity", selected = true)
                        SubjectChip(text = "Geography", selected = false)
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubjectChip(text = "Economy", selected = false)
                        SubjectChip(text = "Environment", selected = false)
                        SubjectChip(text = "Science", selected = false)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Start button
            PrimaryButton(
                text = "Start Spaced Repetition",
                onClick = { /* Start functionality to be implemented */ },
                color = ThemeConfig.AppColors.practice,
                modifier = Modifier.fillMaxWidth()
            )
       }
   }
}

@Composable
private fun SpacingScheduleItem(
    title: String,
    description: String,
    color: Color,
    isSelected: Boolean
) {
    val backgroundColor = if (isSelected) color.copy(alpha = 0.1f) else Color.Transparent
    val borderColor = if (isSelected) color else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.medium
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = color
            )
        )
        
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun SubjectChip(
    text: String,
    selected: Boolean
) {
    val color = if (selected) ThemeConfig.AppColors.practice else MaterialTheme.colorScheme.outline
    val backgroundColor = if (selected) ThemeConfig.AppColors.practice.copy(alpha = 0.1f) else Color.Transparent
    
    Surface(
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, color),
        color = backgroundColor,
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) ThemeConfig.AppColors.practice else MaterialTheme.colorScheme.onSurface
            )
            
            if (selected) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ThemeConfig.AppColors.practice
                )
            }
        }
    }
}