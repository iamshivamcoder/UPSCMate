package com.example.upscmate.screens.study

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.shared.ActiveRecallScreen
import com.example.upscmate.ui.screens.shared.RecallMode

@Composable
fun ActiveRecallScreen(navController: NavController) {
    ActiveRecallScreen(
        navController = navController,
        mode = RecallMode.STUDY
    )
}