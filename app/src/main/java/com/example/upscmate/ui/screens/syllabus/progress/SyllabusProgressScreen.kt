package com.example.upscmate.ui.screens.syllabus.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.KeyMetricsCard
import com.example.upscmate.ui.components.syllabus.PieChart
import com.example.upscmate.ui.components.syllabus.RecommendationsCard
import com.example.upscmate.ui.components.syllabus.SubjectProgressCard
import com.example.upscmate.ui.components.syllabus.WeeklyStudyCard
import com.example.upscmate.ui.components.syllabus.Metric
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.ProgressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusProgressScreen(
    navController: NavController,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TopAppBar(
                title = { Text("My Progress") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                   IconButton(onClick = { viewModel.refreshData() }) {
                       Icon(
                           imageVector = Icons.Default.Refresh,
                           contentDescription = "Refresh data"
                       )
                   }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.onSurface
                )
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else {
                    uiState.error?.let {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = colorScheme.errorContainer
                                )
                            ) {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    
                    item {
                        KeyMetricsCard(
                            metrics = listOf(
                                Metric(Icons.Filled.Timer, uiState.weeklyStudyHours.toString(), "hrs", "Weekly Study", ThemeConfig.AppColors.study),
                                Metric(Icons.Filled.Whatshot, uiState.currentStreak.toString(), "days", "Current Streak", ThemeConfig.AppColors.focus),
                                Metric(Icons.Filled.CheckCircle, "${uiState.completedTopics}/${uiState.totalTopics}", "topics", "Topics Completed", ThemeConfig.AppColors.practice)
                            )
                        )
                    }
                    item { PieChart("Category-wise Progress", uiState.categoryProgress, uiState.categoryColors) }
                    item { WeeklyStudyCard("Weekly Study Pattern", uiState.weeklyHours, uiState.weekDays, uiState.weeklyStudyHours) }
                    item { SubjectProgressCard("Subject-wise Progress", uiState.subjectProgress.toList()) }
                    item { RecommendationsCard("Recommendations", uiState.subjectProgress.keys.toList(), listOf("Increase focus on weaker subjects", "Review completed topics regularly", "Take practice tests for better retention")) }
                }
            }
        }
    }
}