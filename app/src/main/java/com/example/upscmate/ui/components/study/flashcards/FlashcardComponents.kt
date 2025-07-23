package com.example.upscmate.ui.components.study.flashcards

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.flashcard.DifficultyFilter
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.data.model.study.flashcard.FlashcardTemplateType
import com.example.upscmate.data.model.study.flashcard.getFlashcardTemplateInfo
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Displays a progress chart for flashcard review sessions
 */
@Composable
fun ReviewProgressChart(
    totalCards: Int,
    reviewedCount: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (totalCards > 0) reviewedCount.toFloat() / totalCards else 0f
    
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val radius = height / 3
        val progressWidth = width * progress
        
        // Background track with rounded corners
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    ThemeConfig.AppColors.study.copy(alpha = 0.15f)
                )
            ),
            start = Offset(radius, height / 2),
            end = Offset(width - radius, height / 2),
            strokeWidth = radius * 2,
            cap = StrokeCap.Round
        )
        
        // Progress bar with gradient
        if (progressWidth > 0) {
            val endX = if (progressWidth >= width - radius) width - radius else progressWidth.coerceAtLeast(radius)
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        ThemeConfig.AppColors.study,
                        ThemeConfig.AppColors.memory
                    )
                ),
                start = Offset(radius, height / 2),
                end = Offset(endX, height / 2),
                strokeWidth = radius * 2,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Filter chips for filtering flashcards by difficulty
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultyFilterChips(
    currentFilter: DifficultyFilter,
    onFilterSelected: (DifficultyFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        FilterChip(
            selected = currentFilter == DifficultyFilter.ALL,
            onClick = { onFilterSelected(DifficultyFilter.ALL) },
            label = { Text("All") },
            leadingIcon = if (currentFilter == DifficultyFilter.ALL) {
                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
            } else null
        )
        
        FilterChip(
            selected = currentFilter == DifficultyFilter.EASY,
            onClick = { onFilterSelected(DifficultyFilter.EASY) },
            label = { Text("Easy") },
            leadingIcon = if (currentFilter == DifficultyFilter.EASY) {
                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
            } else null
        )
        
        FilterChip(
            selected = currentFilter == DifficultyFilter.MEDIUM,
            onClick = { onFilterSelected(DifficultyFilter.MEDIUM) },
            label = { Text("Medium") },
            leadingIcon = if (currentFilter == DifficultyFilter.MEDIUM) {
                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
            } else null
        )
        
        FilterChip(
            selected = currentFilter == DifficultyFilter.HARD,
            onClick = { onFilterSelected(DifficultyFilter.HARD) },
            label = { Text("Hard") },
            leadingIcon = if (currentFilter == DifficultyFilter.HARD) {
                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
            } else null
        )
        
        FilterChip(
            selected = currentFilter == DifficultyFilter.UNREVIEWED,
            onClick = { onFilterSelected(DifficultyFilter.UNREVIEWED) },
            label = { Text("New") },
            leadingIcon = if (currentFilter == DifficultyFilter.UNREVIEWED) {
                { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
            } else null
        )
    }
}

/**
 * A flashcard that supports swipe gestures for marking difficulty
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableFlashCard(
    card: FlashCard,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    modifier: Modifier = Modifier,
    templateType: FlashcardTemplateType = FlashcardTemplateType.DEFAULT
) {
    // Rotation animation
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 300) // Speed up the animation
    )
    
    // Tilt animation (for simulating physical card feel)
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    
    // Horizontal offset for swipe
    var offsetX by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = 120f // Reduced threshold for faster swipe detection
    
    val animatedTiltX by animateFloatAsState(
        targetValue = tiltX,
        animationSpec = spring(
            dampingRatio = 0.75f, // More responsive tilt
            stiffness = 400f
        )
    )
    
    val animatedTiltY by animateFloatAsState(
        targetValue = tiltY,
        animationSpec = spring(
            dampingRatio = 0.75f, // More responsive tilt
            stiffness = 400f
        )
    )
    
    // Horizontal swipe animation
    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(
            dampingRatio = 0.7f, // More responsive swipe
            stiffness = 400f
        ),
        finishedListener = {
            // Reset offset when animation completes
            if (offsetX != 0f) {
                offsetX = 0f
            }
        }
    )
    
    var cardWidth by remember { mutableIntStateOf(0) }
    var cardHeight by remember { mutableIntStateOf(0) }
    
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    
    // Show hint dialog
    val showHintDialog = remember { mutableStateOf(false) }
    
    // Calculate text style based on content length
    val textStyle = when {
        (!isFlipped && card.front.length < 50) || (isFlipped && card.back.length < 50) -> 
            MaterialTheme.typography.headlineSmall // Larger text for short content
        (!isFlipped && card.front.length < 150) || (isFlipped && card.back.length < 150) -> 
            MaterialTheme.typography.titleLarge   // Medium text for medium content
        else -> MaterialTheme.typography.bodyLarge // Smaller text for long content
    }
    
    // Get template properties - parse from string to enum
    val parsedTemplateType = remember(card.templateType) {
        try {
            FlashcardTemplateType.valueOf(card.templateType)
        } catch (e: Exception) {
            templateType // Fallback to provided default
        }
    }
    
    val templateInfo = getFlashcardTemplateInfo(parsedTemplateType)
    
    // Card elevation - increased for more tangible feel
    val cardElevation = if (!isFlipped) 6.dp else 4.dp
    
    Card(
        onClick = onFlip,
        modifier = modifier
            .fillMaxSize()
            .offset(x = animatedOffsetX.dp)
            .graphicsLayer {
                rotationY = rotation
                rotationX = animatedTiltX
                rotationZ = animatedTiltY
                cameraDistance = 16f * density.density
                // Add slightly more pronounced shadow
                shadowElevation = cardElevation.toPx()
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { _ ->
                        // Only allow swipes when card is not flipped (front side)
                        if (isFlipped) return@detectDragGestures
                    },
                    onDragEnd = {
                        if (offsetX > swipeThreshold) {
                            // Right swipe - Easy
                            scope.launch {
                                offsetX = 500f // Animate off screen to the right
                                delay(200) // Reduced delay for faster card transitions
                                onSwipeRight()
                            }
                        } else if (offsetX < -swipeThreshold) {
                            // Left swipe - Hard
                            scope.launch {
                                offsetX = -500f // Animate off screen to the left
                                delay(200) // Reduced delay for faster card transitions
                                onSwipeLeft()
                            }
                        } else {
                            // Reset position
                            offsetX = 0f
                        }
                    },
                    onDragCancel = {
                        offsetX = 0f
                        tiltX = 0f  // Reset tilt immediately
                        tiltY = 0f  // Reset tilt immediately
                    },
                    onDrag = { change, dragAmount ->
                        change.consume() // Consume the gesture to prevent parent scrolling
                        
                        // Only allow horizontal drag when on front side
                        if (!isFlipped) {
                            offsetX += dragAmount.x
                            
                            // Add tilt effect based on drag - enhanced for more natural feel
                            tiltY = (offsetX / 500) * 5f // Slightly increased tilt for more feedback
                            
                            // Clamp max drag distance
                            offsetX = offsetX.coerceIn(-300f, 300f)
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        // Only calculate tilt for press when not dragging
                        if (offsetX == 0f) {
                            // Calculate tilt based on where the card is pressed
                            val centerX = cardWidth / 2
                            val centerY = cardHeight / 2
                            
                            // Calculate tilt (reduced to 1.5 degrees for subtler effect)
                            tiltX = ((offset.y - centerY) / centerY.coerceAtLeast(1)) * 1.5f
                            tiltY = ((offset.x - centerX) / centerX.coerceAtLeast(1)) * -1.5f
                        }
                    },
                    onTap = {
                        // Call onFlip when tapped
                        onFlip()
                    },
                    onLongPress = {
                        // Show hint if available
                        if (!isFlipped && card.hint.isNotBlank()) {
                            showHintDialog.value = true
                        }
                    }
                )
            }
            .onSizeChanged { 
                cardWidth = it.width
                cardHeight = it.height
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(20.dp), // Increased corner radius for a more modern look
        border = BorderStroke(1.dp, templateInfo.borderColor.copy(alpha = 0.3f))
    ) {
        // Template background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = templateInfo.backgroundGradient)
        ) {
            // Template decoration elements if any
            templateInfo.decorationContent()
            
            // Card content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp), // Increased padding for better text spacing
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.9f) // Increased width for better text layout
                        .graphicsLayer {
                            rotationY = if (isFlipped) 180f else 0f
                            alpha = if ((rotation > 90f && !isFlipped) || (rotation < 90f && isFlipped)) 0f else 1f
                        }
                ) {
                    Text(
                        text = if (!isFlipped) card.front else card.back,
                        style = textStyle,
                        textAlign = TextAlign.Center,
                        color = templateInfo.textColor,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    // Only show hint button on front
                    if (!isFlipped && card.hint.isNotBlank()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { showHintDialog.value = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = templateInfo.buttonColor.copy(alpha = 0.2f),
                                contentColor = templateInfo.buttonColor
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Hint",
                                tint = templateInfo.buttonColor
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Show Hint")
                        }
                    }

                    // Add self-explanation prompt when card is flipped
                    if (isFlipped) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Why is this answer correct?",
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            color = templateInfo.accentColor,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Text(
                            text = "Explain this to yourself to improve retention",
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            color = templateInfo.accentColor.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
                        )
                    }
                }
                
                // Improved swipe indicators with subtle animation
                if (!isFlipped) {
                    // Swipe indicator left
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 12.dp)
                            .alpha(if (offsetX < -10f) ((-offsetX) / 300).coerceIn(0f, 0.9f) else 0.1f)
                    ) {
                        Text(
                            text = "Hard",
                            style = MaterialTheme.typography.labelMedium,
                            color = ThemeConfig.AppColors.hard
                        )
                    }
                    
                    // Swipe indicator right
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .alpha(if (offsetX > 10f) (offsetX / 300).coerceIn(0f, 0.9f) else 0.1f)
                    ) {
                        Text(
                            text = "Easy",
                            style = MaterialTheme.typography.labelMedium,
                            color = ThemeConfig.AppColors.easy
                        )
                    }
                }
            }
        }
        
        // Hint dialog - enhanced styling
        if (showHintDialog.value && card.hint.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { showHintDialog.value = false },
                title = { 
                    Text(
                        "Hint", 
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                text = { 
                    Text(
                        card.hint,
                        style = MaterialTheme.typography.bodyMedium
                    ) 
                },
                confirmButton = {
                    TextButton(onClick = { showHintDialog.value = false }) {
                        Text("Got It")
                    }
                }
            )
        }
    }
    
    // Reset tilt when tapping outside the card
    LaunchedEffect(Unit) {
        // Faster auto-reset of tilt
        while (true) {
            delay(200) // Reduced delay for faster response
            tiltX = 0f
            tiltY = 0f
        }
    }
}

/**
 * Card preview for the create card dialog
 */
@Composable
fun AnimatedCardPreview(
    front: String,
    back: String,
    hint: String = "",
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    // Auto-flip animation
    var isFlipped by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400)
    )
    
    // Auto-flip after a delay (unless showing hint)
    LaunchedEffect(front, back, showHint) {
        if (!showHint) {
            while (true) {
                delay(2000) // Wait 2 seconds
                isFlipped = !isFlipped
            }
        }
    }
    
    val density = LocalDensity.current
    
    Card(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 16f * density.density
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.dp, ThemeConfig.AppColors.study.copy(alpha = 0.5f))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (showHint && hint.isNotBlank()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Hint Preview",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = hint,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { showHint = false }) {
                        Text("Back to Preview")
                    }
                }
            } else {
                // Front content
                if (!isFlipped) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (front.isBlank()) "Front side preview" else front,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (front.isBlank()) 
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) 
                            else 
                                ThemeConfig.AppColors.study
                        )
                        
                        if (hint.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { showHint = true }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Preview Hint")
                            }
                        }
                    }
                }
                
                // Back content
                if (isFlipped) {
                    Text(
                        text = if (back.isBlank()) "Back side preview" else back,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (back.isBlank()) 
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) 
                        else 
                            ThemeConfig.AppColors.study
                    )
                }
            }
        }
    }
}

