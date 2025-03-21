package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.TextIconButton
import com.example.upscmate.ui.components.common.progress.ProgressOverviewWidget
import com.example.upscmate.ui.components.study.pomodoro.FloatingTimerControl
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroScreen
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
import com.example.upscmate.ui.screens.study.pomodoro.TimerState
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.StudyViewModel

// ... rest of existing code ...

// Removed duplicate import
// Removed line: import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    navController: NavController,
    pomodoroViewModel: PomodoroTimerViewModel = viewModel(),
    studyViewModel: StudyViewModel = hiltViewModel()
) {
    val timerState by pomodoroViewModel.timerState.collectAsState()
    var showTimerDialog by remember { mutableStateOf(false) }

    LaunchedEffect(timerState.isRunning) {
        if (timerState.isRunning) {
            showTimerDialog = true
        }
    }

    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    val containerColor = ThemeConfig.AppColors.getSurfaceColor(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "SHIVAM'S",
                        color = ThemeConfig.AppColors.study,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor
                ),
                actions = {
                    // Enhanced Timer Button
                    IconButton(
                        onClick = { 
                            if (!timerState.isRunning) {
                                showTimerDialog = true
                            }
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (timerState.isRunning) ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                                else Color.Transparent
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = if (timerState.isRunning) ThemeConfig.AppColors.study 
                                  else LocalContentColor.current
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Focus Zone",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = ThemeConfig.AppColors.study
                    )
                }

                item {
                    QuickActionsGrid(
                        navController = navController,
                        onActiveRecallClick = { navController.navigate(Screen.ActiveRecall.route) },
                        onMindMapClick = { navController.navigate(Screen.MindMap.route) },
                        onFlashcardsClick = { navController.navigate(Screen.Flashcards.route) },
                        onSummarizerClick = { navController.navigate(Screen.Summarizer.route) },
                        studyViewModel = studyViewModel
                    )
                }

                // Add progress overview widget
                item {
                    ProgressOverviewWidget(
                        onViewDetailsClick = { navController.navigate("syllabus_progress") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    DueRevisionsCard(
                        onViewAllClick = { navController.navigate(Screen.RevisionTracker.route) },
                        containerColor = containerColor
                    )
                }

                item {
                    StudyGoalsCard(containerColor = containerColor)
                }
            }

            // Timer Dialog
            if (showTimerDialog) {
                PomodoroScreen(
                    viewModel = pomodoroViewModel,
                    onDismiss = { showTimerDialog = false }
                )
            }

            // Floating Timer Control
            if (timerState.isRunning && !showTimerDialog) {
               FloatingTimerControl(
                   isPaused = timerState.isPaused,
                   sessionType = if (timerState.isBreakTime) "Break" else "Focus",
                   remainingTime = pomodoroViewModel.formatTime(timerState.remainingSeconds), 
                   onToggle = { 
                       if (timerState.isPaused) {
                           pomodoroViewModel.togglePause()
                       } else {
                           showTimerDialog = true
                       }
                   },
                   modifier = Modifier
                       .align(Alignment.BottomCenter)
                       .padding(bottom = 16.dp)
               )
            }
        }
    }
}

@Composable
private fun QuickActionsGrid(
    navController: NavController,
    onActiveRecallClick: () -> Unit,
    onMindMapClick: () -> Unit,
    onFlashcardsClick: () -> Unit,
    onSummarizerClick: () -> Unit,
    studyViewModel: StudyViewModel
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LearningToolsRow(
            onActiveRecallClick = onActiveRecallClick,
            onMindMapClick = onMindMapClick,
            studyViewModel = studyViewModel
        )
        
        StudyAidsRow(
            onFlashcardsClick = onFlashcardsClick,
            onSummarizerClick = onSummarizerClick,
            studyViewModel = studyViewModel,
            navController = navController
        )
        
        ResourcesRow(navController = navController, studyViewModel = studyViewModel)
        
        TrackingRow(navController = navController, studyViewModel = studyViewModel)
    }
}

@Composable
private fun LearningToolsRow(
    onActiveRecallClick: () -> Unit,
    onMindMapClick: () -> Unit,
    studyViewModel: StudyViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionCard(
            title = "Active Recall",
            icon = Icons.Default.Psychology,
            onClick = onActiveRecallClick,
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.focus,
            studyViewModel = studyViewModel
        )
        QuickActionCard(
            title = "Mind Map",
            icon = Icons.Default.AccountTree,
            onClick = onMindMapClick,
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.success,
            studyViewModel = studyViewModel
        )
    }
}

@Composable
private fun StudyAidsRow(
    onFlashcardsClick: () -> Unit,
    onSummarizerClick: () -> Unit,
    studyViewModel: StudyViewModel,
    navController: NavController
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionCard(
            title = "Flashcards",
            icon = Icons.Default.Style,
            onClick = onFlashcardsClick,
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.memory,
            studyViewModel = studyViewModel
        )
        QuickActionCard(
            title = "AI Summarizer",
            icon = Icons.Default.Summarize,
            onClick = { navController.navigate(Screen.Summarizer.route) },
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.analysis,
            studyViewModel = studyViewModel
        )
    }
}

