package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminaryScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Preliminary") },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
            actions = {
                IconButton(onClick = { /* AI Help */ }) {
                    Icon(Icons.Default.AutoAwesome, "AI Help")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(
                "History" to 0.80f,
                "Geography" to 0.70f,
                "Economy" to 0.65f,
                "Polity" to 0.60f,
                "Science & Tech" to 0.55f,
                "Environment" to 0.50f,
                "Current Affairs" to 0.45f,
                "CSAT" to 0.40f
            )) { (subject, progress) ->
                SubjectCard(
                    title = subject,
                    progress = progress,
                    onClick = {
                        val route = when (subject) {
                            "History" -> "syllabus/preliminary/history"
                            "Geography" -> "syllabus/preliminary/geography"
                            "Economy" -> "syllabus/preliminary/economy"
                            "Polity" -> "syllabus/preliminary/polity"
                            "Science & Tech" -> "syllabus/preliminary/science_tech"
                            "Environment" -> "syllabus/preliminary/environment"
                            "Current Affairs" -> "syllabus/preliminary/current_affairs"
                            else -> "syllabus/preliminary/csat"
                        }
                        navController.navigate(route)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectCard(
    title: String,
    progress: Float,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}