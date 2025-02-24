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
    // ... existing MainsGSScreen content ...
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
        // GS Paper specific content
    }
}

// Common Components for Mains Section
// Removed duplicate MainsPaperCard function