@Composable
private fun ResourcesRow(navController: NavController, studyViewModel: StudyViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionCard(
            title = "Resource Bank",
            icon = Icons.AutoMirrored.Filled.LibraryBooks,
            onClick = { navController.navigate(Screen.ResourceBank.route) },
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.study,
            studyViewModel = studyViewModel
        )
        QuickActionCard(
            title = "AI Search",
            icon = Icons.Default.Search,
            onClick = { navController.navigate("ai_search") },
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.memory,
            studyViewModel = studyViewModel
        )
    }
}

@Composable
private fun TrackingRow(navController: NavController, studyViewModel: StudyViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionCard(
            title = "Notes",
            icon = Icons.Default.Description,
            onClick = { navController.navigate(Screen.Notes.route) },
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.study,
            studyViewModel = studyViewModel
        )
        QuickActionCard(
            title = "Study Stats",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            onClick = { navController.navigate(Screen.Stats.route) },
            modifier = Modifier.weight(1f),
            color = ThemeConfig.AppColors.analysis,
            studyViewModel = studyViewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color,
    studyViewModel: StudyViewModel
) {
    Card(
        onClick = {
            onClick()
            // When any study action is completed, mark the current topic as completed
            if (title in listOf("Active Recall", "Mind Map", "Flashcards", "Notes", "AI Summarizer", "Previous Year Papers")) {
                studyViewModel.markCurrentTopicAsCompleted()
            }
        },
        modifier = modifier.height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape)
                    .padding(8.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = color
            )
        }
    }
}

@Composable
private fun DueRevisionsCard(
    onViewAllClick: () -> Unit,
    containerColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            DueRevisionsHeader(
                title = "Due Revisions",
                onViewAllClick = onViewAllClick
            )
            
            RevisionsList()
        }
    }
}

@Composable
private fun DueRevisionsHeader(
    title: String = "Due Revisions",
    onViewAllClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = ThemeConfig.AppColors.important
        )
        TextButton(
            onClick = onViewAllClick,
            colors = ButtonDefaults.textButtonColors(
                contentColor = ThemeConfig.AppColors.important
            )
        ) {
            Text("View All")
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun RevisionsList() {
    val revisions = remember {
        listOf(
            RevisionItem.Data(
                topic = "Indian Polity - Basic Structure",
                lastRevised = "7 days ago",
                progress = 0.3f
            ),
            RevisionItem.Data(
                topic = "Indian Economy - Basics",
                lastRevised = "5 days ago",
                progress = 0.6f
            )
        )
    }
    
    Column {
        revisions.forEach { revision ->
            RevisionItemRow(
                data = revision,
                color = ThemeConfig.AppColors.important
            )
        }
    }
}

private data class RevisionItem(
    val topic: String,
    val lastRevised: String,
    val progress: Float
) {
    data class Data(
        val topic: String,
        val lastRevised: String,
        val progress: Float
    )
}

@Composable
private fun RevisionItemRow(
    data: RevisionItem.Data,
    color: Color
) {
    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = data.topic,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = color
            )
            Text(
                text = data.lastRevised,
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.7f)
            )
        }
        LinearProgressIndicator(
            progress = { data.progress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
private fun StudyGoalsCard(containerColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Study Goals",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ThemeConfig.AppColors.study
                )
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Daily Progress
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.getTextColor(false)
                    )
                    Text(
                        text = "1.5/3 hrs",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = ThemeConfig.AppColors.study
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LinearProgressIndicator(
                    progress = { 0.5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = ThemeConfig.AppColors.study,
                    trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Weekly Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeekDayProgress(
                    day = "M",
                    progress = 0.8f,
                    isToday = false
                )
                WeekDayProgress(
                    day = "T",
                    progress = 0.6f,
                    isToday = false
                )
                WeekDayProgress(
                    day = "W",
                    progress = 1f,
                    isToday = false
                )
                WeekDayProgress(
                    day = "T",
                    progress = 0.4f,
                    isToday = false
                )
                WeekDayProgress(
                    day = "F",
                    progress = 0.5f,
                    isToday = true
                )
                WeekDayProgress(
                    day = "S",
                    progress = 0f,
                    isToday = false
                )
                WeekDayProgress(
                    day = "S",
                    progress = 0f,
                    isToday = false
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Achievement Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        ThemeConfig.AppColors.success.copy(alpha = 0.1f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.success,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "3 Day Streak!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = ThemeConfig.AppColors.success
                    )
                }
                Text(
                    text = "Keep it up!",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.success
                )
            }
        }
    }
}

@Composable
private fun WeekDayProgress(
    day: String,
    progress: Float,
    isToday: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = day,
            style = MaterialTheme.typography.bodySmall,
            color = if (isToday) 
                ThemeConfig.AppColors.study 
            else ThemeConfig.AppColors.getTextColor(false)
        )
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(60.dp)
                .background(
                    ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                    RoundedCornerShape(12.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(progress)
                    .background(
                        if (isToday) ThemeConfig.AppColors.study
                        else ThemeConfig.AppColors.study.copy(alpha = 0.7f),
                        RoundedCornerShape(12.dp)
                    )
            )
        }
    }
}

