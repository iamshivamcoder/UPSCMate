package com.example.upscmate.ui.components.study.mindmap

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.launch

/**
 * Enhanced zoom and pan functionality for MindMap components
 */
@Composable
fun MindMapInteractionArea(
    modifier: Modifier = Modifier,
    minScale: Float = 0.5f,
    maxScale: Float = 2.5f,
    initialScale: Float = 1f,
    content: @Composable () -> Unit
) {
    // Store the current zoom level and position
    val coroutineScope = rememberCoroutineScope()
    val scale = remember { Animatable(initialScale) }
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    
    // For handling momentum-based panning
    var velocityTracker by remember { mutableStateOf(Offset.Zero) }
    var lastPointerPosition by remember { mutableStateOf(Offset.Zero) }
    var lastDragTimeMillis by remember { mutableLongStateOf(0L) }

    // For double-tap detection
    var doubleTapDetected by remember { mutableStateOf(false) }
    var lastTapTimeMillis by remember { mutableLongStateOf(0L) }
    
    // Keep track of content size for limiting pan boundaries
    var contentSize by remember { mutableStateOf(IntSize(0, 0)) }
    val density = LocalDensity.current
    val maxOffset = remember(contentSize, scale.value) {
        val scaledWidth = contentSize.width * (scale.value - 1) / 2
        val scaledHeight = contentSize.height * (scale.value - 1) / 2
        Offset(scaledWidth, scaledHeight)
    }

    // Handle double-tap reset
    LaunchedEffect(doubleTapDetected) {
        if (doubleTapDetected) {
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                offset.animateTo(
                    targetValue = Offset.Zero,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            doubleTapDetected = false
        }
    }
    
    // Add momentum effect
    LaunchedEffect(velocityTracker) {
        if (velocityTracker != Offset.Zero) {
            val decay = 0.95f // Decay factor for natural slowing down
            var currentVelocity = velocityTracker
            
            // Limit iterations for performance
            var iterations = 0
            val maxIterations = 30
            
            while (currentVelocity.getDistance() > 2f && iterations < maxIterations) {
                val newOffset = offset.value + currentVelocity * 0.02f
                
                // Check bounds to prevent overscrolling
                val boundedOffset = Offset(
                    x = newOffset.x.coerceIn(-maxOffset.x, maxOffset.x),
                    y = newOffset.y.coerceIn(-maxOffset.y, maxOffset.y)
                )
                
                offset.snapTo(boundedOffset)
                currentVelocity *= decay
                iterations++
                
                if (boundedOffset != newOffset) {
                    // Hit the boundary, stop momentum
                    break
                }
            }
            
            velocityTracker = Offset.Zero
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(scale.value) {
                detectTransformGestures(
                    onGesture = { centroid, pan, gestureZoom, _ ->
                        val now = System.currentTimeMillis()
                        
                        // Handle tap detection for double-tap zoom reset
                        if (pan.getDistance() < 5f && gestureZoom == 1f) {
                            if (now - lastTapTimeMillis < 300) {
                                doubleTapDetected = true
                            }
                            lastTapTimeMillis = now
                        }
                        
                        // Calculate velocity for momentum effect
                        if (now - lastDragTimeMillis > 10) {
                            velocityTracker = (pan * 10f) / (now - lastDragTimeMillis).coerceAtLeast(1).toFloat()
                            lastDragTimeMillis = now
                        }
                        lastPointerPosition = centroid
                        
                        coroutineScope.launch {
                            // Apply zoom with smooth animation and constraints
                            val targetScale = (scale.value * gestureZoom).coerceIn(minScale, maxScale)
                            scale.snapTo(targetScale)
                            
                            // Calculate adjusted pan with scaling factor
                            val adjustedPan = pan / scale.value
                            val newOffset = offset.value + adjustedPan
                            
                            // Limit panning to keep content within view
                            val boundedOffset = Offset(
                                x = newOffset.x.coerceIn(-maxOffset.x, maxOffset.x),
                                y = newOffset.y.coerceIn(-maxOffset.y, maxOffset.y)
                            )
                            
                            // Apply the pan with animation
                            offset.snapTo(boundedOffset)
                        }
                    }
                )
            }
    ) {
        // Zoom controls
        ZoomControls(
            currentZoom = scale.value,
            onZoomIn = {
                coroutineScope.launch {
                    val newScale = (scale.value + 0.25f).coerceAtMost(maxScale)
                    scale.animateTo(
                        targetValue = newScale,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            },
            onZoomOut = {
                coroutineScope.launch {
                    val newScale = (scale.value - 0.25f).coerceAtLeast(minScale)
                    scale.animateTo(
                        targetValue = newScale,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            },
            onReset = {
                coroutineScope.launch {
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
                coroutineScope.launch {
                    offset.animateTo(
                        targetValue = Offset.Zero,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
        
        // Content with zoom and pan applied
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value,
                    translationX = offset.value.x,
                    translationY = offset.value.y,
                )
                .onGloballyPositioned { coordinates ->
                    contentSize = coordinates.size
                }
        ) {
            content()
        }
    }
}

/**
 * Enhanced zoom controls with better UI and animations
 */
@Composable
fun ZoomControls(
    currentZoom: Float,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onReset: () -> Unit = {},
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Zoom in button
        SmallFloatingActionButton(
            onClick = onZoomIn,
            containerColor = ThemeConfig.AppColors.study.copy(alpha = 0.9f),
            modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, CircleShape)
        ) {
            Icon(
                Icons.Default.AddCircle,
                contentDescription = "Zoom In",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        
        // Zoom out button
        SmallFloatingActionButton(
            onClick = onZoomOut,
            containerColor = ThemeConfig.AppColors.study.copy(alpha = 0.9f),
            modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, CircleShape)
        ) {
            Icon(
                Icons.Default.Remove,
                contentDescription = "Zoom Out",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        
        // Reset zoom button
        SmallFloatingActionButton(
            onClick = onReset,
            containerColor = ThemeConfig.AppColors.study.copy(alpha = 0.9f),
            modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, CircleShape)
        ) {
            Icon(
                Icons.Default.Home,
                contentDescription = "Reset View",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        
        // Zoom level indicator
        Card(
            colors = CardDefaults.cardColors(
                containerColor = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .shadow(2.dp, RoundedCornerShape(12.dp))
        ) {
            Text(
                text = "${(currentZoom * 100).toInt()}%",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}