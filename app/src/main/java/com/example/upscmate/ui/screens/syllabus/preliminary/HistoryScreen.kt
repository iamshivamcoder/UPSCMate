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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "History", 
                        color = ThemeConfig.AppColors.study
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* AI Help */ }) {
                        Icon(
                            Icons.Default.AutoAwesome, 
                            contentDescription = "AI Help",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
            // Ancient India
            item {
                ChapterSection(
                    chapterName = "Ancient India",
                    topics = listOf(
                        "Pre-Historic Period" to listOf(
                            "Stone Age",
                            "Bronze Age",
                            "Early Civilizations",
                            "Megalithic Cultures"
                        ),
                        "Indus Valley Civilization" to listOf(
                            "Origin and Extent",
                            "Town Planning",
                            "Economic Life",
                            "Art and Culture"
                        ),
                        "Vedic Period" to listOf(
                            "Early Vedic Period",
                            "Later Vedic Period",
                            "Political Organization",
                            "Social Life"
                        ),
                        "Buddhism and Jainism" to listOf(
                            "Origins",
                            "Major Teachings",
                            "Spread and Decline",
                            "Impact on Society"
                        )
                    )
                )
            }

            // Medieval India
            item {
                ChapterSection(
                    chapterName = "Medieval India",
                    topics = listOf(
                        "Delhi Sultanate" to listOf(
                            "Various Dynasties",
                            "Administration",
                            "Art and Architecture",
                            "Socio-Economic Life"
                        ),
                        "Mughal Empire" to listOf(
                            "Major Rulers",
                            "Administration",
                            "Art and Culture",
                            "Decline of Mughals"
                        ),
                        "Vijayanagara Empire" to listOf(
                            "Rise and Growth",
                            "Administration",
                            "Economy and Society",
                            "Art and Architecture"
                        )
                    )
                )
            }

            // Modern India
            item {
                ChapterSection(
                    chapterName = "Modern India",
                    topics = listOf(
                        "British Expansion" to listOf(
                            "Advent of Europeans",
                            "Colonial Policies",
                            "Land Revenue Systems",
                            "Economic Impact"
                        ),
                        "Socio-Religious Reforms" to listOf(
                            "Reform Movements",
                            "Important Reformers",
                            "Social Changes",
                            "Educational Development"
                        ),
                        "Freedom Movement" to listOf(
                            "Early Resistance",
                            "National Movement",
                            "Gandhian Era",
                            "Independence"
                        )
                    )
                )
            }

            // Post Independence
            item {
                ChapterSection(
                    chapterName = "Post Independence",
                    topics = listOf(
                        "Integration & Reorganization" to listOf(
                            "Princely States",
                            "State Reorganization",
                            "Constitutional Development",
                            "Political Integration"
                        ),
                        "Major Events" to listOf(
                            "Five Year Plans",
                            "Green Revolution",
                            "Economic Reforms",
                            "Foreign Policy"
                        )
                    )
                )
            }
        }
    }
}