/**
 * Progress chart for deck completion
 */
@Composable
fun DeckProgressChart(
    totalCards: Int,
    easyCounts: Int,
    mediumCounts: Int,
    hardCounts: Int,
    modifier: Modifier = Modifier
) {
    if (totalCards > 0) {
        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height
            val barHeight = height * 0.35f  // Reduced thickness (was 0.6f)
            val cornerRadius = barHeight / 2  // Rounded corners
            
            val easyWidth = if (totalCards > 0) (easyCounts.toFloat() / totalCards) * width else 0f
            val mediumWidth = if (totalCards > 0) (mediumCounts.toFloat() / totalCards) * width else 0f
            val hardWidth = if (totalCards > 0) (hardCounts.toFloat() / totalCards) * width else 0f
            
            // Draw progress bars with rounded corners
            if (easyWidth > 0) {
                // Draw easy cards bar with gradient (green)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ThemeConfig.AppColors.easy,
                            ThemeConfig.AppColors.easy.copy(alpha = 0.9f)
                        )
                    ),
                    topLeft = Offset(0f, (height - barHeight) / 2),
                    size = Size(easyWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                )
            }
            
            if (mediumWidth > 0) {
                // Draw medium cards bar with gradient (yellow/orange)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ThemeConfig.AppColors.medium,
                            ThemeConfig.AppColors.medium.copy(alpha = 0.9f)
                        )
                    ),
                    topLeft = Offset(easyWidth, (height - barHeight) / 2),
                    size = Size(mediumWidth, barHeight),
                    cornerRadius = if (easyWidth <= 0f) 
                        androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                    else
                        androidx.compose.ui.geometry.CornerRadius(0f, 0f)
                )
            }
            
            if (hardWidth > 0) {
                // Draw hard cards bar with gradient (red)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ThemeConfig.AppColors.hard,
                            ThemeConfig.AppColors.hard.copy(alpha = 0.9f)
                        )
                    ),
                    topLeft = Offset(easyWidth + mediumWidth, (height - barHeight) / 2),
                    size = Size(hardWidth, barHeight),
                    cornerRadius = if (easyWidth + mediumWidth <= 0f)
                        androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                    else
                        androidx.compose.ui.geometry.CornerRadius(0f, 0f)
                )
            }
        }
    } else {
        // Draw empty progress indicator
        Canvas(modifier = modifier) {
            val width = size.width
            val height = size.height
            val barHeight = height * 0.35f  // Reduced thickness
            val cornerRadius = barHeight / 2  // Rounded corners
            
            // Draw outline for empty deck with rounded corners
            drawRoundRect(
                color = ThemeConfig.AppColors.study.copy(alpha = 0.3f),
                topLeft = Offset(0f, (height - barHeight) / 2),
                size = Size(width, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius),
                style = Stroke(width = 1.5.dp.toPx())  // Thinner stroke
            )
        }
    }
}

