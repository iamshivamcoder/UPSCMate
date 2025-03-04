package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.upscmate.ui.screens.syllabus.common.GenericSubjectScreen
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@Composable
fun MainsGSScreen(
    navController: NavController,
    paperNumber: Int,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val title = when (paperNumber) {
        1 -> "GS Paper I - Indian Heritage, Culture, History & Geography"
        2 -> "GS Paper II - Governance, Constitution & IR"
        3 -> "GS Paper III - Economy, Science & Technology"
        4 -> "GS Paper IV - Ethics, Integrity & Aptitude"
        else -> "General Studies"
    }
    
    val subjectId = 9L + paperNumber // Subject IDs 10, 11, 12, 13 for GS papers 1-4
    
    val topics = when (paperNumber) {
        1 -> gs1Topics
        2 -> gs2Topics
        3 -> gs3Topics
        4 -> gs4Topics
        else -> emptyList()
    }
    
    // Convert the list of topics to the format expected by GenericSubjectScreen
    val sections = listOf(
        SectionData(
            title = "Key Topics",
            topics = topics.map { topicName ->
                TopicData(
                    title = topicName,
                    subtopics = getSubtopics(paperNumber, topicName),
                    topicId = 0L // Will be replaced by database ID or hash
                )
            }
        )
    )
    
    Column(modifier = modifier.fillMaxSize()) {
        GenericSubjectScreen(
            navController = navController,
            title = title,
            subjectId = subjectId,
            sections = sections,
            viewModel = viewModel
        )
    }
}

// Helper function to get subtopics for a given topic
private fun getSubtopics(paperNumber: Int, topicName: String): List<String> {
    return when(paperNumber) {
        1 -> when(topicName) {
            "Indian Heritage and Culture" -> listOf(
                "Art Forms and Architecture",
                "Literature",
                "Religion and Philosophy"
            )
            "Modern Indian History" -> listOf(
                "Nationalist Movement",
                "Constitutional Development",
                "Social and Religious Reforms"
            )
            else -> listOf("Subtopic 1", "Subtopic 2", "Subtopic 3")
        }
        2 -> listOf("Subtopic A", "Subtopic B", "Subtopic C")
        3 -> listOf("Subtopic X", "Subtopic Y", "Subtopic Z")
        4 -> listOf("Case Study 1", "Case Study 2", "Case Study 3")
        else -> emptyList()
    }
}

// Sample topics for each GS paper
private val gs1Topics = listOf(
    "Indian Heritage and Culture",
    "Modern Indian History",
    "The Freedom Struggle",
    "Indian Society",
    "Geography of the World and India",
    "Indian and World Geography",
    "Society and Development Issues",
    "World History"
)

private val gs2Topics = listOf(
    "Indian Constitution",
    "Functions and Responsibilities of Union and States",
    "Issues in Federal Structure",
    "Separation of Powers",
    "Parliament and State Legislatures",
    "Structure and Organization",
    "Executive and Judiciary",
    "Local Government",
    "Statutory, Regulatory and Quasi-judicial Bodies"
)

private val gs3Topics = listOf(
    "Indian Economy and Planning",
    "Inclusive Growth and Budget",
    "Major Crops and Irrigation",
    "Agriculture and Food Processing",
    "Land Reforms in India",
    "Effects of Liberalization",
    "Infrastructure",
    "Science and Technology",
    "Disaster Management"
)

private val gs4Topics = listOf(
    "Ethics and Human Interface",
    "Attitude and Foundation of Values",
    "Emotional Intelligence",
    "Contributions of Moral Thinkers",
    "Public/Civil Service Values",
    "Probity in Governance",
    "Case Studies on Ethics",
    "Corporate Governance"
)