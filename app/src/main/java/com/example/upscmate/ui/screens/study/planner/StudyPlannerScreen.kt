package com.example.upscmate.ui.screens.study.planner

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.upscmate.ui.components.feature.practice.PracticeTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerScreen(navController: NavController) {
    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "Study Planner",
                onNavigateUp = { navController.navigateUp() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // TODO: Implement Study Planner screen
            Text(
                text = "Study Planner Screen - Coming Soon",
                style = MaterialTheme.typography.titleMedium,
                color = ThemeConfig.AppColors.study
            )
        }
    }
}