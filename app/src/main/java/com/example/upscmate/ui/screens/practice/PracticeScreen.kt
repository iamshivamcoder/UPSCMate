package com.example.upscmate.ui.screens.practice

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.practice.dialogs.PracticeSettingsDialog
import com.example.upscmate.ui.theme.PsychColors

data class PracticeSettings(
    val defaultDifficulty: String,
    val questionsPerSession: Int,
    val timePerQuestion: Int,
    val showExplanations: Boolean,
    val enableSoundEffects: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(navController: NavController) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showDifficultyDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var settings by remember {
        mutableStateOf(
            PracticeSettings(
                defaultDifficulty = "Medium",
                questionsPerSession = 10,
                timePerQuestion = 2,
                showExplanations = true,
                enableSoundEffects = true
            )
        )
    }

    // Using our psychological colors
    val surfaceColor = PsychColors.getSurfaceColor(0)
    val cardColor = PsychColors.getSurfaceColor(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Practice Zone",
                        color = PsychColors.studyPrimary // Deep blue for focus
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor,
                ),
                navigationIcon = {
                    Box(modifier = Modifier.size(48.dp))
                },
                actions = {
                    // Settings
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            Icons.Default.Settings, 
                            "Settings",
                            tint = PsychColors.studyPrimary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = surfaceColor
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quick Start Section with psychological color emphasis
                Text(
                    text = "Focus Zone",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PsychColors.studyPrimary
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Daily Challenge - Using memory color for time-sensitive tasks
                QuickStartCard(
                    title = "Daily Challenge",
                    description = "Build your daily learning streak",
                    icon = Icons.Default.AutoAwesome,
                    backgroundColor = PsychColors.getSurfaceColor(1),
                    iconTint = PsychColors.memoryHighlight,
                    onClick = { navController.navigate(Screen.DailyChallenge.route) }
                )
                
                // Custom Practice - Using focus color for concentrated learning
                QuickStartCard(
                    title = "Focused Practice",
                    description = "Targeted learning on specific topics",
                    icon = Icons.Default.Edit,
                    backgroundColor = PsychColors.getSurfaceColor(1),
                    iconTint = PsychColors.studyPrimary,
                    onClick = { navController.navigate(Screen.CustomPractice.route) }
                )
                
                // Mock Test - Using analysis color for comprehensive testing
                QuickStartCard(
                    title = "Mock Test",
                    description = "Full-length exam simulation",
                    icon = Icons.Default.Assignment,
                    backgroundColor = PsychColors.getSurfaceColor(1),
                    iconTint = PsychColors.analysisAccent,
                    onClick = { showDifficultyDialog = true }
                )
                
                // Performance - Using motivation color for progress tracking
                QuickStartCard(
                    title = "Progress Tracker",
                    description = "Visualize your improvement",
                    icon = Icons.Default.Analytics,
                    backgroundColor = PsychColors.getSurfaceColor(1),
                    iconTint = PsychColors.motivationalElement,
                    onClick = { navController.navigate(Screen.PerformanceReview.route) }
                )

                // Study Methods Section
                Text(
                    text = "Learning Techniques",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PsychColors.studyPrimary
                    ),
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = cardColor
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudyMethodOption(
                            title = "Active Recall",
                            description = "Strengthen your memory",
                            icon = Icons.Default.Quiz,
                            iconTint = PsychColors.memoryHighlight,
                            onClick = { navController.navigate(Screen.ActiveRecall.route) }
                        )
                        StudyMethodOption(
                            title = "Spaced Repetition",
                            description = "Optimize your learning",
                            icon = Icons.Default.Timer,
                            iconTint = PsychColors.studyPrimary,
                            onClick = { navController.navigate(Screen.SpacedRepetition.route) }
                        )
                        StudyMethodOption(
                            title = "Previous Year Papers",
                            description = "Learn from past questions",
                            icon = Icons.Default.Assignment,
                            iconTint = PsychColors.analysisAccent,
                            onClick = { navController.navigate(Screen.PYQ.route) }
                        )
                    }
                }
            }

            if (showSettingsDialog) {
                PracticeSettingsDialog(
                    onDismiss = { showSettingsDialog = false }
                )
            }
        }

        if (showDifficultyDialog) {
            DifficultySelectionDialog(
                onDifficultySelected = { difficulty ->
                    showDifficultyDialog = false
                    navController.navigate(Screen.MockTest.route + "/$difficulty")
                },
                onDismiss = { showDifficultyDialog = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickStartCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    backgroundColor: Color = PsychColors.getSurfaceColor(1),
    iconTint: Color = PsychColors.studyPrimary
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PsychColors.studyPrimary
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyMethodOption(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    iconTint: Color = PsychColors.studyPrimary
) {
    Surface(
        onClick = onClick,
        color = PsychColors.getSurfaceColor(2),
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = PsychColors.studyPrimary
                    )
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = iconTint
            )
        }
    }
}

@Composable
private fun PracticeSettingsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Practice Settings") },
        text = {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Settings
                IconButton(onClick = { }) {
                    Icon(
                        Icons.Default.Settings, 
                        "Settings",
                        tint = PsychColors.studyPrimary
                    )
                }
            }
        },
        confirmButton = { 
            TextButton(onClick = onDismiss) {
                Text("Save", color = PsychColors.studyPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SettingsDialog(
    initialSettings: PracticeSettings,
    onSettingsChanged: (PracticeSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var settings by remember { mutableStateOf(initialSettings) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Practice Settings") },
        text = {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Default Difficulty
                Column {
                    Text(
                        text = "Default Difficulty",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Easy", "Medium", "Hard").forEach { difficulty ->
                            FilterChip(
                                selected = settings.defaultDifficulty == difficulty,
                                onClick = {
                                    settings = settings.copy(defaultDifficulty = difficulty)
                                },
                                label = { Text(difficulty) }
                            )
                        }
                    }
                }

                // Questions per Session
                Column {
                    Text(
                        text = "Questions per Session",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = settings.questionsPerSession.toFloat(),
                        onValueChange = {
                            settings = settings.copy(questionsPerSession = it.toInt())
                        },
                        valueRange = 5f..30f,
                        steps = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${settings.questionsPerSession} questions",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Time per Question
                Column {
                    Text(
                        text = "Time per Question (minutes)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = settings.timePerQuestion.toFloat(),
                        onValueChange = {
                            settings = settings.copy(timePerQuestion = it.toInt())
                        },
                        valueRange = 1f..5f,
                        steps = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${settings.timePerQuestion} minutes",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Toggles
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Explanations")
                        Switch(
                            checked = settings.showExplanations,
                            onCheckedChange = {
                                settings = settings.copy(showExplanations = it)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Effects")
                        Switch(
                            checked = settings.enableSoundEffects,
                            onCheckedChange = {
                                settings = settings.copy(enableSoundEffects = it)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSettingsChanged(settings)
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DifficultySelectionDialog(
    onDifficultySelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Difficulty") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onDifficultySelected("easy") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Easy")
                }
                Button(
                    onClick = { onDifficultySelected("medium") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Medium")
                }
                Button(
                    onClick = { onDifficultySelected("hard") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Hard")
                }
            }
        },
        confirmButton = { },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun DifficultyButton(
    difficulty: String,
    onSelect: (String) -> Unit
) {
    Button(
        onClick = { onSelect(difficulty) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(difficulty)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PracticeOption(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}