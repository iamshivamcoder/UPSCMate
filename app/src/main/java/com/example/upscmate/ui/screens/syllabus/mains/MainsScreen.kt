package com.example.upscmate.ui.screens.syllabus.mains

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        Timber.d("Initializing Mains screen")
        viewModel.onEvent(SyllabusEvent.ClearError)
        viewModel.onEvent(
            SyllabusEvent.Initialize(
                preparationType = PreparationType.MAINS,
                subjectId = null
            )
        )
    }

    val subjectDescriptions = remember {
        mapOf(
            11L to "Indian Heritage, Culture, History & Geography",
            12L to "Governance, Constitution & International Relations",
            13L to "Economy, Science & Technology, Environment & Security",
            14L to "Ethics, Integrity & Aptitude",
            15L to "Current Issues & General Essays",
            16L to "Governance, Transparency & Social Justice"
        )
    }

    val fallbackSubjects = remember {
        listOf(
            Triple(11L, SyllabusConstants.SUBJECT_ID_TO_NAME[11L] ?: "General Studies Paper I", subjectDescriptions[11L].orEmpty()),
            Triple(12L, SyllabusConstants.SUBJECT_ID_TO_NAME[12L] ?: "General Studies Paper II", subjectDescriptions[12L].orEmpty()),
            Triple(13L, SyllabusConstants.SUBJECT_ID_TO_NAME[13L] ?: "General Studies Paper III", subjectDescriptions[13L].orEmpty()),
            Triple(14L, SyllabusConstants.SUBJECT_ID_TO_NAME[14L] ?: "General Studies Paper IV", subjectDescriptions[14L].orEmpty()),
            Triple(15L, SyllabusConstants.SUBJECT_ID_TO_NAME[15L] ?: "Essay Paper", subjectDescriptions[15L].orEmpty()),
            Triple(16L, SyllabusConstants.SUBJECT_ID_TO_NAME[16L] ?: "Governance", subjectDescriptions[16L].orEmpty())
        )
    }

    val progressBySubject = remember(uiState.topics) {
        uiState.topics
            .filter { it.topic.subjectId in 11L..20L }
            .groupBy { it.topic.subjectId }
            .mapValues { (_, list) ->
                if (list.isNotEmpty()) {
                    list.map {
                        if (it.mainsProgress.isFinite()) it.mainsProgress.coerceIn(0f, 1f) else 0f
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
                    SyllabusConstants.SUBJECT_ID_TO_NAME[sid] ?: "GS Paper ${sid - 10}",
                    subjectDescriptions[sid] ?: "UPSC Mains paper"
                )
            }
        } else {
            fallbackSubjects
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPSC Mains") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.practice
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.practice,
                    navigationIconContentColor = ThemeConfig.AppColors.practice
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingSpinner(
                message = "Loading UPSC Mains subjects...",
                modifier = Modifier.padding(padding)
            )
        } else if (uiState.error != null) {
            ErrorMessage(
                message = uiState.error ?: "Unknown error loading subjects",
                onRetry = {
                    viewModel.onEvent(SyllabusEvent.ClearError)
                    viewModel.onEvent(
                        SyllabusEvent.Initialize(
                            preparationType = PreparationType.MAINS,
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
                            Timber.d("Navigating to subject_detail/$subjectId from MainsScreen")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MainsScreen(navController: NavController) {
    MainsScreenContent(navController = navController)
}