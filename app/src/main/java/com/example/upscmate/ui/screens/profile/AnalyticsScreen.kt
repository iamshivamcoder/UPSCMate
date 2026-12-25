package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.errors.ErrorMessage
import com.example.upscmate.ui.components.common.progress.ProgressOverviewWidget
import com.example.upscmate.ui.components.common.navigation.StandardTopBar
import com.example.upscmate.ui.components.profile.analytics.QuickStatsCard
import com.example.upscmate.ui.components.profile.analytics.SmartRecommendationsCard
import com.example.upscmate.ui.components.profile.analytics.StudyGoalsCard
import com.example.upscmate.ui.components.profile.analytics.StudyMethodsCard
import com.example.upscmate.ui.components.profile.analytics.StudyTimeTrendCard
import com.example.upscmate.ui.components.profile.analytics.TimePeriodFilter
import com.example.upscmate.ui.components.profile.analytics.TopicCompletionCard
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.AnalyticsUiState
import com.example.upscmate.ui.viewmodel.profile.AnalyticsViewModel
import com.example.upscmate.ui.viewmodel.profile.TimePeriod

@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val timePeriod by viewModel.selectedTimePeriod.collectAsStateWithLifecycle()
    val studyTimeStats by viewModel.studyTimeStats.collectAsStateWithLifecycle()
    val subjectProgress by viewModel.subjectProgress.collectAsStateWithLifecycle()
    val studyGoals by viewModel.studyGoals.collectAsStateWithLifecycle()
    val studyMethodStats by viewModel.studyMethodStats.collectAsStateWithLifecycle()
    val practiceAccuracy by viewModel.practiceAccuracy.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshAnalyticsData()
    }

    Scaffold(
        topBar = {
            StandardTopBar(
                title = "Performance Analytics",
                onBackClick = { navController.navigateUp() },
                onMoreClick = { viewModel.refreshAnalyticsData() },
                contentColor = ThemeConfig.AppColors.analysis
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is AnalyticsUiState.Loading -> {
                LoadingIndicator(
                    message = "Loading your analytics data...",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            is AnalyticsUiState.Error -> {
                ErrorMessage(
                    message = state.message,
                    onRetry = {
                        viewModel.setTimePeriod(viewModel.selectedTimePeriod.value)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            is AnalyticsUiState.Success -> {
                val periodDays = when (timePeriod) {
                    TimePeriod.WEEK -> 7f
                    TimePeriod.MONTH -> 30f
                    TimePeriod.YEAR -> 365f
                }
                val avgHoursPerDay = AnalyticsViewModel.durationToHours(studyTimeStats.totalFocusTime) / periodDays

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
                            onViewDetailsClick = { navController.navigate(Screen.Syllabus.route) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        QuickStatsCard(
                            syllabusCoverage = viewModel.getSyllabusCoverage(),
                            averageStudyTime = "${String.format("%.1f", avgHoursPerDay)} hours/day",
                            subjectPerformance = viewModel.getStrongestAndWeakestSubjects(),
                            growthStats = emptyList()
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
                            onViewAllClick = { navController.navigate(Screen.Syllabus.route) }
                        )
                    }

                    item {
                        StudyGoalsCard(
                            goals = studyGoals,
                            onAddGoalClick = { goalDescription -> 
                                viewModel.addStudyGoal(goalDescription, 0f)
                            },
                            onGoalProgressUpdate = { index, progress ->
                                viewModel.updateGoalCompletion(index, progress)
                            },
                            onEditGoalClick = { index, newDescription ->
                                viewModel.updateGoalDescription(index, newDescription)
                            }
                        )
                    }

                    item {
                        StudyMethodsCard(
                            studyMethodStats = studyMethodStats
                        )
                    }

                    item {
                        SmartRecommendationsCard(
                            studyStats = studyTimeStats.dailyStats,
                            subjectPerformance = subjectProgress.associate { it.subjectName to it.progress },
                            accuracy = practiceAccuracy,
                            streakDays = studyTimeStats.streakDays,
                            modifier = Modifier.fillMaxWidth()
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