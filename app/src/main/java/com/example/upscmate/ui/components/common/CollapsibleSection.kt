package com.example.upscmate.ui.components.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A reusable collapsible section component with animation, icon, and optional progress indicator.
 * 
 * @param title The title text displayed in the section header
 * @param icon The icon displayed next to the title
 * @param color The theme color for this section (affects icon, title, and progress bar)
 * @param isExpanded Whether the section is expanded to show its content
 * @param onToggle Callback invoked when the section header is clicked
 * @param progress Optional progress value (0f to 1f) to show a progress indicator
 * @param content The composable content to be displayed when the section is expanded
 */
@Composable
fun CollapsibleSection(
    title: String,
    icon: ImageVector,
    color: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    progress: Float? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.15f),  
                        color.copy(alpha = 0.08f)   
                    )
                )
            )
            .clickable(onClick = onToggle)  
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.8f,
                    stiffness = 300f
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section header with toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Section icon with background
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(color.copy(alpha = 0.18f)),  
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(26.dp)
                    )
                }
                
                // Title and progress bar column
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold  
                        ),
                        color = color.copy(alpha = 0.9f),  
                    )
                    if (progress != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.5.dp)),
                            color = color,
                            trackColor = color.copy(alpha = 0.15f),
                        )
                    }
                }
                
                // Expand/collapse arrow
                val rotationState by animateFloatAsState(
                    targetValue = if (isExpanded) 90f else 0f,  
                    animationSpec = spring(
                        dampingRatio = 0.6f,
                        stiffness = 300f
                    ),
                    label = "Arrow Rotation"
                )
                
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(color.copy(alpha = 0.12f)),  
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = color,
                        modifier = Modifier
                            .size(26.dp)
                            .rotate(rotationState)
                    )
                }
            }
            
            // Divider when expanded
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(animationSpec = tween(150)),
                exit = fadeOut(animationSpec = tween(150))
            ) {
                HorizontalDivider(
                    color = color.copy(alpha = 0.25f),  
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }
            
            // Expandable content with enhanced animations
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(animationSpec = tween(300)) + 
                        expandVertically(
                            animationSpec = spring(
                                dampingRatio = 0.7f,  
                                stiffness = 300f
                            )
                        ) + 
                        slideInVertically(
                            animationSpec = tween(300, easing = FastOutSlowInEasing),
                            initialOffsetY = { -40 }
                        ),
                exit = fadeOut(animationSpec = tween(200)) + 
                       shrinkVertically(
                           animationSpec = tween(200)
                       ) +
                       slideOutVertically(
                           animationSpec = tween(200),
                           targetOffsetY = { -40 }
                       )
            ) {
                Box(modifier = Modifier.padding(
                    start = 18.dp, 
                    end = 18.dp, 
                    top = 8.dp, 
                    bottom = 18.dp
                )) {
                    content()
                }
            }
        }
    }
}

/**
 * Use this composable to create a staggered animation effect for the content
 * inside a CollapsibleSection.
 * 
 * @param visible Whether the content should be visible
 * @param index The index used to stagger the animation (higher index = more delay)
 * @param content The content to animate
 */
@Composable
fun StaggeredItem(
    visible: Boolean,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = 300,
                delayMillis = 50 * index
            )
        ) + slideInVertically(
            animationSpec = tween(
                durationMillis = 300,
                delayMillis = 50 * index,
                easing = FastOutSlowInEasing
            ),
            initialOffsetY = { 20 }
        ),
        exit = fadeOut(
            animationSpec = tween(
                durationMillis = 200,
                delayMillis = 20 * index
            )
        )
    ) {
        Box(modifier = modifier) {
            content()
        }
    }
}

/**
 * A simplified version of CollapsibleSection without progress indicator
 */
@Composable
fun SimpleCollapsibleSection(
    title: String,
    icon: ImageVector,
    color: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    CollapsibleSection(
        title = title,
        icon = icon,
        color = color,
        isExpanded = isExpanded,
        onToggle = onToggle,
        progress = null,
        modifier = modifier,
        content = content
    )
}

/**
* A wrapper composable that manages the state of multiple collapsible sections,
* ensuring only one can be expanded at a time (accordion behavior).
*/
@Composable
fun CollapsibleSectionGroup(
   modifier: Modifier = Modifier,
   rememberStateKey: String = "collapsible_section_group",
   content: @Composable (
       isExpanded: (Int) -> Boolean,
       onToggle: (Int) -> Unit
   ) -> Unit
) {
   val expandedSectionIndex = rememberSaveable(key = rememberStateKey) { mutableStateOf(-1) }
   
   Box(modifier = modifier) {
       content(
           isExpanded = { index -> expandedSectionIndex.value == index },
           onToggle = { index ->
               expandedSectionIndex.value = if (expandedSectionIndex.value == index) -1 else index
           }
       )
   }
}

