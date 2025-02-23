package com.example.upscmate.ui.screens.practice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.*
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.theme.ThemeConfig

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
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)
    val cardColor = ThemeConfig.AppColors.getSurfaceColor(1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Practice Zone",
                        color = ThemeConfig.AppColors.practice,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor,
                ),
                actions = {
                    // Settings
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            Icons.Default.Settings, 
                            "Settings",
                            tint = ThemeConfig.AppColors.practice
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = surfaceColor
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Quick Actions Header
                item {
                    SectionHeader(
                        title = "Quick Actions",
                        color = ThemeConfig.AppColors.practice
                    )
                }

                // Daily Challenge
                item {
                    SectionCard(
                        title = "Daily Challenge",
                        description = "Build your daily learning streak",
                        icon = Icons.Default.EmojiEvents,
                        onClick = { navController.navigate(Screen.DailyChallenge.route) },
                        color = ThemeConfig.AppColors.memory
                    )
                }

                // Focused Practice
                item {
                    SectionCard(
                        title = "Focused Practice",
                        description = "Targeted learning on specific topics",
                        icon = Icons.Default.Edit,
                        onClick = { navController.navigate(Screen.CustomPractice.route) },
                        color = ThemeConfig.AppColors.practice
                    )
                }

                // Mock Test
                item {
                    SectionCard(
                        title = "Mock Test",
                        description = "Full-length exam simulation",
                        icon = Icons.Default.Assignment,
                        onClick = { showDifficultyDialog = true },
                        color = ThemeConfig.AppColors.analysis
                    )
                }

                // Progress Tracker
                item {
                    SectionCard(
                        title = "Progress Tracker",
                        description = "Visualize your improvement",
                        icon = Icons.Default.Analytics,
                        onClick = { navController.navigate(Screen.PerformanceReview.route) },
                        color = ThemeConfig.AppColors.analysis
                    )
                }

                // Learning Methods Header
                item {
                    SectionHeader(
                        title = "Learning Methods",
                        color = ThemeConfig.AppColors.practice,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Learning Methods Section
                item {
                    ThemedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LearningMethodItem(
                                title = "Active Recall",
                                description = "Strengthen your memory",
                                icon = Icons.Default.Psychology,
                                color = ThemeConfig.AppColors.memory,
                                onClick = { navController.navigate(Screen.ActiveRecall.route) }
                            )
                            
                            LearningMethodItem(
                                title = "Spaced Repetition",
                                description = "Optimize your learning",
                                icon = Icons.Default.Timer,
                                color = ThemeConfig.AppColors.focus,
                                onClick = { navController.navigate(Screen.SpacedRepetition.route) }
                            )
                            
                            LearningMethodItem(
                                title = "Previous Year Papers",
                                description = "Learn from past questions",
                                icon = Icons.Default.Assignment,
                                color = ThemeConfig.AppColors.analysis,
                                onClick = { navController.navigate(Screen.PYQ.route) }
                            )
                        }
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

@Composable
private fun LearningMethodItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    ThemedCard(
        modifier = Modifier.fillMaxWidth(),
        color = color.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = color.copy(alpha = 0.7f)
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
        title = { 
            Text(
                "Practice Settings",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.practice
            )
        },
        icon = {
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                tint = ThemeConfig.AppColors.practice
            )
        },
        text = {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Settings content here
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.practice
                )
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
        title = { 
            Text(
                "Select Difficulty",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.practice
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    text = "Easy",
                    onClick = { onDifficultySelected("easy") },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.success
                )
                ActionButton(
                    text = "Medium",
                    onClick = { onDifficultySelected("medium") },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.memory
                )
                ActionButton(
                    text = "Hard",
                    onClick = { onDifficultySelected("hard") },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.important
                )
            }
        },
        confirmButton = { },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.practice
                )
            ) {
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