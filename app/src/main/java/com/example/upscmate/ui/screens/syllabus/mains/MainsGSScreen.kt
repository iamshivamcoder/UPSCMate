package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.syllabus.components.SyllabusTopBar
import com.example.upscmate.ui.screens.syllabus.components.SyllabusCard

@Composable
fun MainsGSScreen(
    navController: NavController,
    paperNumber: Int,
    modifier: Modifier = Modifier
) {
    val title = when (paperNumber) {
        1 -> "GS Paper I - Indian Heritage, Culture, History & Geography"
        2 -> "GS Paper II - Governance, Constitution & IR"
        3 -> "GS Paper III - Economy, Science & Technology"
        4 -> "GS Paper IV - Ethics, Integrity & Aptitude"
        else -> "General Studies"
    }

    val topics = when (paperNumber) {
        1 -> gs1Topics
        2 -> gs2Topics
        3 -> gs3Topics
        4 -> gs4Topics
        else -> emptyList()
    }

    Column(modifier = modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = title,
            navController = navController
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(topics) { topic ->
                SyllabusCard(
                    title = topic,
                    subtitle = null,
                    progress = 0f,
                    onClick = { /* Navigate to topic detail */ }
                )
            }
        }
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