package com.example.upscmate.ui.screens.practice

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.upscmate.ui.screens.shared.ActiveRecallScreen
import com.example.upscmate.ui.screens.shared.RecallMode

@Composable
fun ActiveRecallScreen(navController: NavHostController) {
    ActiveRecallScreen(
        navController = navController,
        mode = RecallMode.PRACTICE
    )
}