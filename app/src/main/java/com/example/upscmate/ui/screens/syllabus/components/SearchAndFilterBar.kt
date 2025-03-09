package com.example.upscmate.ui.screens.syllabus.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAndFilterBar(
   searchQuery: String,
   onSearchQueryChange: (String) -> Unit,
   selectedFilters: Set<String>,
   onFilterChange: (String) -> Unit,
   onClearFilters: () -> Unit,
   isLoading: Boolean = false,
   errorMessage: String? = null,
   onRetry: (() -> Unit)? = null,
   modifier: Modifier = Modifier
) {
    var showFilters by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Search Bar with Error Handling
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { 
                if (it.length <= 50) { // Prevent extremely long search queries
                    onSearchQueryChange(it) 
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape),
            placeholder = { Text("Search topics, concepts...") },
            leadingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = ThemeConfig.AppColors.study,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = ThemeConfig.AppColors.study
                    )
                }
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Clear search",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (errorMessage != null) MaterialTheme.colorScheme.error else ThemeConfig.AppColors.study,
                unfocusedBorderColor = if (errorMessage != null) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else ThemeConfig.AppColors.study.copy(alpha = 0.5f)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            singleLine = true,
            enabled = !isLoading,
            isError = errorMessage != null
        )

        // Error Message Display
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            errorMessage?.let { error ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    onRetry?.let { retry ->
                        TextButton(
                            onClick = retry,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.onBackground
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }

        // Filter Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { showFilters = !showFilters },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            ) {
                Icon(
                    Icons.Default.FilterList,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (showFilters) "Hide Filters" else "Show Filters",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (selectedFilters.isNotEmpty()) {
                Badge(
                    containerColor = ThemeConfig.AppColors.study
                ) {
                    Text(
                        text = selectedFilters.size.toString(),
                        color = Color.White
                    )
                }
                TextButton(
                    onClick = onClearFilters,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Text("Clear All")
                }
            }
        }

        // Filter Chips
        AnimatedVisibility(visible = showFilters) {
            FilterChips(
                selectedFilters = selectedFilters,
                onFilterChange = onFilterChange
            )
        }

        // Selected Filters
        if (selectedFilters.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(selectedFilters.toList()) { filter ->
                    InputChip(
                        selected = true,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter) },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove $filter filter",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                            selectedLabelColor = ThemeConfig.AppColors.study,
                            selectedTrailingIconColor = ThemeConfig.AppColors.study
                        )
                    )
                }
            }
        }
    }
}

// Filter Chips
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChips(
   selectedFilters: Set<String>,
   onFilterChange: (String) -> Unit
) {
   val filters = remember {
       listOf(
           "Important", "Quick Revision", "Previous Year",
           "Basic", "Advanced", "Conceptual",
           "Map Based", "Data/Facts", "Current Affairs"
       )
   }

   Column(
       modifier = Modifier.padding(vertical = 8.dp),
       verticalArrangement = Arrangement.spacedBy(8.dp)
   ) {
       Text(
           text = "Filter by:",
           style = MaterialTheme.typography.bodyMedium.copy(
               fontWeight = FontWeight.Medium
           ),
           color = ThemeConfig.AppColors.study
       )

       LazyRow(
           horizontalArrangement = Arrangement.spacedBy(12.dp),
           contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
       ) {
           items(filters) { filter ->
               // Create an enhanced filter chip with animation and improved visual design
               EnhancedFilterChip(
                   text = filter,
                   selected = filter in selectedFilters,
                   onClick = { onFilterChange(filter) },
                   color = ThemeConfig.AppColors.study
               )
           }
       }
   }
}

/**
* Enhanced filter chip with improved appearance and animations
*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedFilterChip(
   text: String,
   selected: Boolean,
   onClick: () -> Unit,
   color: Color = ThemeConfig.AppColors.study,
   modifier: Modifier = Modifier
) {
   // Animation for pressed state
   var isPressed by remember { mutableStateOf(false) }
   val coroutineScope = rememberCoroutineScope()
   
   // Animation for elevation when selected
   val elevation by animateFloatAsState(
       targetValue = if (selected) 4f else 1f,
       animationSpec = spring(
           dampingRatio = Spring.DampingRatioMediumBouncy,
           stiffness = Spring.StiffnessMedium
       ),
       label = "elevation"
   )
   
   // Scale animation when clicked
   val scale by animateFloatAsState(
       targetValue = if (isPressed) 0.95f else 1f,
       animationSpec = tween(
           durationMillis = 150,
           easing = LinearOutSlowInEasing
       ),
       label = "scale"
   )
   
   // Background colors with higher contrast for inactive state
   val backgroundColor = when {
       selected -> color.copy(alpha = 0.2f)
       else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f) // Darker shade for inactive
   }
   
   val textColor = when {
       selected -> color
       else -> MaterialTheme.colorScheme.onSurfaceVariant // Darker text for better visibility
   }
   
   // Border based on selection state (thicker when selected)
   val borderWidth = if (selected) 1.5.dp else 0.dp
   
   Surface(
       onClick = {
           isPressed = true
           // Reset pressed state after a short delay
           coroutineScope.launch {
               delay(150)
               isPressed = false
               onClick()
           }
       },
       shape = RoundedCornerShape(16.dp), // More rounded corners
       color = backgroundColor,
       border = if (selected) BorderStroke(borderWidth, color) else null,
       tonalElevation = elevation.dp,
       shadowElevation = elevation.dp,
       modifier = modifier
           .graphicsLayer { 
               scaleX = scale
               scaleY = scale
           }
   ) {
       Row(
           horizontalArrangement = Arrangement.Center,
           verticalAlignment = Alignment.CenterVertically,
           modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp) // Increased padding
       ) {
           // Show a check icon when selected
           if (selected) {
               Icon(
                   imageVector = Icons.Default.Check,
                   contentDescription = null,
                   tint = color,
                   modifier = Modifier
                       .size(18.dp)
                       .padding(end = 6.dp)
               )
           }
           
           Text(
               text = text,
               style = MaterialTheme.typography.labelLarge.copy(
                   fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
               ),
               color = textColor
           )
       }
   }
}

@Composable
private fun SelectedFilters(
   filters: Set<String>,
   onRemoveFilter: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(filters.toList()) { filter ->
            InputChip(
                selected = true,
                onClick = { onRemoveFilter(filter) },
                label = { Text(filter) },
                trailingIcon = {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Remove $filter filter",
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = InputChipDefaults.inputChipColors(
                    selectedContainerColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    selectedLabelColor = ThemeConfig.AppColors.study,
                    selectedTrailingIconColor = ThemeConfig.AppColors.study
                )
            )
        }
    }
}

// Removed FlowRow composable as it's no longer needed