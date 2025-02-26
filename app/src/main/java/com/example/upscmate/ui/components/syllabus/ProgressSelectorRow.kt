package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun ProgressSelectorRow(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            FilterChip(
                selected = isSelected,
                onClick = { onOptionSelected(option) },
                label = { 
                    Text(
                        text = option,
                        color = if (isSelected) 
                            ThemeConfig.AppColors.focus 
                        else 
                            ThemeConfig.AppColors.textSecondary
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f),
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = if (isSelected) 
                        ThemeConfig.AppColors.focus 
                    else 
                        ThemeConfig.AppColors.border,
                    enabled = true,
                    selected = isSelected
                )
            )
        }
    }
}