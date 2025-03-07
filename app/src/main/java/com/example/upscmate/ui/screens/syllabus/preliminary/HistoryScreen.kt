package com.example.upscmate.ui.screens.syllabus.preliminary

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.syllabus.common.GenericSubjectScreen
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
   
    // Fetch History data when screen is displayed
    LaunchedEffect(Unit) {
        // Set preparation type to PRELIMS and subject to History (ID 1 based on repository)
        viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.SelectPreparationType(
            com.example.upscmate.data.database.entity.syllabus.PreparationType.PRELIMS
        ))
        viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.SelectSubject(1L)) // Updated: History now has ID 1 (in Prelims range 1-10)
        
        // Refresh topics if needed
        if (uiState.topics.isEmpty()) {
            viewModel.onEvent(com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent.RefreshTopics)
        }
    }
   
    // If we have data from the database, use it
    val historySections = if (uiState.topics.isNotEmpty()) {
        // Group topics into sections based on their content
        uiState.topics.groupBy { topic ->
            when {
                topic.topic.name.contains("Ancient") || 
                topic.topic.name.contains("Indus") || 
                topic.topic.name.contains("Vedic") -> "Ancient India"
                
                topic.topic.name.contains("Medieval") || 
                topic.topic.name.contains("Delhi") || 
                topic.topic.name.contains("Mughal") -> "Medieval India"
                
                topic.topic.name.contains("Modern") || 
                topic.topic.name.contains("British") || 
                topic.topic.name.contains("Freedom") -> "Modern India"
                
                topic.topic.name.contains("Post") || 
                topic.topic.name.contains("Independence") -> "Post Independence"
                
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
                title = "Ancient India",
                topics = listOf(
                    TopicData(
                        title = "Pre-Historic Period",
                        subtopics = listOf(
                            "Stone Age",
                            "Bronze Age", 
                            "Early Civilizations",
                            "Megalithic Cultures"
                        )
                    ),
                    TopicData(
                        title = "Indus Valley Civilization",
                        subtopics = listOf(
                            "Origin and Extent",
                            "Town Planning",
                            "Economic Life",
                            "Art and Culture"
                        )
                    ),
                    TopicData(
                        title = "Vedic Period",
                        subtopics = listOf(
                            "Early Vedic Period",
                            "Later Vedic Period",
                            "Political Organization",
                            "Social Life"
                        )
                    ),
                    TopicData(
                        title = "Buddhism and Jainism",
                        subtopics = listOf(
                            "Origins",
                            "Major Teachings",
                            "Spread and Decline",
                            "Impact on Society"
                        )
                    )
                )
            ),
            // Keep other hardcoded sections as fallback
            SectionData(
                title = "Medieval India",
                topics = listOf(
                    TopicData(
                        title = "Delhi Sultanate",
                        subtopics = listOf(
                            "Various Dynasties",
                            "Administration",
                            "Art and Architecture",
                            "Socio-Economic Life"
                        )
                    ),
                    TopicData(
                        title = "Mughal Empire",
                        subtopics = listOf(
                            "Major Rulers",
                            "Administration",
                            "Art and Culture",
                            "Decline of Mughals"
                        )
                    ),
                    TopicData(
                        title = "Vijayanagara Empire",
                        subtopics = listOf(
                            "Rise and Growth",
                            "Administration",
                            "Economy and Society",
                            "Art and Architecture"
                        )
                    )
                )
            ),
            // Other existing sections remain the same
            SectionData(
                title = "Modern India",
                topics = listOf(
                    TopicData(
                        title = "British Expansion",
                        subtopics = listOf(
                            "Advent of Europeans",
                            "Colonial Policies",
                            "Land Revenue Systems",
                            "Economic Impact"
                        )
                    ),
                    TopicData(
                        title = "Socio-Religious Reforms",
                        subtopics = listOf(
                            "Reform Movements",
                            "Important Reformers",
                            "Social Changes",
                            "Educational Development"
                        )
                    ),
                    TopicData(
                        title = "Freedom Movement",
                        subtopics = listOf(
                            "Early Resistance",
                            "National Movement",
                            "Gandhian Era",
                            "Independence"
                        )
                    )
                )
            ),
            SectionData(
                title = "Post Independence",
                topics = listOf(
                    TopicData(
                        title = "Integration & Reorganization",
                        subtopics = listOf(
                            "Princely States",
                            "State Reorganization",
                            "Constitutional Development",
                            "Political Integration"
                        )
                    ),
                    TopicData(
                        title = "Major Events",
                        subtopics = listOf(
                            "Five Year Plans",
                            "Green Revolution",
                            "Economic Reforms",
                            "Foreign Policy"
                        )
                    )
                )
            )
        )
    }
   
    // Use the generic subject screen with the same layout
    GenericSubjectScreen(
        navController = navController,
        title = "History",
        subjectId = 1L, // History is subject ID 1
        sections = historySections,
        viewModel = viewModel
    )
}

@Composable
private fun Spacer(height: Dp) {
    Spacer(modifier = Modifier.height(height))
}

@Composable
fun ProgressSelectionDialog(
    topic: String,
    onProgressSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Progress") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select progress for: ${topic.split(":").last()}")
                Spacer(height = 16.dp)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f).forEach { progress ->
                        Button(
                            onClick = { onProgressSelected(progress) }
                        ) {
                            Text("${(progress * 100).toInt()}%")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DirectProgressTopic(
    topic: String,
    onClick: () -> Unit,
    viewModel: SyllabusViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    // Instead of using `getTopicByName` directly, use a state to store Topic data
    var topicState by remember { mutableStateOf<com.example.upscmate.domain.model.syllabus.Topic?>(null) }
   
    LaunchedEffect(topic) {
       coroutineScope.launch {
           topicState = viewModel.getTopicByName(topic)
       }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = topic,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        val progressMap by viewModel.topicProgressMap.collectAsState()
        val progress = topicState?.let { progressMap[it.id] ?: it.overallProgress } ?: 0f
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.study
        )
    }
}

@Composable
fun SimpleProgressDialog(
    topic: String,
    onProgressSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Progress") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select progress for: $topic")
                Spacer(height = 16.dp)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f).forEach { progress ->
                        Button(
                            onClick = { 
                                // Log the update operation for debugging
                                Log.d("HistoryScreen", "Selecting $progress for topic: $topic")
                                onProgressSelected(progress) 
                            }
                        ) {
                            Text("${(progress * 100).toInt()}%")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}