/**
 * An enhanced slider component for selecting flashcard count with better visual feedback.
 * 
 * @param count Current count value
 * @param onCountChange Callback for when count changes
 * @param min Minimum value for the slider
 * @param max Maximum value for the slider
 * @param steps Number of steps between min and max
 * @param modifier Modifier for customizing the component
 */
@Composable
fun EnhancedCountSlider(
    count: Int,
    onCountChange: (Int) -> Unit,
    min: Float = 1f,
    max: Float = 20f,
    steps: Int = 18,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Number of Flashcards: $count",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Text(
                text = when {
                    count < 5 -> "Quick Review"
                    count < 10 -> "Standard Set"
                    count < 15 -> "Comprehensive"
                    else -> "Deep Dive"
                },
                style = MaterialTheme.typography.labelMedium,
                color = ThemeConfig.AppColors.study
            )
        }

        Slider(
            value = count.toFloat(),
            onValueChange = { onCountChange(it.toInt()) },
            valueRange = min..max,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = ThemeConfig.AppColors.study,
                activeTrackColor = ThemeConfig.AppColors.study,
                inactiveTrackColor = ThemeConfig.AppColors.study.copy(alpha = 0.3f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = min.toInt().toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = max.toInt().toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Displays flashcard management information in a visually appealing card
 */
@Composable
fun FlashcardInfoCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.memory
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = color
                )
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * A component that displays the selected deck with appropriate feedback.
 * 
 * @param deckId Currently selected deck ID
 * @param deckName Currently selected deck name
 * @param modifier Modifier for customizing the component
 */
@Composable
fun SelectedDeckInfo(
    deckId: Long?,
    deckName: String?,
    modifier: Modifier = Modifier
) {
    val displayText = if (deckId != null && deckId > 0 && !deckName.isNullOrBlank()) {
        "Selected Deck: $deckName"
    } else {
        "No deck selected"
    }
    
    val textColor = if (deckId != null && deckId > 0) {
        ThemeConfig.AppColors.study
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    }
    
    Text(
        text = displayText,
        style = MaterialTheme.typography.bodyMedium,
        color = textColor,
        modifier = modifier
    )
}

/**
 * A component that displays a loading indicator during flashcard generation.
 * 
 * @param isLoading Whether the component should show loading state
 * @param modifier Modifier for customizing the component
 */
@Composable
fun FlashcardGenerationLoading(
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator(
                color = ThemeConfig.AppColors.study,
                message = "Generating flashcards",
                showBackground = true
            )
        }
    }
}

