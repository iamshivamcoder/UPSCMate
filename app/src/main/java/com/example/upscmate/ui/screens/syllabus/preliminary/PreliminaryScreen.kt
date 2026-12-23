package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.errors.ErrorMessage
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.InfoCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.util.syllabus.SyllabusConstants
import timber.log.Timber

/**
 * Display all preliminary subjects with their progress
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminaryScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        Timber.d("Initializing Preliminary screen")
        viewModel.onEvent(SyllabusEvent.ClearError)
        viewModel.onEvent(
            SyllabusEvent.Initialize(
                preparationType = PreparationType.PRELIMS,
                subjectId = null
            )
        )
    }

    val subjectDescriptions = remember {
        mapOf(
            1L to "Ancient, Medieval & Modern Indian History",
            2L to "Indian & World Geography",
            3L to "Indian Constitution & Governance",
            4L to "Economic & Social Development",
            5L to "Ecology & Environment",
            6L to "General Science & Technology",
            7L to "Current Events of National & International Importance",
            8L to "Civil Services Aptitude Test (Paper II)"
        )
    }

    val fallbackSubjects = remember {
        listOf(
            Triple(1L, SyllabusConstants.SUBJECT_ID_TO_NAME[1L] ?: "History", subjectDescriptions[1L].orEmpty()),
            Triple(2L, SyllabusConstants.SUBJECT_ID_TO_NAME[2L] ?: "Geography", subjectDescriptions[2L].orEmpty()),
            Triple(3L, SyllabusConstants.SUBJECT_ID_TO_NAME[3L] ?: "Polity", subjectDescriptions[3L].orEmpty()),
            Triple(4L, SyllabusConstants.SUBJECT_ID_TO_NAME[4L] ?: "Economy", subjectDescriptions[4L].orEmpty()),
            Triple(5L, SyllabusConstants.SUBJECT_ID_TO_NAME[5L] ?: "Environment", subjectDescriptions[5L].orEmpty()),
            Triple(6L, SyllabusConstants.SUBJECT_ID_TO_NAME[6L] ?: "Science & Technology", subjectDescriptions[6L].orEmpty()),
            Triple(7L, SyllabusConstants.SUBJECT_ID_TO_NAME[7L] ?: "Current Affairs", subjectDescriptions[7L].orEmpty()),
            Triple(8L, SyllabusConstants.SUBJECT_ID_TO_NAME[8L] ?: "CSAT", subjectDescriptions[8L].orEmpty())
        )
    }

    val progressBySubject = remember(uiState.topics) {
        uiState.topics
            .filter { it.topic.subjectId in 1L..10L }
            .groupBy { it.topic.subjectId }
            .mapValues { (_, list) ->
                if (list.isNotEmpty()) {
                    list.map {
                        if (it.prelimsProgress.isFinite()) it.prelimsProgress.coerceIn(0f, 1f) else 0f
                    }.average().toFloat()
                } else {
                    0f
                }
            }
    }

    val subjects = remember(progressBySubject) {
        val dbIds = progressBySubject.keys.sorted()
        if (dbIds.isNotEmpty()) {
            val allIds = (fallbackSubjects.map { it.first } + dbIds).distinct().sorted()
            allIds.map { sid ->
                Triple(
                    sid,
                    SyllabusConstants.SUBJECT_ID_TO_NAME[sid] ?: "Subject $sid",
                    subjectDescriptions[sid] ?: "UPSC Preliminary subject"
                )
            }
        } else {
            fallbackSubjects
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preliminary Exam") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.study,
                    navigationIconContentColor = ThemeConfig.AppColors.study
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingSpinner(
                message = "Loading preliminary subjects...",
                modifier = Modifier.padding(padding)
            )
        } else if (uiState.error != null) {
            ErrorMessage(
                message = uiState.error ?: "Unknown error loading subjects",
                onRetry = {
                    viewModel.onEvent(SyllabusEvent.ClearError)
                    viewModel.onEvent(
                        SyllabusEvent.Initialize(
                            preparationType = PreparationType.PRELIMS,
                            subjectId = null
                        )
                    )
                },
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = subjects, key = { it.first }) { (subjectId, title, subtitle) ->
                    InfoCard(
                        title = title,
                        subtitle = subtitle,
                        progress = progressBySubject[subjectId] ?: 0f,
                        onClick = {
                            navController.navigate("subject_detail/$subjectId")
                            Timber.d("Navigating to subject_detail/$subjectId from PreliminaryScreen")
                        }
                    )
                }
            }
        }
    }
}

/**
 * Main entry point for the Preliminary screen used in navigation.
 * This is a wrapper function to avoid conflict with PreliminarySubjectScreen.kt
 */
@Composable
fun PreliminaryScreen(navController: NavController) {
    PreliminaryScreenContent(navController)
}