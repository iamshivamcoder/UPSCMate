package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.screens.syllabus.common.GenericSubjectScreen
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeographyScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Fetch Geography data when screen is displayed
    LaunchedEffect(Unit) {
        // Set preparation type to PRELIMS and subject to Geography (ID 2 in Prelims range 1-10)
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
        viewModel.onEvent(SyllabusEvent.SelectSubject(2L)) // Updated: Geography now has ID 2 (in Prelims range 1-10)
        
        // Refresh topics if needed
        if (uiState.topics.isEmpty()) {
            viewModel.onEvent(SyllabusEvent.RefreshTopics)
        }
    }
    
    // Define sections based on database data or fallback to hardcoded
    val geographySections = if (uiState.topics.isNotEmpty()) {
        // Group topics into sections based on their content
        uiState.topics.groupBy { topic ->
            when {
                topic.topic.name.contains("Physical") || 
                topic.topic.name.contains("Universe") ||
                topic.topic.name.contains("Geomorphology") -> "Physical Geography"
                
                topic.topic.name.contains("Indian") || 
                topic.topic.name.contains("Resources") || 
                topic.topic.name.contains("Agriculture") -> "Indian Geography"
                
                topic.topic.name.contains("World") || 
                topic.topic.name.contains("Continents") || 
                topic.topic.name.contains("Economic Geography") -> "World Geography"
                
                else -> "Other Topics"
            }
        }.map { (sectionTitle, topics) ->
            SectionData(
                title = sectionTitle,
                topics = topics.map { topicWithProgress ->
                    // Extract subtopics from description if available
                    val subtopics = (topicWithProgress.topic.description ?: "")
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    
                    TopicData(
                        title = topicWithProgress.topic.name,
                        subtopics = if (subtopics.isEmpty()) {
                            listOf("No subtopics available")
                        } else {
                            subtopics
                        },
                        topicId = topicWithProgress.topic.id
                    )
                }
            )
        }
    } else {
        // Fallback to hardcoded data if database data isn't available yet
        listOf(
            SectionData(
                title = "Physical Geography",
                topics = listOf(
                    TopicData(
                        title = "Universe and Solar System",
                        subtopics = listOf(
                            "Origin of Universe",
                            "Solar System",
                            "Earth's Movements",
                            "Latitude and Longitude"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Geomorphology",
                        subtopics = listOf(
                            "Interior of Earth",
                            "Rocks and Minerals",
                            "Earthquakes and Volcanoes",
                            "Weathering and Erosion"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Climatology",
                        subtopics = listOf(
                            "Atmosphere Composition",
                            "Pressure and Winds",
                            "Precipitation",
                            "Climate Types"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Oceanography",
                        subtopics = listOf(
                            "Ocean Relief",
                            "Ocean Currents",
                            "Tides",
                            "Marine Resources"
                        ),
                        topicId = 0L
                    )
                )
            ),
            SectionData(
                title = "Indian Geography",
                topics = listOf(
                    TopicData(
                        title = "Physical Features",
                        subtopics = listOf(
                            "Physiographic Divisions",
                            "Drainage System",
                            "Climate",
                            "Natural Vegetation"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Resources",
                        subtopics = listOf(
                            "Mineral Resources",
                            "Water Resources",
                            "Forest Resources",
                            "Energy Resources"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Agriculture",
                        subtopics = listOf(
                            "Crop Patterns",
                            "Agriculture Types",
                            "Green Revolution",
                            "Agricultural Issues"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Industries",
                        subtopics = listOf(
                            "Industrial Regions",
                            "Major Industries",
                            "Industrial Policies",
                            "Industrial Clusters"
                        ),
                        topicId = 0L
                    )
                )
            ),
            SectionData(
                title = "World Geography",
                topics = listOf(
                    TopicData(
                        title = "Continents",
                        subtopics = listOf(
                            "Major Landforms",
                            "Climate Regions",
                            "Natural Resources",
                            "Population Distribution"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Economic Geography",
                        subtopics = listOf(
                            "World Economic Patterns",
                            "International Trade",
                            "Transport Networks",
                            "Global Economic Centers"
                        ),
                        topicId = 0L
                    ),
                    TopicData(
                        title = "Environmental Geography",
                        subtopics = listOf(
                            "Ecosystems",
                            "Environmental Issues",
                            "Conservation",
                            "Climate Change"
                        ),
                        topicId = 0L
                    )
                )
            )
        )
    }
    
    // Use the generic subject screen
    GenericSubjectScreen(
        navController = navController,
        title = "Geography",
        subjectId = 2L, // Updated: Geography is subject ID 2 (in Prelims range 1-10)
        sections = geographySections,
        viewModel = viewModel
    )
}