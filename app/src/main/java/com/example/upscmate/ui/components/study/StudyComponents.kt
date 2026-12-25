package com.example.upscmate.ui.components.study

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.ui.components.common.buttons.TextIconButton
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
import com.example.upscmate.ui.screens.study.pomodoro.TimerState
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.StudyViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun QuickActionsGrid(
    navController: NavController,
    onActiveRecallClick: () -> Unit,
    onMindMapClick: () -> Unit,
    onFlashcardsClick: () -> Unit,
    // onSummarizerClick: () -> Unit, // Unused parameter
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
            // onSummarizerClick = onSummarizerClick, // Unused parameter
            studyViewModel = studyViewModel,
            navController = navController
        )

        ResourcesRow(navController = navController, studyViewModel = studyViewModel)
    }
}

@Composable
fun LearningToolsRow(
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
fun StudyAidsRow(
    onFlashcardsClick: () -> Unit,
    // onSummarizerClick: () -> Unit, // Unused parameter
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
fun ResourcesRow(navController: NavController, studyViewModel: StudyViewModel) {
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
fun QuickActionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color,
    studyViewModel: StudyViewModel
) {
    Card(
        onClick = onClick,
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
fun DueRevisionsCard(
    onViewAllClick: () -> Unit,
    containerColor: Color,
    revisions: List<com.example.upscmate.domain.model.study.RevisionSchedule> = emptyList(),
    onRevisionClick: (Long) -> Unit = {}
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

            RevisionsList(revisions = revisions, onRevisionClick = onRevisionClick)
        }
    }
}

@Composable
fun DueRevisionsHeader(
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
fun RevisionsList(
    revisions: List<com.example.upscmate.domain.model.study.RevisionSchedule> = emptyList(),
    onRevisionClick: (Long) -> Unit = {}
) {
    if (revisions.isEmpty()) {
        Text(
            text = "All caught up! No revisions due right now.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        return
    }

    val now = remember { System.currentTimeMillis() }
    Column {
        revisions.forEach { revision ->
            val daysAgo = ((now - revision.lastRevisedDate.time) / (1000L * 60 * 60 * 24)).coerceAtLeast(0L)
            val label = when (daysAgo) {
                0L -> "Today"
                1L -> "1 day ago"
                else -> "$daysAgo days ago"
            }
            RevisionItemRow(
                data = RevisionItem.Data(
                    topic = revision.topicName,
                    lastRevised = label,
                    progress = revision.confidence.coerceIn(0f, 1f)
                ),
                color = ThemeConfig.AppColors.important,
                onClick = { onRevisionClick(revision.topicId) }
            )
        }
    }
}

data class RevisionItem(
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
fun RevisionItemRow(
    data: RevisionItem.Data,
    color: Color,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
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
                color = color,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(8.dp))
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
fun StudyGoalsCard(
    containerColor: Color,
    studyStatsResult: Result<StudyPatternStats>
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
        val stats = (studyStatsResult as? Result.Success)?.data
        val todayHours = stats?.let {
            com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel.durationToHours(it.totalFocusTime)
        }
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
                        text = todayHours?.let { "${it.format(1)}/3 hrs" } ?: "-/- hrs",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = ThemeConfig.AppColors.study
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { todayHours?.let { it / 3f }?.coerceIn(0f, 1f) ?: 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = ThemeConfig.AppColors.study,
                    trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Weekly Stats (placeholder, real weekly data can be wired similarly)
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
                        text = stats?.let { "${it.streakDays} Day Streak!" } ?: "- Day Streak!",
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

fun Float.format(digits: Int) = "%.${digits}f".format(this)

@Composable
fun PomodoroTimerContent(
    selectedDuration: Int,
    onDurationSelect: (Int) -> Unit,
    viewModel: PomodoroTimerViewModel = viewModel()
) {
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()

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
fun SessionProgressDots(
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
fun TimerCircle(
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
fun TimerControls(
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

@Composable
fun WeekDayProgress(
    day: String,
    progress: Float,
    isToday: Boolean
) {
    val color = when {
        isToday -> ThemeConfig.AppColors.study
        progress >= 0.7f -> ThemeConfig.AppColors.success
        progress >= 0.4f -> ThemeConfig.AppColors.warning
        else -> ThemeConfig.AppColors.important
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day,
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress }, // Used lambda syntax for progress
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.3f)
        )
    }
}
