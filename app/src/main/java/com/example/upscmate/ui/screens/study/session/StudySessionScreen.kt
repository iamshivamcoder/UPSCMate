package com.example.upscmate.ui.screens.study.session

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upscmate.ui.components.common.stats.StatCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.StudySessionViewModel

@Composable
fun StudySessionScreen(
    viewModel: StudySessionViewModel = viewModel(),
    subjectId: Long? = null,
    subjectName: String? = null,
    topicIds: List<Long> = emptyList(),
    topicNames: List<String> = emptyList(),
    onDismiss: () -> Unit
) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    val isMinimized = sessionState.isMinimized
    
    // Handle back press
    BackHandler(enabled = sessionState.isRunning && !isMinimized) {
        // Minimize instead of dismiss when session is running
        viewModel.minimizeSession()
    }

    // Set up wake lock and start session when component mounts
    LaunchedEffect(Unit) {
        viewModel.setupWakeLock(context)
        if (!sessionState.isRunning && subjectName != null) {
            viewModel.startSession(subjectId, subjectName, topicIds, topicNames)
        }
    }

    // Register user interaction whenever the user interacts with the screen
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (sessionState.isRunning && !sessionState.isPaused) {
                    viewModel.registerInteraction()
                }
            }
    ) {
        // State for notes editing
        var showNotesEditor by remember { mutableStateOf(false) }
        
        if (showNotesEditor) {
            NotesEditorDialog(
                initialNotes = sessionState.notes,
                onSave = { notes ->
                    viewModel.updateNotes(notes)
                    showNotesEditor = false
                },
                onDismiss = { showNotesEditor = false }
            )
        }

        if (!isMinimized) {
            Dialog(
                onDismissRequest = { 
                    if (sessionState.isRunning) {
                        viewModel.minimizeSession()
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
                        // Close button when session is not running
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Study Session",
                                style = MaterialTheme.typography.titleLarge,
                                color = ThemeConfig.AppColors.study
                            )
                            
                            if (!sessionState.isRunning) {
                                IconButton(onClick = onDismiss) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = ThemeConfig.AppColors.textSecondary
                                    )
                                }
                            }
                        }

                        // Subject and topic information
                        SessionInfoCard(
                            subjectName = sessionState.currentSubjectName ?: "Study Session",
                            topicNames = sessionState.currentTopicNames,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )

                        // Timer display
                        StudyTimer(
                            elapsedTime = viewModel.formatTime(sessionState.elapsedTimeMs),
                            activityLevel = sessionState.activityLevel,
                            isPaused = sessionState.isPaused,
                            interactionCount = sessionState.interactionCount,
                            onTogglePause = { viewModel.togglePause() },
                            onStop = { viewModel.endSession() }
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Notes button
                        TextButton(
                            onClick = { showNotesEditor = true },
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Notes,
                                contentDescription = "Session Notes",
                                tint = ThemeConfig.AppColors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (sessionState.notes.isEmpty()) "Add Notes" else "Edit Notes",
                                color = ThemeConfig.AppColors.textSecondary
                            )
                        }
                        
                        // Session stats
                        Row(
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatCard(
                                value = viewModel.formatMinutes(sessionState.dailyStudyTimeMs),
                                label = "Today",
                                icon = Icons.Default.Timer,
                                color = ThemeConfig.AppColors.success,
                                modifier = Modifier.weight(1f)
                            )
                            
                            StatCard(
                                value = sessionState.sessionsCompleted.toString(),
                                label = "Sessions",
                                icon = Icons.Default.TouchApp,
                                color = ThemeConfig.AppColors.focus,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Minimize button when timer is running
                        if (sessionState.isRunning) {
                            TextButton(
                                onClick = { viewModel.minimizeSession() },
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
            // Minimized floating study session control
            Column(modifier = Modifier.padding(16.dp)) {                
                // Floating timer control
                FloatingSessionControl(
                    elapsedTime = viewModel.formatTime(sessionState.elapsedTimeMs),
                    isPaused = sessionState.isPaused,
                    subjectName = sessionState.currentSubjectName ?: "Study Session",
                    activityLevel = sessionState.activityLevel,
                    onTogglePause = { viewModel.togglePause() },
                    onRestore = { viewModel.restoreSession() }
                )
            }
        }
    }
}

@Composable
fun SessionInfoCard(
    subjectName: String,
    topicNames: List<String>,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Subject
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Subject,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = subjectName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.study
                )
            }
            
            // Topics
            if (topicNames.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp)
                        .height((topicNames.size * 24).coerceAtMost(100).dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // PERFORMANCE: Omit key if no guaranteed stable unique identifier is available to prevent crash on duplicate strings.
                    items(topicNames.size) { index ->
                        Text(
                            text = "• ${topicNames[index]}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudyTimer(
    elapsedTime: String,
    activityLevel: Float,
    isPaused: Boolean,
    interactionCount: Int,
    onTogglePause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Colors based on activity level
    val timerColor = when {
        activityLevel > 0.8f -> ThemeConfig.AppColors.success
        activityLevel > 0.5f -> ThemeConfig.AppColors.focus
        else -> ThemeConfig.AppColors.important
    }
    
    // Pulsing animation for running state
    val pulseAnimation = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnimation.animateFloat(
        initialValue = 1f,
        targetValue = if (!isPaused) 1.05f else 1f,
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
        // Activity level indicator dots
        Row(
            modifier = Modifier.padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(5) { index ->
                val dotLevel = index * 0.2f + 0.2f
                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (activityLevel >= dotLevel) animatedColor 
                            else animatedColor.copy(alpha = 0.2f)
                        )
                )
            }
        }
        
        // Activity level label
        Text(
            text = when {
                activityLevel > 0.8f -> "High Activity"
                activityLevel > 0.5f -> "Medium Activity"
                else -> "Low Activity"
            },
            style = MaterialTheme.typography.labelMedium,
            color = animatedColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Timer circle with shimmer effect
        Box(
            modifier = Modifier
                .size(250.dp)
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
                    
                    // Draw activity level indicator
                    drawArc(
                        color = timerColor.copy(alpha = shimmerAlpha),
                        startAngle = -90f,
                        sweepAngle = 360f * activityLevel,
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
                    targetState = elapsedTime,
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
                
                Text(
                    text = "Elapsed Time",
                    style = MaterialTheme.typography.titleMedium,
                    color = animatedColor.copy(alpha = 0.7f)
                )
                
                Text(
                    text = "$interactionCount Interactions",
                    style = MaterialTheme.typography.bodySmall,
                    color = animatedColor.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Control buttons
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FloatingActionButton(
                onClick = onTogglePause,
                containerColor = animatedColor,
                contentColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .padding(8.dp)
                    .size(64.dp)
            ) {
                Icon(
                    imageVector = if (isPaused) 
                        Icons.Default.PlayArrow 
                    else 
                        Icons.Default.Pause,
                    contentDescription = if (isPaused) 
                        "Resume session" 
                    else 
                        "Pause session",
                    modifier = Modifier.size(32.dp)
                )
            }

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
                    contentDescription = "Stop session",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun FloatingSessionControl(
    elapsedTime: String,
    isPaused: Boolean,
    subjectName: String,
    activityLevel: Float,
    onTogglePause: () -> Unit,
    onRestore: () -> Unit
) {
    val timerColor = when {
        activityLevel > 0.8f -> ThemeConfig.AppColors.success
        activityLevel > 0.5f -> ThemeConfig.AppColors.focus
        else -> ThemeConfig.AppColors.important
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable { onRestore() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Subject/time info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = subjectName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = elapsedTime,
                    style = MaterialTheme.typography.bodyLarge,
                    color = timerColor,
                    fontWeight = FontWeight.SemiBold
                )
                
                // Activity level indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(5) { index ->
                        val dotLevel = index * 0.2f + 0.2f
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (activityLevel >= dotLevel) timerColor 
                                    else timerColor.copy(alpha = 0.2f)
                                )
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = when {
                            activityLevel > 0.8f -> "High"
                            activityLevel > 0.5f -> "Medium"
                            else -> "Low"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = timerColor
                    )
                }
            }
            
            // Play/pause button
            IconButton(
                onClick = onTogglePause, 
                modifier = Modifier
                    .size(42.dp)
                    .border(1.dp, timerColor, CircleShape)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (isPaused) "Resume" else "Pause",
                    tint = timerColor
                )
            }
        }
    }
}

@Composable
fun NotesEditorDialog(
    initialNotes: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var notes by remember { mutableStateOf(initialNotes) }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Session Notes",
                        style = MaterialTheme.typography.titleLarge,
                        color = ThemeConfig.AppColors.study
                    )
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = ThemeConfig.AppColors.textSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Notes text field
                BasicTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(
                            width = 1.dp,
                            color = ThemeConfig.AppColors.study.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(16.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Save button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    FloatingActionButton(
                        onClick = { onSave(notes) },
                        containerColor = ThemeConfig.AppColors.success,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            Icons.Default.Save,
                            contentDescription = "Save Notes",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}