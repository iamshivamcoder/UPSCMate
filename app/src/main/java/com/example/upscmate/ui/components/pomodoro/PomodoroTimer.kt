package com.example.upscmate.ui.components.pomodoro

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.*
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upscmate.ui.theme.ThemeConfig
import kotlin.math.absoluteValue

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun PomodoroDialog(
    onDismiss: () -> Unit,
    viewModel: PomodoroTimerViewModel = viewModel()
) {
    val timerState by viewModel.timerState.collectAsState()
    val context = LocalContext.current

    // Colors for different timer states using ThemeConfig
    val focusColor = ThemeConfig.AppColors.focus       // Blue for focus
    val shortBreakColor = ThemeConfig.AppColors.success  // Green for short breaks
    val longBreakColor = ThemeConfig.AppColors.creativity   // Purple for long breaks
    val urgentColor = ThemeConfig.AppColors.important      // Red for urgent (last 20% of time)

    // Color animation
    val targetColor = when {
        timerState.isBreakTime -> if (timerState.pomodorosCompleted % 4 == 0) longBreakColor else shortBreakColor
        timerState.progress < 0.2f -> urgentColor
        else -> focusColor
    }
    
    val color by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(500),
        label = "color"
    )

    Dialog(
        onDismissRequest = { 
            if (!timerState.isRunning) onDismiss() 
        },
        properties = DialogProperties(
            dismissOnBackPress = !timerState.isRunning,
            dismissOnClickOutside = !timerState.isRunning,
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
                    spotColor = color.copy(alpha = 0.1f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Session Type with animation
                AnimatedContent(
                    targetState = if (timerState.isBreakTime) "Break Time" else "Focus Time",
                    transitionSpec = {
                        slideInVertically { height -> height } + fadeIn() togetherWith
                        slideOutVertically { height -> -height } + fadeOut()
                    },
                    label = "sessionType"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleLarge,
                        color = color
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Timer Circle with pulsing animation
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Pulsing background when timer is running
                    if (timerState.isRunning && !timerState.isPaused) {
                        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.05f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scale"
                        )
                        
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .scale(scale)
                                .background(
                                    color.copy(alpha = 0.05f),
                                    CircleShape
                                )
                        )
                    }

                    CircularTimer(
                        progress = timerState.progress,
                        color = color,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Animated time display
                        AnimatedContent(
                            targetState = viewModel.formatTime(timerState.remainingSeconds),
                            transitionSpec = {
                                slideInVertically { height -> height } + fadeIn() togetherWith
                                slideOutVertically { height -> -height } + fadeOut()
                            },
                            label = "time"
                        ) { time ->
                            Text(
                                text = time,
                                style = MaterialTheme.typography.displayLarge,
                                color = color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Text(
                            text = "Session ${timerState.currentSession + 1}/${timerState.totalSessions}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = color.copy(alpha = 0.7f)
                        )
                        
                        // Display streak if exists
                        if (timerState.streak > 0) {
                            Text(
                                text = "🔥 ${timerState.streak} streak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = color.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Timer Controls with enhanced visuals
                if (timerState.isRunning) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FloatingActionButton(
                            onClick = { viewModel.togglePause() },
                            containerColor = color,
                            contentColor = Color.White
                        ) {
                            Icon(
                                imageVector = if (timerState.isPaused) 
                                    Icons.Default.PlayArrow 
                                else 
                                    Icons.Default.Pause,
                                contentDescription = if (timerState.isPaused) 
                                    "Resume timer" 
                                else 
                                    "Pause timer"
                            )
                        }

                        FloatingActionButton(
                            onClick = { viewModel.stopTimer() },
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop timer"
                            )
                        }
                    }
                } else {
                    // Duration Selection with enhanced buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(25, 45, 60).forEach { duration ->
                            ElevatedButton(
                                onClick = { 
                                    viewModel.startTimer(duration)
                                    provideHapticFeedback(context)
                                },
                                modifier = Modifier.width(80.dp),
                                colors = ButtonDefaults.elevatedButtonColors(
                                    containerColor = if (duration == timerState.selectedDuration)
                                        color
                                    else 
                                        MaterialTheme.colorScheme.surface,
                                    contentColor = if (duration == timerState.selectedDuration)
                                        Color.White
                                    else
                                        color
                                ),
                                elevation = ButtonDefaults.elevatedButtonElevation(
                                    defaultElevation = if (duration == timerState.selectedDuration) 
                                        8.dp 
                                    else 
                                        2.dp
                                )
                            ) {
                                Text(
                                    text = "${duration}min",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (duration == timerState.selectedDuration) 
                                        FontWeight.Bold 
                                    else 
                                        FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Sound toggle with animation
                IconButton(
                    onClick = { viewModel.toggleSound() },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    AnimatedContent(
                        targetState = timerState.soundEnabled,
                        transitionSpec = {
                            scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut()
                        },
                        label = "sound"
                    ) { enabled ->
                        Icon(
                            imageVector = if (enabled) 
                                Icons.AutoMirrored.Filled.VolumeUp
                            else 
                                Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (enabled) "Mute sound" else "Enable sound",
                            tint = color
                        )
                    }
                }

                // Reset progress button (only show if there's progress to reset)
                if (timerState.pomodorosCompleted > 0 || timerState.currentSession > 0) {
                    TextButton(
                        onClick = { viewModel.resetProgress() },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Progress",
                            tint = color.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reset Progress",
                            color = color.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CircularTimer(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.1f
        drawArc(
            color = color.copy(alpha = 0.1f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = size
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = size
        )
    }
}

@SuppressWarnings("deprecation")
fun provideHapticFeedback(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            val vibrator = vibratorManager.defaultVibrator
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                context.getSystemService(Vibrator::class.java)
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(50)
            }
        }
    } catch (e: Exception) {
        // Silently handle permission issues or device compatibility
    }
}

@Composable
fun SoundToggleButton(
    soundEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggle,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (soundEnabled) 
                Icons.AutoMirrored.Filled.VolumeUp
            else 
                Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
            tint = ThemeConfig.AppColors.study
        )
    }
}

@Composable
private fun PomodoroTimer(
    progress: Float,
    currentSession: Int,
    totalSessions: Int,
    isBreakTime: Boolean,
    isPaused: Boolean,
    remainingTime: String,
    soundEnabled: Boolean,
    onStartPause: () -> Unit,
    onSessionSwitch: (Boolean) -> Unit,
    onSoundToggle: () -> Unit,
    onDurationSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val swipeOffset = remember { mutableStateOf(0f) }
    val swipeThreshold = with(LocalDensity.current) { 100.dp.toPx() }
    val boxSize = LocalConfiguration.current.run { 
        minOf(screenWidthDp, screenHeightDp).dp * 0.8f 
    }
    
    val titleSize = with(LocalDensity.current) { (boxSize * 0.08f).toSp() }
    val timerSize = with(LocalDensity.current) { (boxSize * 0.15f).toSp() }
    val bodySize = with(LocalDensity.current) { (boxSize * 0.05f).toSp() }
    val labelSize = with(LocalDensity.current) { (boxSize * 0.04f).toSp() }
    
    // Colors based on psychological states
    val sessionColor = if (isBreakTime) 
        ThemeConfig.AppColors.calm    // Calming blue for breaks
    else 
        ThemeConfig.AppColors.focus   // Deep focus color
    
    // Progress color transitions from urgency (red) to accomplishment (green)
    val progressColor = remember(progress) {
        lerp(
            start = ThemeConfig.AppColors.needs_improvement,  // Soft red for urgency
            stop = ThemeConfig.AppColors.excellent,   // Calm green for progress
            fraction = progress
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Session progress indicators
        Row(
            modifier = Modifier
                .padding(bottom = boxSize * 0.08f)
                .alpha(0.7f),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(totalSessions) { index ->
                Canvas(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(boxSize * 0.03f)
                ) {
                    drawCircle(
                        color = when {
                            index < currentSession -> ThemeConfig.AppColors.success
                            index == currentSession -> sessionColor
                            else -> sessionColor.copy(alpha = 0.2f)
                        }
                    )
                }
            }
        }

        // Timer circle
        Box(
            modifier = Modifier
                .size(boxSize)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (swipeOffset.value.absoluteValue > swipeThreshold) {
                                onSessionSwitch(swipeOffset.value > 0)
                            }
                            swipeOffset.value = 0f
                        },
                        onDragCancel = { swipeOffset.value = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            swipeOffset.value += dragAmount
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Background circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = minOf(size.width, size.height) / 2
                val strokeWidth = radius * 0.1f
                val center = Offset(size.width / 2, size.height / 2)
                
                drawCircle(
                    color = sessionColor.copy(alpha = 0.1f),
                    radius = radius - strokeWidth / 2,
                    center = center,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                
                val sweep = 360f * progress
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = Size(radius * 2, radius * 2),
                    topLeft = Offset(
                        (size.width - radius * 2) / 2,
                        (size.height - radius * 2) / 2
                    )
                )
            }

            // Timer display
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(boxSize * 0.1f)
            ) {
                Text(
                    text = if (isBreakTime) "Break" else "Focus",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = titleSize
                    ),
                    color = sessionColor
                )
                Text(
                    text = remainingTime,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = timerSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = sessionColor
                )
                Text(
                    text = "Session ${currentSession + 1}/$totalSessions",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = bodySize
                    ),
                    color = sessionColor.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(boxSize * 0.08f))

        // Duration presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(25, 50, 90).forEach { duration ->
                OutlinedButton(
                    onClick = { onDurationSelect(duration) },
                    modifier = Modifier
                        .size(boxSize * 0.2f)
                        .padding(boxSize * 0.02f),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = sessionColor
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = SolidColor(sessionColor.copy(alpha = 0.5f))
                    )
                ) {
                    Text(
                        text = "${duration}m",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = labelSize
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(boxSize * 0.06f))

        // Main action button
        Box(
            modifier = Modifier.size(boxSize * 0.25f),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onStartPause,
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(4.dp, CircleShape)
                    .background(sessionColor, CircleShape)
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (isPaused) "Start" else "Pause",
                    tint = Color.White,
                    modifier = Modifier.size(boxSize * 0.12f)
                )
            }
        }

        // Sound toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = boxSize * 0.06f),
            horizontalArrangement = Arrangement.Center
        ) {
            SoundToggleButton(
                soundEnabled = soundEnabled,
                onToggle = onSoundToggle,
                modifier = Modifier.size(boxSize * 0.15f)
            )
        }

        // Swipe hint
        AnimatedVisibility(
            visible = swipeOffset.value != 0f,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                text = if (swipeOffset.value > 0) "→ Switch to Break" else "Switch to Focus ←",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = labelSize
                ),
                color = sessionColor.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = boxSize * 0.02f)
            )
        }
    }
}