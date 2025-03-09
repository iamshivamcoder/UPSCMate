package com.example.upscmate.ui.components.common.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.layout.CardSectionHeader
import com.example.upscmate.ui.components.common.layout.ExpandableSection
import com.example.upscmate.ui.components.common.layout.ListItemWithAction
import com.example.upscmate.ui.components.common.layout.SectionHeader
import com.example.upscmate.ui.components.common.layout.SectionHeaderWithCount
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Example screen demonstrating usage of Section Components
 * 
 * This is a reference implementation showing how to use the standardized
 * section components to create consistent UIs with less code.
 */
@Composable
fun SectionComponentsExample() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AppSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.large)
    ) {
        // Basic Section Header
        item {
            Text(
                text = "Basic Section Header",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            SectionHeader(
                title = "Resources",
                leadingIcon = Icons.Outlined.Book
            )
            
            // Content that would follow the section header
            repeat(3) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.small)
                ) {
                    Text(
                        text = "Resource Item ${it + 1}",
                        modifier = Modifier.padding(AppSpacing.medium)
                    )
                }
            }
        }
        
        // Section Header with Count
        item {
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            Text(
                text = "Section Header with Count",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            SectionHeaderWithCount(
                title = "Practice Questions",
                count = 24,
                leadingIcon = Icons.Outlined.QuestionAnswer,
                color = ThemeConfig.AppColors.practice
            )
            
            // Content that would follow the section header with count
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppSpacing.small)
            ) {
                Text(
                    text = "Practice questions would appear here",
                    modifier = Modifier.padding(AppSpacing.medium)
                )
            }
        }
        
        // Expandable Section
        item {
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            Text(
                text = "Expandable Section",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            var expanded by remember { mutableStateOf(true) }
            
            ExpandableSection(
                title = "Medieval History",
                expanded = expanded,
                onToggle = { expanded = !expanded },
                leadingIcon = Icons.Default.History,
                count = 12,
                color = ThemeConfig.AppColors.study
            ) {
                // Content inside the expandable section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.small)
                ) {
                    repeat(3) {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Topic ${it + 1}",
                                modifier = Modifier.padding(AppSpacing.medium)
                            )
                        }
                    }
                }
            }
        }
        
        // List Items with Action
        item {
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            Text(
                text = "List Items with Action",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(AppSpacing.medium))
            
            CardSectionHeader(
                title = "Settings",
                color = MaterialTheme.colorScheme.primary
            )
            
            Surface(
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 1.dp
            ) {
                Column {
                    ListItemWithAction(
                        title = "Profile Settings",
                        onClick = { /* Handle click */ },
                        leadingIcon = Icons.Default.Person,
                        subtitle = "Edit your profile information",
                        iconTint = MaterialTheme.colorScheme.primary,
                        showDivider = true
                    )
                    
                    ListItemWithAction(
                        title = "Notifications",
                        onClick = { /* Handle click */ },
                        leadingIcon = Icons.Default.Notifications,
                        subtitle = "Configure notification preferences",
                        iconTint = MaterialTheme.colorScheme.primary,
                        showDivider = true
                    )
                    
                    ListItemWithAction(
                        title = "Theme",
                        onClick = { /* Handle click */ },
                        leadingIcon = Icons.Default.Palette,
                        subtitle = "Light, dark, or system theme",
                        trailingContent = {
                            Text(
                                text = "System",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        iconTint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}