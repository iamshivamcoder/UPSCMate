package com.example.upscmate.ui.screens.syllabus.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * A generic subject screen component that can be used across all syllabus subjects.
 * 
 * @param navController The navigation controller
 * @param title The title of the subject
 * @param subjectId The database ID of the subject
 * @param sections List of chapter sections with their topics and subtopics
 * @param viewModel The SyllabusViewModel to handle progress tracking
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericSubjectScreen(
    navController: NavController,
    title: String,
    subjectId: Long,
    sections: List<SectionData>,
    viewModel: SyllabusViewModel
) {
    // Set the current subject in the ViewModel
    LaunchedEffect(subjectId) {
        viewModel.setCurrentSubject(subjectId)
    }
    
    val coroutineScope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            SyllabusTopBar(
                title = title,
                navController = navController
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(sections) { section ->
                ChapterSection(
                    chapterName = section.title,
                    topics = section.topics.map { topic ->
                        topic.title to topic.subtopics
                    },
                    initiallyExpanded = true,
                    viewModel = viewModel,
                    onSubtopicClick = { topic, subtopic ->
                        coroutineScope.launch {
                            // Find topicId for this topic
                            val topicData = viewModel.getTopicByName(topic)
                            // Use the id property from ViewModelTopicData
                            val topicId = topicData?.id ?: topic.hashCode().toLong()
                            
                            // This will be handled by the ChapterSection's internal dialog
                            android.util.Log.d("GenericSubjectScreen", "Topic selected: $topic, subtopic: $subtopic, topicId: $topicId")
                        }
                    }
                )
            }
        }
    }
}

/**
 * Data class for chapter sections
 */
data class SectionData(
    val title: String,
    val topics: List<TopicData>
)

/**
 * Data class for topics
 */
data class TopicData(
    val title: String,
    val subtopics: List<String>,
    val topicId: Long = 0L
)