package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScienceTechScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Science & Technology") },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
            actions = {
                IconButton(onClick = { /* AI Help */ }) {
                    Icon(Icons.Default.AutoAwesome, "AI Help")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Basic Sciences
            item {
                ChapterSection(
                    chapterName = "Basic Sciences",
                    topics = listOf(
                        "Physics" to listOf(
                            "Basic Concepts",
                            "Laws of Motion",
                            "Energy & Work",
                            "Nuclear Physics"
                        ),
                        "Chemistry" to listOf(
                            "Atomic Structure",
                            "Chemical Bonding",
                            "Periodic Table",
                            "Chemical Reactions"
                        ),
                        "Biology" to listOf(
                            "Cell Structure",
                            "Genetics",
                            "Human Physiology",
                            "Evolution"
                        )
                    )
                )
            }

            // Modern Technology
            item {
                ChapterSection(
                    chapterName = "Modern Technology",
                    topics = listOf(
                        "Information Technology" to listOf(
                            "Computer Basics",
                            "Internet & Networks",
                            "Cyber Security",
                            "Digital India"
                        ),
                        "Biotechnology" to listOf(
                            "Genetic Engineering",
                            "Stem Cells",
                            "Cloning",
                            "Biotech Applications"
                        ),
                        "Space Technology" to listOf(
                            "Satellites",
                            "Space Missions",
                            "ISRO Programs",
                            "Space Applications"
                        )
                    )
                )
            }

            // Applied Sciences
            item {
                ChapterSection(
                    chapterName = "Applied Sciences",
                    topics = listOf(
                        "Agriculture" to listOf(
                            "GM Crops",
                            "Agricultural Tech",
                            "Organic Farming",
                            "Food Processing"
                        ),
                        "Health" to listOf(
                            "Medical Technology",
                            "Vaccines",
                            "Drug Development",
                            "Healthcare Tech"
                        ),
                        "Energy" to listOf(
                            "Renewable Energy",
                            "Nuclear Energy",
                            "Energy Storage",
                            "Power Generation"
                        )
                    )
                )
            }

            // Emerging Technologies
            item {
                ChapterSection(
                    chapterName = "Emerging Technologies",
                    topics = listOf(
                        "AI & Robotics" to listOf(
                            "Artificial Intelligence",
                            "Machine Learning",
                            "Robotics",
                            "Automation"
                        ),
                        "Nanotechnology" to listOf(
                            "Nanomaterials",
                            "Nanotech Applications",
                            "Quantum Computing",
                            "Future Tech"
                        )
                    )
                )
            }

            // Defense Technology
            item {
                ChapterSection(
                    chapterName = "Defense Technology",
                    topics = listOf(
                        "Military Tech" to listOf(
                            "Missiles & Systems",
                            "Defense Research",
                            "Indigenous Development",
                            "Strategic Systems"
                        ),
                        "Security" to listOf(
                            "Cybersecurity",
                            "Border Technology",
                            "Surveillance Systems",
                            "Defense Production"
                        )
                    )
                )
            }
        }
    }
}