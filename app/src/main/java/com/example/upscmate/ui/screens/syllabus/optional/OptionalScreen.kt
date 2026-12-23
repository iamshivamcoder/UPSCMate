package com.example.upscmate.ui.screens.syllabus.optional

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
 * Display all optional subjects with their progress
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        Timber.d("Initializing Optional screen")
        viewModel.onEvent(SyllabusEvent.ClearError)
        viewModel.onEvent(
            SyllabusEvent.Initialize(
                preparationType = PreparationType.BOTH,
                subjectId = null
            )
        )
    }

    val subjectDescriptions = remember {
        mapOf(
            21L to "Foundations of Psychology",
            22L to "Applied Psychology"
        )
    }

    val fallbackSubjects = remember {
        listOf(
            Triple(21L, SyllabusConstants.SUBJECT_ID_TO_NAME[21L] ?: "Psychology Paper I", subjectDescriptions[21L].orEmpty()),
            Triple(22L, SyllabusConstants.SUBJECT_ID_TO_NAME[22L] ?: "Psychology Paper II", subjectDescriptions[22L].orEmpty())
        )
    }

    val progressBySubject = remember(uiState.topics) {
        uiState.topics
            .filter { it.topic.subjectId in 21L..30L }
            .groupBy { it.topic.subjectId }
            .mapValues { (_, list) ->
                if (list.isNotEmpty()) {
                    list.map {
                        val avg = (it.prelimsProgress + it.mainsProgress) / 2f
                        if (avg.isFinite()) avg.coerceIn(0f, 1f) else 0f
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
                    SyllabusConstants.SUBJECT_ID_TO_NAME[sid] ?: "Optional Paper ${sid - 20}",
                    subjectDescriptions[sid] ?: "UPSC Optional subject"
                )
            }
        } else {
            fallbackSubjects
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Optional Subjects") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.focus,
                    navigationIconContentColor = ThemeConfig.AppColors.focus
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingSpinner(
                message = "Loading optional subjects...",
                modifier = Modifier.padding(padding)
            )
        } else if (uiState.error != null) {
            ErrorMessage(
                message = uiState.error ?: "Unknown error loading subjects",
                onRetry = {
                    viewModel.onEvent(SyllabusEvent.ClearError)
                    viewModel.onEvent(
                        SyllabusEvent.Initialize(
                            preparationType = PreparationType.BOTH,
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
                            Timber.d("Navigating to subject_detail/$subjectId from OptionalScreen")
                        }
                    )
                }
            }
        }
    }
}

/**
 * Main entry point for the Optional screen used in navigation.
 * This is a wrapper function to avoid conflict with OptionalSubjectScreen.kt
 */
@Composable
fun OptionalScreen(navController: NavController) {
    OptionalScreenContent(navController)
}