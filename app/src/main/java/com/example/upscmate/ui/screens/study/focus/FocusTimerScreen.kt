package com.example.upscmate.ui.screens.study.focus

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.FocusTimerViewModel

@Composable
fun FocusTimerScreen(
    onDismiss: () -> Unit,
    viewModel: FocusTimerViewModel = hiltViewModel()
) {
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hasNotificationPermission = remember { mutableStateOf(true) }
    
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission.value = isGranted
    }
    
    // Check for notification permission on Android 13+ (API 33+)
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionStatus = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            hasNotificationPermission.value = permissionStatus == android.content.pm.PackageManager.PERMISSION_GRANTED
            
            if (!hasNotificationPermission.value) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Automatically bind to service when screen is shown
    LaunchedEffect(Unit) {
        viewModel.bindService()
    }
    
    // Setup dialog
    Dialog(onDismissRequest = {
        // Allow dismissing the dialog even if timer is running
        // This lets users minimize the timer and continue using the app
        onDismiss()
    }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .animateContentSize(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            if (!timerState.isRunning) {
                TimerSetupContent(
                    onStartTimer = { duration, topic, subject, goal ->
                        viewModel.startFocusTimer(duration, topic, subject, goal)
                    },
                    onDismiss = onDismiss
                )
            } else {
                TimerActiveContent(
                    timerState = timerState,
                    onPause = { viewModel.pauseTimer() },
                    onResume = { viewModel.resumeTimer() },
                    onStop = {
                        viewModel.stopTimer()
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun TimerSetupContent(
    onStartTimer: (durationMinutes: Int, topic: String, subject: String, goal: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDuration by remember { mutableIntStateOf(25) }
    var topic by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var isSubjectDropdownExpanded by remember { mutableStateOf(false) }
    
    val subjects = listOf(
        "History",
        "Geography",
        "Polity",
        "Economics",
        "Environment",
        "Science & Technology",
        "International Relations",
        "Art & Culture",
        "Ethics",
        "Current Affairs",
        "Optional: Public Administration",
        "Optional: Sociology",
        "Optional: Philosophy",
        "Optional: Psychology",
        "Optional: Geography",
        "Optional: Mathematics",
        "Optional: Physics",
        "Optional: Chemistry",
        "Others"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Focus Timer",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.study
        )
        
        Text(
            text = "Start a distraction-free focus session to track your study progress",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Duration selection
        Text(
            text = "Session Duration",
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.study
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TimerDurationOption(
                duration = 25,
                isSelected = selectedDuration == 25,
                onClick = { selectedDuration = 25 }
            )
            TimerDurationOption(
                duration = 45,
                isSelected = selectedDuration == 45,
                onClick = { selectedDuration = 45 }
            )
            TimerDurationOption(
                duration = 60,
                isSelected = selectedDuration == 60,
                onClick = { selectedDuration = 60 }
            )
            TimerDurationOption(
                duration = 90,
                isSelected = selectedDuration == 90,
                onClick = { selectedDuration = 90 }
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Subject dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = subject,
                onValueChange = { /* Read-only */ },
                label = { Text("Subject") },
                singleLine = true,
                readOnly = true,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select subject",
                        tint = ThemeConfig.AppColors.study
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isSubjectDropdownExpanded = true },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThemeConfig.AppColors.study,
                    focusedLabelColor = ThemeConfig.AppColors.study,
                    cursorColor = ThemeConfig.AppColors.study
                )
            )
            
            DropdownMenu(
                expanded = isSubjectDropdownExpanded,
                onDismissRequest = { isSubjectDropdownExpanded = false },
                modifier = Modifier.fillMaxWidth(0.9f) // Make dropdown slightly narrower than the text field
            ) {
                subjects.forEach { subjectOption ->
                    DropdownMenuItem(
                        text = { Text(subjectOption) },
                        onClick = {
                            subject = subjectOption
                            isSubjectDropdownExpanded = false
                        }
                    )
                }
            }
        }
        
        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            label = { Text("Topic") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ThemeConfig.AppColors.study,
                focusedLabelColor = ThemeConfig.AppColors.study,
                cursorColor = ThemeConfig.AppColors.study
            )
        )
        
        OutlinedTextField(
            value = goal,
            onValueChange = { goal = it },
            label = { Text("Session Goal (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ThemeConfig.AppColors.study,
                focusedLabelColor = ThemeConfig.AppColors.study,
                cursorColor = ThemeConfig.AppColors.study
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            
            Button(
                onClick = { onStartTimer(selectedDuration, topic, subject, goal) },
                modifier = Modifier.weight(1f),
                enabled = subject.isNotBlank() || topic.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Start Focus")
            }
        }
        
        if (subject.isBlank() && topic.isBlank()) {
            Text(
                text = "Enter a study topic to enable the button",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.alpha(0.7f)
            )
        }
    }
}

@Composable
private fun TimerDurationOption(
    duration: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        ThemeConfig.AppColors.study
    } else {
        ThemeConfig.AppColors.study.copy(alpha = 0.1f)
    }
    
    val textColor = if (isSelected) {
        Color.White
    } else {
        ThemeConfig.AppColors.study
    }
    
    Surface(
        onClick = onClick,
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.size(64.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$duration",
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "min",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun TimerActiveContent(
    timerState: com.example.upscmate.ui.viewmodel.study.FocusTimerState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    // Format remaining time
    val formattedTime = remember(timerState.remainingTimeSeconds) {
        val minutes = timerState.remainingTimeSeconds / 60
        val seconds = timerState.remainingTimeSeconds % 60
        String.format("%02d:%02d", minutes, seconds)
    }
    
    // Animate progress
    val animatedProgress by animateFloatAsState(
        targetValue = timerState.progress,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "progress"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (timerState.isPaused) "Focus Timer Paused" else "Focus Timer",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.study
        )
        
        if (timerState.studySubject.isNotBlank() || timerState.studyTopic.isNotBlank()) {
            val topicText = buildString {
                if (timerState.studySubject.isNotBlank()) {
                    append(timerState.studySubject)
                }
                if (timerState.studyTopic.isNotBlank()) {
                    if (isNotEmpty()) append(": ")
                    append(timerState.studyTopic)
                }
            }
            
            Text(
                text = topicText,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Timer display with progress indicator
        Box(
            modifier = Modifier
                .size(220.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Progress background
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f),
                strokeWidth = 12.dp
            )
            
            // Actual progress
            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxSize(),
                color = ThemeConfig.AppColors.study,
                strokeWidth = 12.dp
            )
            
            // Timer text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.study
                )
                
                Text(
                    text = "Remaining",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        // Stats row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FocusStatItem(
                icon = Icons.Default.Timer,
                value = "${timerState.elapsedTimeSeconds / 60}",
                label = "Minutes"
            )

            VerticalDivider(
                modifier = Modifier
                    .height(36.dp)
                    .align(Alignment.CenterVertically),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
            )
            
            FocusStatItem(
                icon = Icons.Default.SwapHoriz,
                value = "${timerState.appSwitches}",
                label = "App Switches"
            )

            VerticalDivider(
                modifier = Modifier
                    .height(36.dp)
                    .align(Alignment.CenterVertically),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
            )
            
            FocusStatItem(
                icon = Icons.Default.NotificationsOff,
                value = "${timerState.focusBreaks}",
                label = "Interruptions"
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Pause/resume button
            FilledTonalIconButton(
                onClick = { if (timerState.isPaused) onResume() else onPause() },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    contentColor = ThemeConfig.AppColors.study
                ),
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = if (timerState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (timerState.isPaused) "Resume" else "Pause",
                    modifier = Modifier.size(32.dp)
                )
            }
            
            // Stop button
            OutlinedIconButton(
                onClick = {
                    // Show confirmation dialog
                    onStop()
                },
                colors = IconButtonDefaults.outlinedIconButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = "Stop",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        if (timerState.studyGoal.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Goal: ${timerState.studyGoal}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun FocusStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ThemeConfig.AppColors.study.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.study
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}