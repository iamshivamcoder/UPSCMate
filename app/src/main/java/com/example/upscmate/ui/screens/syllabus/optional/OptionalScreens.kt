package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

// Main Optional Screen (Entry Point)
@Composable
fun OptionalScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Initialize syllabus data if needed
    LaunchedEffect(Unit) {
        if (uiState.topics.isEmpty() && !uiState.isLoading) {
            viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
        }
    }
    
    val optionalSubjects = listOf(
        "Anthropology" to "Social and Cultural Anthropology",
        "Economics" to "Micro, Macro and Development Economics",
        "Geography" to "Physical, Human and Economic Geography",
        "History" to "Ancient, Medieval and Modern History",
        "Mathematics" to "Pure and Applied Mathematics",
        "Philosophy" to "Indian and Western Philosophy",
        "Political Science" to "Political Theory and International Relations",
        "Psychology" to "Individual and Social Psychology",
        "Public Administration" to "Theory and Practice of Administration",
        "Sociology" to "Social Theory and Indian Society"
    )

    Column(modifier = modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "Optional Subjects",
            navController = navController
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Find the psychology papers in the database
            val paperI = uiState.topics.find { it.topic.name == "Psychology Paper I" }
            val paperII = uiState.topics.find { it.topic.name == "Psychology Paper II" }
            
            // Display the papers from the optionalSubjects list
            optionalSubjects.forEach { (subject, description) ->
                SyllabusCard(
                    title = subject,
                    subtitle = description,
                    progress = 0f,
                    onClick = {
                        // Navigate to papers overview
                        navController.navigate("syllabus/optional/${subject.lowercase()}")
                    }
                )
            }
            
            // Display individual papers
            SyllabusSection(
                title = "Psychology Papers",
                content = {
                    SyllabusCard(
                        title = "Psychology Paper I",
                        subtitle = "Foundations of Psychology",
                        progress = paperI?.mainsProgress ?: 0f,
                        onClick = {
                            // Navigate directly to Paper I
                            navController.navigate("syllabus/optional/paper1")
                        }
                    )
                    
                    SyllabusCard(
                        title = "Psychology Paper II",
                        subtitle = "Psychology: Issues and Applications",
                        progress = paperII?.mainsProgress ?: 0f,
                        onClick = {
                            // Navigate directly to Paper II
                            navController.navigate("syllabus/optional/paper2")
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun OptionalPapersList(navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        SyllabusSection(
            title = "Humanities",
            modifier = Modifier.fillMaxWidth(),
            content = {
                Column {
                    OptionalPaperCard(
                        title = "History",
                        subtitle = "World History & Indian History",
                        onClick = { navController.navigate("optional/history") }
                    )
                    OptionalPaperCard(
                        title = "Geography",
                        subtitle = "Physical & Human Geography",
                        onClick = { navController.navigate("optional/geography") }
                    )
                    OptionalPaperCard(
                        title = "Philosophy",
                        subtitle = "Indian & Western Philosophy",
                        onClick = { navController.navigate("optional/philosophy") }
                    )
                }
            }
        )

        SyllabusSection(
            title = "Sciences",
            modifier = Modifier.fillMaxWidth(),
            content = {
                Column {
                    OptionalPaperCard(
                        title = "Physics",
                        subtitle = "Classical & Modern Physics",
                        onClick = { navController.navigate("optional/physics") }
                    )
                    OptionalPaperCard(
                        title = "Mathematics",
                        subtitle = "Pure & Applied Mathematics",
                        onClick = { navController.navigate("optional/mathematics") }
                    )
                    OptionalPaperCard(
                        title = "Chemistry",
                        subtitle = "Organic & Inorganic Chemistry",
                        onClick = { navController.navigate("optional/chemistry") }
                    )
                }
            }
        )
    }
}

@Composable
private fun OptionalPaperCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    SyllabusCard(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        progress = null
    )
}

// Optional Paper Detail Screen
@Composable
fun OptionalPaperDetailScreen(
    navController: NavController,
    paperId: String? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = paperId?.replaceFirstChar { it.uppercase() } ?: "Optional Paper",
            navController = navController
        )

        val sections = when (paperId?.lowercase()) {
            "psychology" -> listOf(
                "Basic Concepts" to listOf(
                    "Foundations of Psychology",
                    "Methods of Psychology",
                    "Biological Basis of Behavior",
                    "Learning and Memory"
                ),
                "Advanced Topics" to listOf(
                    "Cognitive Processes",
                    "Intelligence and Aptitude",
                    "Personality",
                    "Research Methods"
                )
            )
            "history" -> listOf(
                "Ancient India" to listOf(
                    "Pre-Historic Period",
                    "Indus Valley Civilization",
                    "Vedic Period",
                    "Mauryan Era"
                ),
                "Medieval India" to listOf(
                    "Delhi Sultanate",
                    "Mughal Empire",
                    "Regional Powers",
                    "Social Systems"
                )
            )
            // Add more subjects as needed
            else -> emptyList()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            sections.forEach { (sectionTitle, topics) ->
                SyllabusSection(
                    title = sectionTitle,
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            topics.forEach { topic ->
                                SyllabusCard(
                                    title = topic,
                                    subtitle = "Click to view details",
                                    onClick = {
                                        navController.navigate(
                                            "syllabus/optional/$paperId/topic/${topic.lowercase()}"
                                        )
                                    }
                                )
                            }
                        }
                    }
                )
            }

            if (sections.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.cardBackground
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Content Coming Soon",
                            style = MaterialTheme.typography.titleMedium,
                            color = ThemeConfig.AppColors.textPrimary
                        )
                        Text(
                            text = "The syllabus for this optional subject is being prepared.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

// Common Components for Optional Section
// Removed duplicate function to avoid conflict