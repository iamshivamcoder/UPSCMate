package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminaryScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    // Collect state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()
    
    // Initialize syllabus data if needed
    LaunchedEffect(Unit) {
        if (uiState.topics.isEmpty() && !uiState.isLoading) {
            viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "Preliminary Exam",
            navController = navController
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator(color = ThemeConfig.AppColors.study)
            }
        } else if (!uiState.error.isNullOrEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text(
                    text = "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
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
                            // Real data from database
                            val historySubject = uiState.topics.find { it.topic.name == "History" }
                            PrelimSubjectCard(
                                title = "History",
                                subtitle = "Ancient, Medieval & Modern",
                                progress = historySubject?.prelimsProgress ?: 0f,
                                onClick = {
                                    val route = "syllabus/preliminary/history"
                                    navController.navigate(route)
                                }
                            )
                            
                            val geographySubject = uiState.topics.find { it.topic.name == "Geography" }
                            PrelimSubjectCard(
                                title = "Geography",
                                subtitle = "Physical, Human & Economic",
                                progress = geographySubject?.prelimsProgress ?: 0f,
                                onClick = {
                                    val route = "syllabus/preliminary/geography"
                                    navController.navigate(route)
                                }
                            )
                        }
                    )
                }
                item {
                    SyllabusSection(
                        title = "Current Affairs",
                        content = {
                            val currentAffairsSubject = uiState.topics.find { 
                                it.topic.name.contains("Current Affairs", ignoreCase = true) 
                            }
                            PrelimSubjectCard(
                                title = "Current Events",
                                subtitle = "National & International",
                                progress = currentAffairsSubject?.prelimsProgress ?: 0f,
                                onClick = {
                                    val route = "syllabus/preliminary/current_affairs"
                                    navController.navigate(route)
                                }
                            )
                        }
                    )
                }
                
                // Generate items for remaining subjects from database
                val subjectsList = listOf(
                    "Economy" to "syllabus/preliminary/economy",
                    "Polity" to "syllabus/preliminary/polity",
                    "Science & Tech" to "syllabus/preliminary/science_tech",
                    "Environment" to "syllabus/preliminary/environment",
                    "CSAT" to "syllabus/preliminary/csat"
                )
                
                items(subjectsList) { (subject, route) ->
                    val subjectData = uiState.topics.find { 
                        it.topic.name.contains(subject, ignoreCase = true) 
                    }
                    val progress = subjectData?.prelimsProgress ?: 0f
                    
                    SubjectCard(
                        title = subject,
                        progress = progress,
                        onClick = {
                            navController.navigate(route)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrelimSubjectCard(
    title: String,
    subtitle: String,
    progress: Float = 0f,
    onClick: () -> Unit
) {
    val subjectColor = when (title) {
        "History" -> ThemeConfig.AppColors.history
        "Geography" -> ThemeConfig.AppColors.geography
        "Current Events" -> ThemeConfig.AppColors.current_affairs
        else -> ThemeConfig.AppColors.study
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.1f)
        )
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = subjectColor
                )
                
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = subjectColor
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = subjectColor.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = subjectColor,
                trackColor = subjectColor.copy(alpha = 0.1f)
            )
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
    val subjectColor = when (title) {
        "Economy" -> ThemeConfig.AppColors.economy
        "Polity" -> ThemeConfig.AppColors.polity
        "Science & Tech" -> ThemeConfig.AppColors.science
        "Environment" -> ThemeConfig.AppColors.environment
        else -> ThemeConfig.AppColors.study
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.1f)
        )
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = subjectColor
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = subjectColor
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = subjectColor,
                trackColor = subjectColor.copy(alpha = 0.1f)
            )
        }
    }
}