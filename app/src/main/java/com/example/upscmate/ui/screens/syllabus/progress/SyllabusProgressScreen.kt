package com.example.upscmate.ui.screens.syllabus.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.*
import com.example.upscmate.ui.theme.ThemeConfig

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
fun SyllabusProgressScreen(navController: NavController) {
    // Subject progress data
    val subjectProgress = remember {
        mapOf(
            "Prelims GS" to 0.65f,
            "Prelims CSAT" to 0.25f,
            "GS Paper I" to 0.45f,
            "GS Paper II" to 0.35f,
            "GS Paper III" to 0.28f,
            "GS Paper IV" to 0.15f,
            "Essay" to 0.40f,
            "Optional Paper I" to 0.30f,
            "Optional Paper II" to 0.20f
        )
    }
    
    // Categories for pie chart
    val categories = remember {
        listOf(
            "History" to 0.70f,
            "Geography" to 0.60f,
            "Polity" to 0.50f,
            "Economy" to 0.45f,
            "Environment" to 0.30f,
            "Science & Tech" to 0.25f
        )
    }

    val categoryColors = remember {
        listOf(
            ThemeConfig.AppColors.study,
            ThemeConfig.AppColors.practice,
            ThemeConfig.AppColors.revision,
            ThemeConfig.AppColors.focus,
            ThemeConfig.AppColors.memory,
            ThemeConfig.AppColors.reading
        )
    }

    val studyData = remember {
        StudyData(
            weeklyStudyHours = 42,
            totalTopicsCovered = 156,
            totalTopics = 450,
            streakDays = 15,
            weeklyHours = listOf(6, 8, 7, 9, 5, 4, 3),
            weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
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
                item { KeyMetricsCard(studyData.weeklyStudyHours, studyData.totalTopicsCovered, studyData.totalTopics, studyData.streakDays) }
                item { PieChart(categories, categoryColors) }
                item { WeeklyStudyCard(studyData.weeklyHours, studyData.weekDays, studyData.weeklyStudyHours) }
                item { SubjectProgressCard(subjectProgress) }
                item { RecommendationsCard(subjectProgress) }
            }
        }
    }
}