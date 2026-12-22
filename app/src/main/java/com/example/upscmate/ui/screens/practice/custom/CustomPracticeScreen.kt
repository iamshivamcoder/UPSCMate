package com.example.upscmate.ui.screens.practice.custom

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.practice.PracticeCard
import com.example.upscmate.ui.components.practice.PracticeTopBar
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPracticeScreen(navController: NavController) {
    var selectedTopic by remember { mutableStateOf<String?>(null) }
    var selectedDifficulty by remember { mutableStateOf("medium") }
    var questionsCount by remember { mutableStateOf(10) }

    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "Custom Practice",
                onBackClick = { navController.navigateUp() }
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
            // Topic Selection
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Select Topic",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    // Topic chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("History", "Geography", "Polity", "Economy").forEach { topic ->
                            FilterChip(
                                selected = selectedTopic == topic,
                                onClick = { selectedTopic = topic },
                                label = { Text(topic) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ThemeConfig.AppColors.practice,
                                    selectedLabelColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }
            }

            // Difficulty Selection
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Difficulty Level",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Easy", "Medium", "Hard").forEach { difficulty ->
                            FilterChip(
                                selected = selectedDifficulty.equals(difficulty, ignoreCase = true),
                                onClick = { selectedDifficulty = difficulty.lowercase() },
                                label = { Text(difficulty) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ThemeConfig.AppColors.practice,
                                    selectedLabelColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    }
                }
            }

            // Questions Count
            PracticeCard(
                color = ThemeConfig.AppColors.practice
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Number of Questions",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                    Slider(
                        value = questionsCount.toFloat(),
                        onValueChange = { questionsCount = it.toInt() },
                        valueRange = 5f..50f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.practice,
                            activeTrackColor = ThemeConfig.AppColors.practice,
                            inactiveTrackColor = ThemeConfig.AppColors.practice.copy(alpha = 0.2f)
                        )
                    )
                    Text(
                        "$questionsCount Questions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.practice
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Start Button
            Button(
                onClick = {
                    // Navigate to the registered mock test route with selected difficulty
                    navController.navigate("${Screen.MockTest.route}/$selectedDifficulty")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.practice
                ),
                enabled = selectedTopic != null
            ) {
                Text("Start Practice")
            }
        }
    }
}

