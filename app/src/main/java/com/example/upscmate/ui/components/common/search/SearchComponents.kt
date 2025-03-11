package com.example.upscmate.ui.components.common.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.icon.MediumIcon
import com.example.upscmate.ui.theme.AppSpacing

/**
 * Search bar with optional filter functionality
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search...",
    onFilterClick: (() -> Unit)? = null,
    activeFilters: Int = 0,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onSearch: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.medium, vertical = AppSpacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Search field
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(placeholder)
            },
            leadingIcon = {
                MediumIcon(
                    icon = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = contentColor.copy(alpha = 0.7f)
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = contentColor,
                unfocusedBorderColor = contentColor.copy(alpha = 0.5f)
            ),
            keyboardActions = KeyboardActions(
                onDone = { onSearch?.invoke() }
            ),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        
        if (onFilterClick != null) {
            Spacer(modifier = Modifier.width(AppSpacing.small))
            
            // Filter button with badge
            Box(contentAlignment = Alignment.TopEnd) {
                IconButton(onClick = onFilterClick) {
                    MediumIcon(
                        icon = Icons.Outlined.FilterList,
                        contentDescription = "Filter",
                        tint = if (activeFilters > 0) contentColor else contentColor.copy(alpha = 0.7f)
                    )
                }
                
                if (activeFilters > 0) {
                    Surface(
                        color = contentColor,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 4.dp, end = 4.dp)
                    ) {
                        Text(
                            text = activeFilters.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = backgroundColor
                        )
                    }
                }
            }
        }
    }
}

/**
 * Search bar with chips for quick filtering
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBarWithChips(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (() -> Unit)? = null,
    chips: List<FilterChip>,
    modifier: Modifier = Modifier,
    placeholder: String = "Search..."
) {
    Column(modifier = modifier) {
        SearchBar(
            query = query,
            onQueryChange = onQueryChange,
            placeholder = placeholder,
            onSearch = onSearch
        )
        
        if (chips.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.medium),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.small)
            ) {
                chips.forEach { chip ->
                    FilterChip(
                        selected = chip.selected,
                        onClick = chip.onClick,
                        label = { Text(chip.label) },
                        leadingIcon = chip.icon?.let { icon ->
                            {
                                MediumIcon(
                                    icon = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

data class FilterChip(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null
)