@Composable
private fun TimerDialog(
    selectedDuration: Int,
    onDurationSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Pomodoro Timer",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = ThemeConfig.AppColors.study
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = ThemeConfig.AppColors.study
                )
            }
        },
        text = {
            PomodoroTimerContent(
                selectedDuration = selectedDuration,
                onDurationSelect = onDurationSelect,
                viewModel = viewModel()
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun PomodoroTimerContent(
    selectedDuration: Int,
    onDurationSelect: (Int) -> Unit,
    viewModel: PomodoroTimerViewModel = viewModel()
) {
    val timerState by viewModel.timerState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(300.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            SessionProgressDots(timerState = timerState)
            
            TimerCircle(timerState = timerState, viewModel = viewModel)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        TimerControls(
            timerState = timerState,
            viewModel = viewModel,
            selectedDuration = selectedDuration,
            onDurationSelect = onDurationSelect
        )
    }
}

@Composable
private fun SessionProgressDots(
    timerState: TimerState
) {
    val sessionColor = if (timerState.isBreakTime) 
        ThemeConfig.AppColors.memory else ThemeConfig.AppColors.study
        
    Canvas(modifier = Modifier.fillMaxSize()) {
        val numberOfDots = timerState.pomoGoal
        val currentSession = timerState.currentSession
        val radius = size.width / 2
        val dotRadius = 8.dp.toPx()
        val angleStep = 360f / numberOfDots
        
        for (i in 0 until numberOfDots) {
            val angle = i * angleStep
            val dotColor = when {
                i < timerState.pomodorosCompleted -> ThemeConfig.AppColors.success
                i == currentSession - 1 -> sessionColor
                else -> sessionColor.copy(alpha = 0.2f)
            }
            
            val x = radius + (radius - dotRadius * 2) * kotlin.math.cos(Math.toRadians(angle.toDouble())).toFloat()
            val y = radius + (radius - dotRadius * 2) * kotlin.math.sin(Math.toRadians(angle.toDouble())).toFloat()
            
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun TimerCircle(
    timerState: TimerState,
    viewModel: PomodoroTimerViewModel
) {
    val sessionColor = if (timerState.isBreakTime) 
        ThemeConfig.AppColors.memory else ThemeConfig.AppColors.study
        
    Box(
        modifier = Modifier
            .size(240.dp)
            .padding(16.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 4.dp,
                color = sessionColor.copy(alpha = 0.2f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { timerState.progress },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 8.dp,
            color = sessionColor
        )
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (timerState.isBreakTime) "Break" else "Focus",
                style = MaterialTheme.typography.titleMedium,
                color = sessionColor
            )
            Text(
                text = viewModel.formatTime(timerState.remainingSeconds),
                style = MaterialTheme.typography.displayLarge,
                color = sessionColor,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = sessionColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${timerState.pomodorosCompleted}/${timerState.pomoGoal}",
                    style = MaterialTheme.typography.labelLarge,
                    color = sessionColor
                )
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (timerState.isBreakTime) "Break" else "Focus",
                        style = MaterialTheme.typography.titleMedium,
                        color = sessionColor
                    )
                    Text(
                        text = viewModel.formatTime(timerState.remainingSeconds),
                        style = MaterialTheme.typography.displayLarge,
                        color = sessionColor,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = sessionColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${timerState.pomodorosCompleted}/${timerState.pomoGoal}",
                            style = MaterialTheme.typography.labelLarge,
                            color = sessionColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerControls(
    timerState: TimerState,
    viewModel: PomodoroTimerViewModel,
    selectedDuration: Int,
    onDurationSelect: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (timerState.isRunning) {
                // Play/Pause button
                FilledIconButton(
                    onClick = { viewModel.togglePause() },
                    modifier = Modifier.size(64.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                        contentColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Icon(
                        imageVector = if (timerState.isPaused) 
                            Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = if (timerState.isPaused) "Resume" else "Pause",
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Stop button
                FilledIconButton(
                    onClick = { viewModel.stopTimer() },
                    modifier = Modifier.size(64.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = ThemeConfig.AppColors.important.copy(alpha = 0.1f),
                        contentColor = ThemeConfig.AppColors.important
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        modifier = Modifier.size(32.dp)
                    )
                }
            } else {
                // Duration options
                val durations = listOf(25, 45, 60)
                durations.forEach { duration ->
                    FilledTonalButton(
                        onClick = { onDurationSelect(duration) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (duration == selectedDuration)
                                ThemeConfig.AppColors.study
                            else ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                            contentColor = if (duration == selectedDuration)
                                Color.White
                            else ThemeConfig.AppColors.study
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "$duration min",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        
        if (!timerState.isRunning && timerState.pomodorosCompleted > 0) {
            TextIconButton(
                text = "Reset Progress",
                icon = Icons.Default.Refresh,
                onClick = { viewModel.resetProgress() },
                modifier = Modifier.padding(top = 16.dp),
                color = ThemeConfig.AppColors.important,
                isOutlined = true
            )
        }
    }
}