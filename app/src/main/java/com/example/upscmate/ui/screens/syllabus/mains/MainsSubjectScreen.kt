package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectScreen
import com.example.upscmate.ui.components.syllabus.InfoCard
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

@Composable
fun MainsScreen(
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        Timber.d("Initializing Mains subjects screen")
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
    }

    val mainsPapers = remember(uiState.topics) {
        uiState.topics
            .filter { it.topic.subjectId in 11L..15L }
            .distinctBy { it.topic.subjectId }
            .sortedBy { it.topic.subjectId }
    }

    CommonSubjectScreen(
        navController = navController,
        title = "UPSC Mains",
        preparationType = PreparationType.MAINS,
        viewModel = viewModel
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = mainsPapers, key = { it.topic.id }) { paper ->
                InfoCard(
                    title = paper.topic.name,
                    subtitle = paper.topic.description ?: "UPSC Mains paper",
                    progress = paper.mainsProgress,
                    onClick = {
                        paper.topic.subjectId?.let {
                            navController.navigate("subject_detail/$it")
                            Timber.d("Navigating to subject_detail/$it for ${paper.topic.name}")
                        }
                    }
                )
            }
            item {
                InfoCard(
                    title = "More Resources Coming Soon",
                    subtitle = "We're working on adding more UPSC Mains preparation resources",
                    onClick = { }
                )
            }
        }
    }
}

@Composable
fun MainsSubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val getSubjectName: (Long) -> String = { id ->
        val topic = uiState.topics.firstOrNull { it.topic.subjectId == id }
        if (topic != null) {
            topic.topic.name
        } else {
            when (id) {
                11L -> "GS Paper I"
                12L -> "GS Paper II"
                13L -> "GS Paper III"
                14L -> "GS Paper IV"
                15L -> "Essay"
                else -> "Subject Details"
            }
        }
    }

    CommonSubjectScreen(
        navController = navController,
        title = getSubjectName(subjectId),
        preparationType = PreparationType.MAINS,
        subjectId = subjectId,
        viewModel = viewModel
    )
}
