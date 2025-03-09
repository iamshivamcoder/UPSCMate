package com.example.upscmate.ui.screens.study.pomodoro

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upscmate.ui.components.cards.StatCard
import com.example.upscmate.ui.components.study.pomodoro.FloatingTimerControl
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    viewModel: PomodoroTimerViewModel = viewModel(),
    onDismiss: () -> Unit
) {
    val timerState by viewModel.timerState.collectAsState()
    val context = LocalContext.current
    
    val isMinimized = timerState.isMinimized
    
    // Handle back press
    BackHandler(enabled = timerState.isRunning && !isMinimized) {
        // Minimize instead of dismiss when timer is running
        viewModel.minimizeTimer()
    }

    // State for completion notification
    var showCompletionMessage by remember { mutableStateOf(false) }
    var completionMessage by remember { mutableStateOf<String?>(null) }
    
    // Track when sessions complete
    LaunchedEffect(timerState.pomodorosCompleted) {
        if (timerState.pomodorosCompleted > 0) {
            completionMessage = "Great job! Focus session completed."
            showCompletionMessage = true
            delay(3000)
            showCompletionMessage = false
        }
    }

    if (!isMinimized) {
        Dialog(
            onDismissRequest = { 
                if (timerState.isRunning) {
                    viewModel.minimizeTimer()
                } else {
                    onDismiss()
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .padding(16.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(28.dp),
                        spotColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
                    ),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Close button when timer is not running
                    if (!timerState.isRunning) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = ThemeConfig.AppColors.textSecondary
                                )
                            }
                        }
                    }

                    EnhancedFocusTimer(
                        isRunning = timerState.isRunning,
                        progress = timerState.progress,
                        remainingTime = viewModel.formatTime(timerState.remainingSeconds),
                        isPaused = timerState.isPaused,
                        currentSession = timerState.currentSession,
                        totalSessions = timerState.totalSessions,
                        isBreakTime = timerState.isBreakTime,
                        onStartPause = { 
                            if (!timerState.isRunning) {
                                viewModel.setupWakeLock(context)
                                viewModel.startTimer(timerState.selectedDuration)
                            } else {
                                viewModel.togglePause()
                            }
                        },
                        onStop = { viewModel.stopTimer() }
                    )
                    
                    // Session stats
                    Row(
                        modifier = Modifier
                            .padding(top = 24.dp, bottom = 8.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            value = timerState.pomodorosCompleted.toString(),
                            label = "Completed",
                            icon = Icons.Default.CheckCircle,
                            color = ThemeConfig.AppColors.success,
                            modifier = Modifier.weight(1f)
                        )
                        
                        StatCard(
                            value = (timerState.pomodorosCompleted * timerState.selectedDuration).toString(),
                            label = "Minutes Today",
                            icon = Icons.Default.Timer,
                            color = ThemeConfig.AppColors.focus,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Minimize button when timer is running
                    if (timerState.isRunning) {
                        TextButton(
                            onClick = { viewModel.minimizeTimer() },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.KeyboardArrowDown,
                                contentDescription = "Minimize",
                                tint = ThemeConfig.AppColors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Minimize",
                                color = ThemeConfig.AppColors.textSecondary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Minimized floating timer with notification
        Column(modifier = Modifier.padding(16.dp)) {
            // Show completion message if available
            AnimatedVisibility(visible = showCompletionMessage) {
                Card(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.success.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ThemeConfig.AppColors.success
                        )
                        Text(
                            text = completionMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.success
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { showCompletionMessage = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = ThemeConfig.AppColors.success
                            )
                        }
                    }
                }
            }
            
            // Enhanced floating timer control
            FloatingTimerControl(
                isPaused = timerState.isPaused,
                sessionType = if (timerState.isBreakTime) "Break" else "Focus",
                remainingTime = viewModel.formatTime(timerState.remainingSeconds),
                onToggle = { 
                    if (timerState.isPaused) {
                        viewModel.togglePause() 
                    } else {
                        viewModel.restoreTimer()
                    }
                }
            )
        }
    }
}

@Composable
fun EnhancedFocusTimer(
    isRunning: Boolean,
    progress: Float,
    remainingTime: String,
    isPaused: Boolean,
    currentSession: Int,
    totalSessions: Int,
    isBreakTime: Boolean,
    onStartPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Colors based on timer state
    val timerColor = when {
        isBreakTime -> ThemeConfig.AppColors.success
        progress < 0.2f -> ThemeConfig.AppColors.important
        else -> ThemeConfig.AppColors.focus
    }
    
    // Pulsing animation for running state
    val pulseAnimation = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnimation.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning && !isPaused) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Progress color animation
    val animatedColor by animateColorAsState(
        targetValue = timerColor,
        animationSpec = tween(500),
        label = "color"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Session progress indicators
        Row(
            modifier = Modifier.padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(totalSessions) { index ->
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                index < currentSession -> ThemeConfig.AppColors.success
                                index == currentSession -> animatedColor
                                else -> animatedColor.copy(alpha = 0.2f)
                            }
                        )
                )
            }
        }

        // Timer circle with shimmer effect
        Box(
            modifier = Modifier
                .size(280.dp)
                .scale(scale)
        ) {
            // Background glow effect and shimmer animation
            val shimmerAnimation = rememberInfiniteTransition(label = "shimmer")
            val shimmerAlpha by shimmerAnimation.animateFloat(
                initialValue = 0.6f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "shimmerAlpha"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(timerColor.copy(alpha = 0.05f))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = size.minDimension * 0.1f
                    
                    // Draw background track
                    drawArc(
                        color = timerColor.copy(alpha = 0.1f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round
                        ),
                        size = Size(size.width, size.height)
                    )
                    
                    // Draw progress
                    drawArc(
                        color = timerColor.copy(alpha = shimmerAlpha),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(
                            width = strokeWidth,
                            cap = StrokeCap.Round
                        ),
                        size = Size(size.width, size.height)
                    )
                }
            }

            // Timer display
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = remainingTime,
                    transitionSpec = {
                        (slideInVertically { height -> height } + fadeIn()).togetherWith(
                            slideOutVertically { height -> -height } + fadeOut()
                        )
                    },
                    label = "time"
                ) { time ->
                    Text(
                        text = time,
                        style = MaterialTheme.typography.displayLarge,
                        color = animatedColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedContent(
                    targetState = if (isBreakTime) "Break Time" else "Focus Time",
                    transitionSpec = {
                        (slideInVertically { height -> height } + fadeIn()).togetherWith(
                            slideOutVertically { height -> -height } + fadeOut()
                        )
                    },
                    label = "mode"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        color = animatedColor.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Control buttons with enhanced feedback
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FloatingActionButton(
                onClick = onStartPause,
                containerColor = animatedColor,
                contentColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .padding(8.dp)
                    .size(64.dp)
            ) {
                Icon(
                    imageVector = if (isPaused || !isRunning) 
                        Icons.Default.PlayArrow 
                    else 
                        Icons.Default.Pause,
                    contentDescription = if (isPaused || !isRunning) 
                        "Start timer" 
                    else 
                        "Pause timer",
                    modifier = Modifier.size(32.dp)
                )
            }

            if (isRunning) {
                FloatingActionButton(
                    onClick = onStop,
                    containerColor = ThemeConfig.AppColors.error,
                    contentColor = ThemeConfig.AppColors.onError,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop timer",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}