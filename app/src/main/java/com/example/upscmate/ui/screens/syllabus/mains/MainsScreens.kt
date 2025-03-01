package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.syllabus.components.SyllabusCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.screens.syllabus.components.SyllabusTopBar
import com.example.upscmate.ui.screens.syllabus.components.SyllabusCard
import com.example.upscmate.ui.screens.syllabus.components.SyllabusSection

// Main Entry Point for Mains Section
@Composable
fun MainsScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val papers = listOf(
        "GS Paper I" to "Indian Heritage, Culture, History & Geography",
        "GS Paper II" to "Governance, Constitution & IR",
        "GS Paper III" to "Economy, Science & Technology",
        "GS Paper IV" to "Ethics, Integrity & Aptitude",
        "Essay Paper" to "Current Issues & General Essays"
    )

    Column(modifier = modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "UPSC Mains",
            navController = navController
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            papers.forEachIndexed { index, (title, subtitle) ->
                SyllabusCard(
                    title = title,
                    subtitle = subtitle,
                    progress = 0f,
                    onClick = {
                        val route = when (index) {
                            4 -> "syllabus/mains/essay"
                            else -> "syllabus/mains/gs/${index + 1}"
                        }
                        navController.navigate(route)
                    }
                )
            }
        }
    }
}

@Composable
private fun MainsPaperCard(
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

// General Studies Screen
@Composable
fun MainsGSScreen(
    navController: NavController,
    paperNumber: Int? = null
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "GS Paper ${paperNumber ?: ""}",
            navController = navController
        )

        val sections = when (paperNumber) {
            1 -> listOf(
                "Indian Heritage and Culture" to listOf(
                    "Art and Culture",
                    "Modern Indian History",
                    "Post-Independence India"
                ),
                "Geography" to listOf(
                    "Physical Geography",
                    "Indian Geography",
                    "World Geography"
                )
            )
            2 -> listOf(
                "Governance" to listOf(
                    "Indian Constitution",
                    "Public Policy",
                    "Governance Issues"
                ),
                "International Relations" to listOf(
                    "India's Foreign Policy",
                    "International Organizations",
                    "Global Issues"
                )
            )
            3 -> listOf(
                "Economy" to listOf(
                    "Indian Economy",
                    "Economic Development",
                    "Financial Markets"
                ),
                "Science & Technology" to listOf(
                    "Developments in S&T",
                    "Space Technology",
                    "Defense Technology"
                )
            )
            4 -> listOf(
                "Ethics" to listOf(
                    "Ethics and Human Interface",
                    "Attitude and Aptitude",
                    "Emotional Intelligence"
                ),
                "Integrity" to listOf(
                    "Public Service Values",
                    "Case Studies",
                    "Administrative Ethics"
                )
            )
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
                                            "syllabus/mains/gs/$paperNumber/topic/${topic.lowercase()}"
                                        )
                                    }
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

// Individual GS Paper Screens
@Composable
fun GSPaperScreen(
    navController: NavController,
    paperNumber: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val paperTitle = when (paperNumber) {
            1 -> "Indian Heritage, Culture & Geography"
            2 -> "Governance & International Relations"
            3 -> "Economy, Science & Technology"
            4 -> "Ethics, Integrity & Aptitude"
            else -> "General Studies"
        }

        SyllabusTopBar(
            title = "GS Paper $paperNumber: $paperTitle",
            navController = navController
        )

        MainsGSScreen(
            navController = navController,
            paperNumber = paperNumber
        )
    }
}

// Common Components for Mains Section
// Removed duplicate MainsPaperCard function