/**
* A stateful wrapper for CollapsibleSection that remembers its expanded state
*/
@Composable
fun StatefulCollapsibleSection(
   title: String,
   icon: ImageVector,
   color: Color,
   initiallyExpanded: Boolean = false,
   rememberStateKey: String? = null,
   progress: Float? = null,
   modifier: Modifier = Modifier,
   content: @Composable () -> Unit
) {
   val stateKey = rememberStateKey ?: "collapsible_section_$title"
   val isExpanded = rememberSaveable(key = stateKey) { mutableStateOf(initiallyExpanded) }
   
   CollapsibleSection(
       title = title,
       icon = icon,
       color = color,
       isExpanded = isExpanded.value,
       onToggle = { isExpanded.value = !isExpanded.value },
       progress = progress,
       modifier = modifier,
       content = content
   )
}

/**
* Example usage of CollapsibleSectionGroup with multiple sections that automatically
* collapses previous sections when a new one is expanded.
*/
@Composable
fun CollapsibleSectionExample() {
   Column(
       modifier = Modifier
           .fillMaxWidth()
           .padding(16.dp),
       verticalArrangement = Arrangement.spacedBy(16.dp)
   ) {
       // Using the group functionality to ensure only one section is expanded at a time
       CollapsibleSectionGroup { isExpanded, onToggle ->
           // First section
           StatefulCollapsibleSection(
               title = "Subject Performance",
               icon = Icons.Rounded.Analytics,
               color = MaterialTheme.colorScheme.primary,
               rememberStateKey = "subject_performance_section",
               progress = 0.65f,
               modifier = Modifier.fillMaxWidth()
           ) {
               // Using staggered animation for content items
               Column(
                   modifier = Modifier.fillMaxWidth(),
                   verticalArrangement = Arrangement.spacedBy(12.dp)
               ) {
                   repeat(3) { index ->
                       StaggeredItem(
                           visible = true,
                           index = index,
                           modifier = Modifier.fillMaxWidth()
                       ) {
                           Row(
                               modifier = Modifier
                                   .fillMaxWidth()
                                   .padding(vertical = 8.dp),
                               horizontalArrangement = Arrangement.SpaceBetween
                           ) {
                               Text(
                                   text = "Subject ${index + 1}",
                                   style = MaterialTheme.typography.bodyLarge,
                                   color = MaterialTheme.colorScheme.onSurface
                               )
                               Text(
                                   text = "${(65 + index * 10)}%",
                                   style = MaterialTheme.typography.bodyLarge.copy(
                                       fontWeight = FontWeight.SemiBold
                                   ),
                                   color = MaterialTheme.colorScheme.primary
                               )
                           }
                       }
                   }
               }
           }
           
           Spacer(modifier = Modifier.height(8.dp))
           
           // Second section
           StatefulCollapsibleSection(
               title = "Learning Methods",
               icon = Icons.Rounded.School,
               color = MaterialTheme.colorScheme.secondary,
               rememberStateKey = "learning_methods_section",
               progress = 0.42f,
               modifier = Modifier.fillMaxWidth()
           ) {
               // Using staggered animation for content items
               Column(
                   modifier = Modifier.fillMaxWidth(),
                   verticalArrangement = Arrangement.spacedBy(12.dp)
               ) {
                   val methods = listOf(
                       "Active Recall Practice",
                       "Spaced Repetition",
                       "Mind Mapping"
                   )
                   
                   methods.forEachIndexed { index, method ->
                       StaggeredItem(
                           visible = true,
                           index = index,
                           modifier = Modifier.fillMaxWidth()
                       ) {
                           Row(
                               modifier = Modifier
                                   .fillMaxWidth()
                                   .padding(vertical = 8.dp),
                               horizontalArrangement = Arrangement.SpaceBetween,
                               verticalAlignment = Alignment.CenterVertically
                           ) {
                               Text(
                                   text = method,
                                   style = MaterialTheme.typography.bodyLarge,
                                   color = MaterialTheme.colorScheme.onSurface
                               )
                               
                               // Different progress for each method
                               LinearProgressIndicator(
                                   progress = { 0.3f + (index * 0.2f) },
                                   modifier = Modifier
                                       .width(100.dp)
                                       .height(4.dp)
                                       .clip(RoundedCornerShape(2.dp)),
                                   color = MaterialTheme.colorScheme.secondary,
                                   trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                               )
                           }
                       }
                   }
               }
           }
       }
   }
}