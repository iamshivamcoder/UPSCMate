package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.feedback.ErrorMessage
import com.example.upscmate.ui.components.common.progress.ProgressOverviewWidget
import com.example.upscmate.ui.components.practice.PracticeTopBar
import com.example.upscmate.ui.components.profile.analytics.QuickStatsCard
import com.example.upscmate.ui.components.profile.analytics.RecommendationsCard
import com.example.upscmate.ui.components.profile.analytics.StudyGoalsCard
import com.example.upscmate.ui.components.profile.analytics.StudyMethodsCard
import com.example.upscmate.ui.components.profile.analytics.StudyTimeTrendCard
import com.example.upscmate.ui.components.profile.analytics.TimePeriodFilter
import com.example.upscmate.ui.components.profile.analytics.TopicCompletionCard
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val timePeriod by viewModel.selectedTimePeriod.collectAsState()
    val studyTimeStats by viewModel.studyTimeStats.collectAsState()
    val subjectProgress by viewModel.subjectProgress.collectAsState()
    val studyGoals by viewModel.studyGoals.collectAsState()
    val studyMethodStats by viewModel.studyMethodStats.collectAsState()

    LaunchedEffect(Unit) {
        // Initial data loading happens in ViewModel init
    }

    Scaffold(
        topBar = {
            PracticeTopBar(
                title = "Performance Analytics",
                onBackClick = { navController.navigateUp() }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is AnalyticsViewModel.AnalyticsUiState.Loading -> {
                LoadingIndicator(
                    message = "Loading your analytics data...",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            is AnalyticsViewModel.AnalyticsUiState.Error -> {
                ErrorMessage(
                    message = state.message,
                    onRetry = {
                        // Reload analytics data
                        viewModel.setTimePeriod(viewModel.selectedTimePeriod.value)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            is AnalyticsViewModel.AnalyticsUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        TimePeriodFilter(
                            selectedPeriod = timePeriod,
                            onPeriodSelected = { viewModel.setTimePeriod(it) }
                        )
                    }

                    item {
                        ProgressOverviewWidget(
                            onViewDetailsClick = { navController.navigate(Screen.Analytics.route) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        QuickStatsCard(
                            syllabusCoverage = viewModel.getSyllabusCoverage(),
                            averageStudyTime = "${String.format("%.1f", studyTimeStats.totalFocusTime / 3600f / 7)} hours/day",
                            subjectPerformance = viewModel.getStrongestAndWeakestSubjects(),
                            growthStats = listOf(
                                Triple("Study Time", "+15%", true),
                                Triple("Questions", "+23%", true),
                                Triple("Accuracy", "+8%", true)
                            )
                        )
                    }

                    item {
                        StudyTimeTrendCard(
                            studyTimeStats = studyTimeStats,
                            color = ThemeConfig.AppColors.analysis
                        )
                    }

                    item {
                        TopicCompletionCard(
                            subjects = subjectProgress,
                            onViewAllClick = { /* Navigate to topic view */ }
                        )
                    }

                    item {
                        StudyGoalsCard(
                            goals = studyGoals,
                            onAddGoalClick = { /* Show add goal dialog */ },
                            onGoalProgressUpdate = { index, progress ->
                                viewModel.updateGoalCompletion(index, progress)
                            }
                        )
                    }

                    item {
                        StudyMethodsCard(
                            studyMethodStats = studyMethodStats
                        )
                    }

                    item {
                        RecommendationsCard(
                            recommendations = listOf(
                                Triple(
                                    Icons.Default.Warning,
                                    "Weak Areas",
                                    "Environment & Ecology needs more focus"
                                ),
                                Triple(
                                    Icons.AutoMirrored.Filled.TrendingUp,
                                    "Next Steps",
                                    "Revisit Indian Economy basics"
                                ),
                                Triple(
                                    Icons.Default.Schedule,
                                    "Due for Revision",
                                    "Modern History chapter 3"
                                )
                            )
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}