package com.example.upscmate.ui.screens.practice.mock

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import com.example.upscmate.ui.components.feature.practice.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockTestScreen(
    navController: NavController,
    difficulty: String
) {
    var timeRemaining by remember { mutableStateOf(180) } // 3 hours in minutes
    var currentQuestionIndex by remember { mutableStateOf(1) }
    val totalQuestions = 100

    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "Mock Test (${difficulty.replaceFirstChar { it.uppercase() }})",
                onNavigateUp = { navController.navigateUp() },
                actions = {
                    IconButton(onClick = { /* Show instructions */ }) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Instructions",
                            tint = ThemeConfig.AppColors.practice
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Timer Card
            PracticeCard(
                color = ThemeConfig.AppColors.important
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Time Remaining",
                            style = MaterialTheme.typography.titleMedium,
                            color = ThemeConfig.AppColors.important
                        )
                        TimerDisplay(
                            timeRemaining = timeRemaining
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.important,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Progress Card
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    ProgressDisplay(
                        current = currentQuestionIndex,
                        total = totalQuestions
                    )
                }
            }

            // Question Paper Section
            PracticeCard(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Question $currentQuestionIndex",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    
                    // Question content here
                    Text(
                        text = "Sample question content goes here...",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    
                    // Options
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("A", "B", "C", "D").forEach { option ->
                            QuestionOption(
                                text = "Option $option",
                                selected = false,
                                onSelect = { /* Handle option selection */ }
                            )
                        }
                    }
                }
            }

            // Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { 
                        if (currentQuestionIndex > 1) {
                            currentQuestionIndex--
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = currentQuestionIndex > 1
                ) {
                    Text("Previous")
                }
                Button(
                    onClick = { 
                        if (currentQuestionIndex < totalQuestions) {
                            currentQuestionIndex++
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.practice
                    )
                ) {
                    Text(
                        if (currentQuestionIndex == totalQuestions) 
                            "Submit" 
                        else 
                            "Next"
                    )
                }
            }
        }
    }
}