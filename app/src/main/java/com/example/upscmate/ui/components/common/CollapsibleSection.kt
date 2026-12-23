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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
 * @param onToggle Callback invoked when the expand/collapse arrow is clicked
 * @param onHeaderClick Callback invoked when the header is clicked (optional)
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
    onHeaderClick: (() -> Unit)? = null,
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
            .clickable(onClick = { onHeaderClick?.invoke() ?: onToggle() })  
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
                        val safeProgress = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { safeProgress },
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
                        .background(color.copy(alpha = 0.12f))
                        .clickable { onToggle() },  // Make only the arrow clickable for expand/collapse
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
