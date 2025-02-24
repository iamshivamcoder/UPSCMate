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
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.screens.syllabus.components.SyllabusTopBar
import com.example.upscmate.ui.screens.syllabus.components.SyllabusCard
import com.example.upscmate.ui.screens.syllabus.components.SyllabusSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminaryScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "Preliminary Exam",
            navController = navController
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SyllabusSection(
                    title = "Core Subjects",
                    content = {
                        PrelimSubjectCard(
                            title = "History",
                            subtitle = "Ancient, Medieval & Modern",
                            onClick = {
                                val route = "syllabus/preliminary/history"
                                navController.navigate(route)
                            }
                        )
                        PrelimSubjectCard(
                            title = "Geography",
                            subtitle = "Physical, Human & Economic",
                            onClick = {
                                val route = "syllabus/preliminary/geography"
                                navController.navigate(route)
                            }
                        )
                        // Add other core subjects...
                    }
                )
            }
            item {
                SyllabusSection(
                    title = "Current Affairs",
                    content = {
                        PrelimSubjectCard(
                            title = "Current Events",
                            subtitle = "National & International",
                            onClick = {
                                val route = "syllabus/preliminary/current_affairs"
                                navController.navigate(route)
                            }
                        )
                        // Add other current affairs sections...
                    }
                )
            }
            items(listOf(
                "Economy" to 0.65f,
                "Polity" to 0.60f,
                "Science & Tech" to 0.55f,
                "Environment" to 0.50f,
                "CSAT" to 0.40f
            )) { (subject, progress) ->
                SubjectCard(
                    title = subject,
                    progress = progress,
                    onClick = {
                        val route = when (subject) {
                            "Economy" -> "syllabus/preliminary/economy"
                            "Polity" -> "syllabus/preliminary/polity"
                            "Science & Tech" -> "syllabus/preliminary/science_tech"
                            "Environment" -> "syllabus/preliminary/environment"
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
private fun PrelimSubjectCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    SyllabusCard(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        progress = null
    )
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