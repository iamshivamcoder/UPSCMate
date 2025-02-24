package com.example.upscmate.ui.screens.study.revision

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.syllabus.components.SyllabusTopBar

@Composable
fun RevisionTrackerScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "Revision Tracker",
            navController = navController
        )
        
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Revision tracking feature coming soon",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}