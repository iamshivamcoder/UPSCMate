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
import com.example.upscmate.ui.viewmodel.syllabus.ProgressViewModel

data class StudyData(
    val weeklyStudyHours: Int,
    val totalTopicsCovered: Int,
    val totalTopics: Int,
    val streakDays: Int,
    val weeklyHours: List<Int>,
    val weekDays: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusProgressScreen(
    navController: NavController,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Create study data from the view model state
    val studyData = when {
        uiState.isLoading -> StudyData(
            weeklyStudyHours = 0,
            totalTopicsCovered = 0,
            totalTopics = 0,
            streakDays = 0,
            weeklyHours = listOf(0, 0, 0, 0, 0, 0, 0),
            weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        )
        else -> StudyData(
            weeklyStudyHours = uiState.weeklyStudyHours,
            totalTopicsCovered = uiState.completedTopics,
            totalTopics = uiState.totalTopics,
            streakDays = uiState.currentStreak,
            weeklyHours = uiState.weeklyHours,
            weekDays = uiState.weekDays.ifEmpty {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            }
        )
    }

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
                // Show loading indicator if data is still loading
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
                    // Show error if any
                    uiState.error?.let { error ->
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = colorScheme.errorContainer
                                )
                            ) {
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    
                    // Display metrics and charts with real data
                    item { KeyMetricsCard(studyData.weeklyStudyHours, studyData.totalTopicsCovered, studyData.totalTopics, studyData.streakDays) }
                    item { PieChart(uiState.categoryProgress, uiState.categoryColors) }
                    item { WeeklyStudyCard(studyData.weeklyHours, studyData.weekDays, studyData.weeklyStudyHours) }
                    item { SubjectProgressCard(uiState.subjectProgress) }
                    item { RecommendationsCard(uiState.subjectProgress) }
                }
            }
        }
    }
}