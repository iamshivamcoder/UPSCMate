package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.screens.syllabus.common.GenericSubjectScreen
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsGSIScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val gsISections = listOf(
        SectionData(
            title = "Indian Heritage and Culture",
            topics = listOf(
                TopicData(
                    title = "Art Forms",
                    subtopics = listOf(
                        "Classical Dances",
                        "Music Traditions",
                        "Folk Arts",
                        "Performing Arts"
                    )
                ),
                TopicData(
                    title = "Architecture",
                    subtopics = listOf(
                        "Ancient Architecture",
                        "Temple Architecture",
                        "Medieval Architecture",
                        "Modern Architecture"
                    )
                ),
                TopicData(
                    title = "Literature",
                    subtopics = listOf(
                        "Ancient Literature",
                        "Medieval Literature",
                        "Modern Literature",
                        "Regional Literature"
                    )
                )
            )
        ),
        SectionData(
            title = "Modern Indian History",
            topics = listOf(
                TopicData(
                    title = "Colonial Period",
                    subtopics = listOf(
                        "British East India Company",
                        "Colonial Administration",
                        "Economic Policies",
                        "Social Reforms"
                    )
                ),
                TopicData(
                    title = "Freedom Movement",
                    subtopics = listOf(
                        "Nationalist Movement",
                        "Revolutionary Movement",
                        "Gandhian Era",
                        "Indian National Congress"
                    )
                ),
                TopicData(
                    title = "Post Independence",
                    subtopics = listOf(
                        "Integration of States",
                        "Economic Development",
                        "Foreign Relations",
                        "Social Changes"
                    )
                )
            )
        ),
        SectionData(
            title = "World History",
            topics = listOf(
                TopicData(
                    title = "World Wars",
                    subtopics = listOf(
                        "Causes of World Wars",
                        "Major Battles",
                        "Impact on World",
                        "Post-War World"
                    )
                ),
                TopicData(
                    title = "Cold War Era",
                    subtopics = listOf(
                        "Formation of Blocs",
                        "Arms Race",
                        "Proxy Wars",
                        "Fall of USSR"
                    )
                ),
                TopicData(
                    title = "Decolonization",
                    subtopics = listOf(
                        "Asian Independence",
                        "African Independence",
                        "Neo-Colonialism",
                        "Modern Conflicts"
                    )
                )
            )
        )
    )

    // Use the generic subject screen
    GenericSubjectScreen(
        navController = navController,
        title = "General Studies Paper I",
        subjectId = 10L, // Assuming Mains GS-I is subject ID 10
        sections = gsISections,
        viewModel = viewModel
    )
}

@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = chapterName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.practice
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        topics.forEach { (chapter, topics) ->
            Column(modifier = modifier.fillMaxWidth()) {
                Text(
                    text = chapter,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = ThemeConfig.AppColors.practice.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                topics.forEach { topic ->
                    TopicItem(
                        topic = topic
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopicItem(
    topic: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Topic title with more emphasis
        Text(
            text = topic,
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.textPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgressChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    color: androidx.compose.ui.graphics.Color
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { 
            Text(
                text = text, 
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) color else ThemeConfig.AppColors.textSecondary
            ) 
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.15f),
            selectedLabelColor = color
        ),
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}