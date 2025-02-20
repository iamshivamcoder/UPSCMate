package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Active Recall Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                ListItem(
                    headlineContent = { Text("Active Recall") },
                    supportingContent = { Text("Practice active recall techniques") },
                    leadingContent = { Icon(Icons.Default.Psychology, "Active Recall") },
                    modifier = Modifier.clickable { navController.navigate(Screen.ActiveRecall.route) }
                )
            }

            // PYQ Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                ListItem(
                    headlineContent = { Text("Previous Year Questions") },
                    supportingContent = { Text("Practice with past exam papers") },
                    leadingContent = { Icon(Icons.Default.History, "PYQ") },
                    modifier = Modifier.clickable { navController.navigate(Screen.PYQ.route) }
                )
            }

            // Quiz Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                ListItem(
                    headlineContent = { Text("Quiz") },
                    supportingContent = { Text("Test your knowledge") },
                    leadingContent = { Icon(Icons.Default.Quiz, "Quiz") },
                    modifier = Modifier.clickable { navController.navigate(Screen.Quiz.route) }
                )
            }

            // Summarizer Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                ListItem(
                    headlineContent = { Text("AI Summarizer") },
                    supportingContent = { Text("Get quick summaries of study material") },
                    leadingContent = { Icon(Icons.Default.Summarize, "Summarizer") },
                    modifier = Modifier.clickable { navController.navigate(Screen.Summarizer.route) }
                )
            }
        }
    }
}