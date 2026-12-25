package com.example.upscmate.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.buttons.SecondaryButton
import com.example.upscmate.ui.components.common.layout.ListItemWithAction
import com.example.upscmate.ui.components.common.layout.SectionHeader
import com.example.upscmate.ui.components.common.navigation.StandardTopBar
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.ui.viewmodel.profile.PreferencesViewModel
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPreferencesScreen(
    navController: NavController,
    viewModel: PreferencesViewModel = hiltViewModel()
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showExamTargetDialog by remember { mutableStateOf(false) }
    var showStudyGoalsDialog by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { visible = true }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "My Preferences",
                onBackClick = { navController.navigateUp() },
                contentColor = ThemeConfig.AppColors.focus
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = ThemeConfig.AppColors.focus
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 })
                ) {
                    Column {
                        SectionHeader(
                            title = "App Preferences",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                        ) {
                            ListItemWithAction(
                                title = "Theme",
                                subtitle = when (uiState.theme) {
                                    ThemeType.LIGHT -> "Light Theme"
                                    ThemeType.DARK -> "Dark Theme"
                                    ThemeType.SYSTEM -> "System Default"
                                },
                                leadingIcon = Icons.Outlined.DarkMode,
                                iconTint = ThemeConfig.AppColors.focus,
                                onClick = { showThemeDialog = true },
                                trailingContent = {
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = "Select theme",
                                        tint = ThemeConfig.AppColors.focus
                                    )
                                }
                            )
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
                ) {
                    Column {
                        SectionHeader(
                            title = "UPSC Preferences",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                ListItemWithAction(
                                    title = "Exam Target",
                                    subtitle = uiState.examTarget,
                                    leadingIcon = Icons.AutoMirrored.Outlined.Assignment,
                                    iconTint = ThemeConfig.AppColors.analysis,
                                    onClick = { showExamTargetDialog = true },
                                    trailingContent = {
                                        Text(
                                            text = "Change",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ThemeConfig.AppColors.analysis
                                        )
                                    }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                ListItemWithAction(
                                    title = "Study Goals",
                                    subtitle = "${formatStudyGoalCompact(uiState.dailyGoalMinutes)} daily • ${uiState.weeklyGoalHours}h weekly",
                                    leadingIcon = Icons.Outlined.Grade,
                                    iconTint = ThemeConfig.AppColors.important,
                                    onClick = { showStudyGoalsDialog = true },
                                    trailingContent = {
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = "Edit study goals",
                                            tint = ThemeConfig.AppColors.important
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            onDismiss = { showThemeDialog = false },
            currentTheme = uiState.theme,
            onThemeSelected = {
                viewModel.setTheme(it)
                showThemeDialog = false
            }
        )
    }

    if (showExamTargetDialog) {
        ExamTargetSelectionDialog(
            onDismiss = { showExamTargetDialog = false },
            currentTarget = uiState.examTarget,
            onTargetSelected = {
                viewModel.setExamTarget(it)
                showExamTargetDialog = false
            }
        )
    }

    if (showStudyGoalsDialog) {
        StudyGoalsDialog(
            initialDailyMinutes = uiState.dailyGoalMinutes,
            initialWeeklyHours = uiState.weeklyGoalHours,
            onDismiss = { showStudyGoalsDialog = false },
            onStudyGoalsSelected = { dailyGoal, weeklyGoal ->
                viewModel.updateStudyGoals(dailyGoal, weeklyGoal)
                showStudyGoalsDialog = false
            }
        )
    }
}

@Composable
private fun ThemeSelectionDialog(
    onDismiss: () -> Unit,
    currentTheme: ThemeType,
    onThemeSelected: (ThemeType) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Choose Theme",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = ThemeConfig.AppColors.focus
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ThemeOption("Light Theme", currentTheme == ThemeType.LIGHT) { onThemeSelected(ThemeType.LIGHT) }
                ThemeOption("Dark Theme", currentTheme == ThemeType.DARK) { onThemeSelected(ThemeType.DARK) }
                ThemeOption("System Default", currentTheme == ThemeType.SYSTEM) { onThemeSelected(ThemeType.SYSTEM) }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                color = ThemeConfig.AppColors.focus
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large
    )
}

@Composable
private fun ThemeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = ThemeConfig.AppColors.focus,
                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ExamTargetSelectionDialog(
    onDismiss: () -> Unit,
    currentTarget: String,
    onTargetSelected: (String) -> Unit
) {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val examTargets = listOf(
        "UPSC CSE $currentYear",
        "UPSC CSE ${currentYear + 1}",
        "UPSC CSE ${currentYear + 2}",
        "UPSC ESE $currentYear",
        "UPSC ESE ${currentYear + 1}"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Select Exam Target",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = ThemeConfig.AppColors.analysis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                examTargets.forEach { target ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTargetSelected(target) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(
                            selected = currentTarget == target,
                            onClick = { onTargetSelected(target) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = ThemeConfig.AppColors.analysis,
                                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            text = target,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                color = ThemeConfig.AppColors.analysis
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large
    )
}

@Composable
private fun StudyGoalsDialog(
    initialDailyMinutes: Int,
    initialWeeklyHours: Int,
    onDismiss: () -> Unit,
    onStudyGoalsSelected: (Int, Int) -> Unit
) {
    var dailyGoalMinutes by remember(initialDailyMinutes) {
        mutableIntStateOf(initialDailyMinutes.coerceIn(30, 480))
    }
    var weeklyGoalHours by remember(initialWeeklyHours) {
        mutableIntStateOf(initialWeeklyHours.coerceIn(7, 56))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Study Goals",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = ThemeConfig.AppColors.important
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Set your daily and weekly study targets",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Daily Study Goal: ${formatStudyGoal(dailyGoalMinutes)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ThemeConfig.AppColors.important
                    )
                    Slider(
                        value = dailyGoalMinutes.toFloat(),
                        onValueChange = { dailyGoalMinutes = ((it / 30f).roundToInt() * 30).coerceIn(30, 480) },
                        valueRange = 30f..480f,
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.important,
                            activeTrackColor = ThemeConfig.AppColors.important,
                            inactiveTrackColor = ThemeConfig.AppColors.important.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val hrLabel = if (weeklyGoalHours == 1) "hour" else "hours"
                    Text(
                        text = "Weekly Study Goal: $weeklyGoalHours $hrLabel",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ThemeConfig.AppColors.important
                    )
                    Slider(
                        value = weeklyGoalHours.toFloat(),
                        onValueChange = { weeklyGoalHours = it.roundToInt().coerceIn(7, 56) },
                        valueRange = 7f..56f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.important,
                            activeTrackColor = ThemeConfig.AppColors.important,
                            inactiveTrackColor = ThemeConfig.AppColors.important.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = "Save",
                onClick = { onStudyGoalsSelected(dailyGoalMinutes, weeklyGoalHours) },
                color = ThemeConfig.AppColors.important
            )
        },
        dismissButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                color = ThemeConfig.AppColors.focus
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large
    )
}

private fun formatStudyGoal(minutes: Int): String {
    val hours = minutes / 60
    val remaining = minutes % 60
    val hourPart = when (hours) {
        0 -> null
        1 -> "1 hour"
        else -> "$hours hours"
    }
    val minPart = when (remaining) {
        0 -> null
        1 -> "1 minute"
        else -> "$remaining minutes"
    }
    return listOfNotNull(hourPart, minPart).joinToString(" ").ifEmpty { "0 minutes" }
}

private fun formatStudyGoalCompact(minutes: Int): String {
    val hours = minutes / 60
    val remaining = minutes % 60
    return when {
        hours > 0 && remaining > 0 -> "${hours}h ${remaining}m"
        hours > 0 -> "${hours}h"
        else -> "${remaining}m"
    }
}