package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.SecondaryButton
import com.example.upscmate.ui.components.common.layout.ListItemWithAction
import com.example.upscmate.ui.components.common.layout.SectionHeader
import com.example.upscmate.ui.components.practice.PracticeTopBar
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.ui.viewmodel.profile.PreferencesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPreferencesScreen(
    navController: NavController,
    viewModel: PreferencesViewModel = hiltViewModel()
) {
    // UI state
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showExamTargetDialog by remember { mutableStateOf(false) }
    var showOptionalSubjectDialog by remember { mutableStateOf(false) }
    var showStudyGoalsDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Get current preferences from ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Display error if present
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            errorMessage = error
            showErrorDialog = true
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "My Preferences",
                onBackClick = { navController.navigateUp() },
                contentColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.focus
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp) // Extra padding for bottom navigation
        ) {
            item {
                SectionHeader(
                    title = "App Preferences", 
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        // Theme Preference
                        ListItemWithAction(
                            title = "Theme",
                            subtitle = when (uiState.theme) {
                                ThemeType.LIGHT -> "Light Theme"
                                ThemeType.DARK -> "Dark Theme"
                                ThemeType.SYSTEM -> "System Default"
                            },
                            leadingIcon = Icons.Outlined.DarkMode,
                            iconTint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.focus,
                            onClick = { showThemeDialog = true },
                            trailingContent = {
                                Icon(
                                    Icons.Outlined.DarkMode, 
                                    contentDescription = null,
                                    tint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.focus
                                )
                            }
                        )

                        // Language Preference
                        ListItemWithAction(
                            title = "Language",
                            subtitle = uiState.language,
                            leadingIcon = Icons.Outlined.Language,
                            iconTint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.creativity,
                            onClick = { showLanguageDialog = true },
                            trailingContent = {
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.creativity
                                )
                            }
                        )

                        // Eye Comfort Mode
                        ListItemWithAction(
                            title = "Eye Comfort",
                            subtitle = if (uiState.isEyeComfortMode) "Enabled" else "Disabled",
                            leadingIcon = Icons.Outlined.RemoveRedEye,
                            iconTint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.success,
                            onClick = { viewModel.setEyeComfortMode(!uiState.isEyeComfortMode) },
                            trailingContent = {
                                Switch(
                                    checked = uiState.isEyeComfortMode,
                                    onCheckedChange = { viewModel.setEyeComfortMode(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.success,
                                        checkedTrackColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.success.copy(alpha = 0.5f),
                                        uncheckedThumbColor = Color.Gray,
                                        uncheckedTrackColor = Color.Gray.copy(alpha = 0.3f)
                                    )
                                )
                            }
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "UPSC Preferences", 
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        // Exam Target
                        ListItemWithAction(
                            title = "Exam Target",
                            subtitle = uiState.examTarget,
                            leadingIcon = Icons.AutoMirrored.Outlined.Assignment,
                            iconTint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.analysis,
                            onClick = { showExamTargetDialog = true },
                            trailingContent = {
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.analysis
                                )
                            }
                        )

                        // Optional Subject
                        ListItemWithAction(
                            title = "Optional Subject",
                            subtitle = uiState.optionalSubject,
                            leadingIcon = Icons.Outlined.School,
                            iconTint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.study,
                            onClick = { showOptionalSubjectDialog = true },
                            trailingContent = {
                                Text(
                                    text = "Select",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.study
                                )
                            }
                        )

                        // Study Goals
                        ListItemWithAction(
                            title = "Study Goals",
                            subtitle = "Daily study targets and reminders",
                            leadingIcon = Icons.Outlined.Grade,
                            iconTint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.important,
                            onClick = { showStudyGoalsDialog = true },
                            trailingContent = {
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Open",
                                    tint = com.example.upscmate.ui.theme.ThemeConfig.AppColors.important
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    // Theme Dialog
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

    // Language Dialog
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            onDismiss = { showLanguageDialog = false },
            currentLanguage = uiState.language,
            onLanguageSelected = { 
                viewModel.setLanguage(it)
                showLanguageDialog = false
            }
        )
    }

    // Exam Target Dialog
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

    // Optional Subject Dialog
    if (showOptionalSubjectDialog) {
        OptionalSubjectSelectionDialog(
            onDismiss = { showOptionalSubjectDialog = false },
            currentSubject = uiState.optionalSubject,
            onSubjectSelected = { 
                viewModel.setOptionalSubject(it)
                showOptionalSubjectDialog = false
            }
        )
    }

    // Study Goals Dialog
    if (showStudyGoalsDialog) {
        StudyGoalsDialog(
            onDismiss = { showStudyGoalsDialog = false },
            onStudyGoalsSelected = { dailyGoal, weeklyGoal -> 
                viewModel.updateStudyGoals(dailyGoal, weeklyGoal)
                showStudyGoalsDialog = false
            }
        )
    }

    // Error Dialog
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { 
                Text(
                    "Error",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.important
                )
            },
            text = { 
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                SecondaryButton(
                    text = "OK",
                    onClick = { showErrorDialog = false },
                    color = ThemeConfig.AppColors.focus
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large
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
                color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.focus
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ThemeOption(
                    title = "Light Theme",
                    selected = currentTheme == ThemeType.LIGHT,
                    onClick = { onThemeSelected(ThemeType.LIGHT) }
                )
                ThemeOption(
                    title = "Dark Theme",
                    selected = currentTheme == ThemeType.DARK,
                    onClick = { onThemeSelected(ThemeType.DARK) }
                )
                ThemeOption(
                    title = "System Default",
                    selected = currentTheme == ThemeType.SYSTEM,
                    onClick = { onThemeSelected(ThemeType.SYSTEM) }
                )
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
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.focus,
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
private fun LanguageSelectionDialog(
    onDismiss: () -> Unit,
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit
) {
    val languages = listOf("English", "Hindi", "Tamil", "Telugu", "Bengali", "Marathi")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Select Language",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.creativity
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                languages.forEach { language ->
                    LanguageOption(
                        title = language,
                        selected = currentLanguage == language,
                        onClick = { onLanguageSelected(language) }
                    )
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                color = ThemeConfig.AppColors.creativity
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large
    )
}

@Composable
private fun LanguageOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.creativity,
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
    val examTargets = listOf(
        "UPSC CSE 2024", 
        "UPSC CSE 2025", 
        "UPSC CSE 2026", 
        "UPSC ESE 2024", 
        "UPSC ESE 2025"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Select Exam Target",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.analysis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                examTargets.forEach { target ->
                    ExamTargetOption(
                        title = target,
                        selected = currentTarget == target,
                        onClick = { onTargetSelected(target) }
                    )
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
private fun ExamTargetOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.analysis,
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
private fun OptionalSubjectSelectionDialog(
    onDismiss: () -> Unit,
    currentSubject: String,
    onSubjectSelected: (String) -> Unit
) {
    val optionalSubjects = listOf(
        "Not Selected",
        "Agriculture",
        "Animal Husbandry & Veterinary Science",
        "Anthropology",
        "Botany",
        "Chemistry",
        "Civil Engineering",
        "Commerce & Accountancy",
        "Economics",
        "Electrical Engineering",
        "Geography",
        "Geology",
        "History",
        "Law",
        "Management",
        "Mathematics",
        "Mechanical Engineering",
        "Medical Science",
        "Philosophy",
        "Physics",
        "Political Science & IR",
        "Psychology",
        "Public Administration",
        "Sociology",
        "Statistics",
        "Zoology"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Select Optional Subject",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.study
            )
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 350.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(optionalSubjects.size) { index ->
                        val subject = optionalSubjects[index]
                        OptionalSubjectOption(
                            title = subject,
                            selected = currentSubject == subject,
                            onClick = { onSubjectSelected(subject) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = "Cancel",
                onClick = onDismiss,
                color = ThemeConfig.AppColors.study
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large
    )
}

@Composable
private fun OptionalSubjectOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = com.example.upscmate.ui.theme.ThemeConfig.AppColors.study,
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
private fun StudyGoalsDialog(
    onDismiss: () -> Unit,
    onStudyGoalsSelected: (Int, Int) -> Unit
) {
    var dailyGoalMinutes by remember { mutableStateOf(120) } // Default 2 hours
    var weeklyGoalHours by remember { mutableStateOf(14) }   // Default 14 hours/week

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                "Study Goals",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = com.example.upscmate.ui.theme.ThemeConfig.AppColors.important
            )
        },
        text = { 
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Set your daily and weekly study targets",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                // Daily Goal Slider
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Daily Study Goal: ${formatStudyGoal(dailyGoalMinutes)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ThemeConfig.AppColors.important
                    )
                    
                    Slider(
                        value = dailyGoalMinutes.toFloat(),
                        onValueChange = { dailyGoalMinutes = it.toInt() },
                        valueRange = 30f..480f, // 30 minutes to 8 hours
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.important,
                            activeTrackColor = ThemeConfig.AppColors.important,
                            inactiveTrackColor = ThemeConfig.AppColors.important.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                // Weekly Goal Slider
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Weekly Study Goal: $weeklyGoalHours hours",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ThemeConfig.AppColors.important
                    )
                    
                    Slider(
                        value = weeklyGoalHours.toFloat(),
                        onValueChange = { weeklyGoalHours = it.toInt() },
                        valueRange = 7f..56f, // 7 hours to 56 hours
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.important,
                            activeTrackColor = ThemeConfig.AppColors.important,
                            inactiveTrackColor = ThemeConfig.AppColors.important.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = "Save",
                onClick = { 
                    onStudyGoalsSelected(dailyGoalMinutes, weeklyGoalHours)
                    onDismiss()
                },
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
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        "$hours hours ${remainingMinutes} minutes"
    } else {
        "$remainingMinutes minutes"
    }
}