/**
 * A component for selecting flashcard theme/template from available options
 */
@Composable
fun FlashcardThemeSelector(
    selectedTheme: FlashcardTemplateType,
    onThemeSelected: (FlashcardTemplateType) -> Unit,
    modifier: Modifier = Modifier
) {
    val themes = FlashcardTemplateType.values()
    
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Card Style",
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.study,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            themes.forEach { theme ->
                // Create a small preview card for each theme
                val templateInfo = getFlashcardTemplateInfo(theme)
                val isSelected = theme == selectedTheme
                
                Card(
                    onClick = { onThemeSelected(theme) },
                    modifier = Modifier
                        .size(65.dp)
                        .padding(4.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) 
                            ThemeConfig.AppColors.study 
                        else 
                            templateInfo.borderColor.copy(alpha = 0.3f)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 4.dp else 1.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(templateInfo.backgroundGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        // Simplified decorations
                        Box(modifier = Modifier.fillMaxSize(0.7f)) {
                            templateInfo.decorationContent()
                        }
                        
                        // Theme name
                        Text(
                            text = theme.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = templateInfo.textColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(4.dp)
                        )
                        
                        // Selection indicator
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ThemeConfig.AppColors.study)
                            )
                        }
                    }
                }
            }
        }
        
        // Theme description
        Text(
            text = when (selectedTheme) {
                FlashcardTemplateType.DEFAULT -> "Default: Clean and focused design"
                FlashcardTemplateType.GRADIENT -> "Gradient: Warm engaging colors"
                FlashcardTemplateType.MINIMAL -> "Minimal: Simple and elegant"
                FlashcardTemplateType.CLASSIC -> "Classic: Traditional paper style"
                FlashcardTemplateType.MODERN -> "Modern: Contemporary sleek look"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}