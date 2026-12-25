package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.study.DueRevisionsCard
import com.example.upscmate.ui.components.study.QuickActionsGrid
import com.example.upscmate.ui.components.study.StudyGoalsCard
import com.example.upscmate.ui.components.study.pomodoro.FloatingTimerControl
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroScreen
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.StudyViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    navController: NavController,
    pomodoroViewModel: PomodoroTimerViewModel = viewModel(),
    studyViewModel: StudyViewModel = hiltViewModel()
) {
    val timerState by pomodoroViewModel.timerState.collectAsStateWithLifecycle()
    val dueRevisions by studyViewModel.dueRevisions.collectAsStateWithLifecycle()
    var showTimerDialog by remember { mutableStateOf(false) }

    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    val containerColor = ThemeConfig.AppColors.getSurfaceColor(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Study Hub",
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
                    // Focus Timer Button
                    IconButton(
                        onClick = { navController.navigate(Screen.FocusTimer.route) },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clip(CircleShape)
                            .background(ThemeConfig.AppColors.focus.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatListNumbered,
                            contentDescription = "Focus Timer",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                    
                    // Enhanced Timer Button
                    IconButton(
                        onClick = { showTimerDialog = true },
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
                        // onSummarizerClick = { navController.navigate(Screen.Summarizer.route) }, // Unused parameter
                        studyViewModel = studyViewModel
                    )
                }

                item {
                    DueRevisionsCard(
                        onViewAllClick = { navController.navigate(Screen.RevisionTracker.route) },
                        containerColor = containerColor,
                        revisions = dueRevisions,
                        onRevisionClick = { topicId ->
                            navController.navigate("topic_detail/$topicId")
                        }
                    )
                }

                item {
                    val studyStatsResult by studyViewModel.studyStats.collectAsStateWithLifecycle()
                    StudyGoalsCard(
                        containerColor = containerColor,
                        studyStatsResult = studyStatsResult
                    )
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
