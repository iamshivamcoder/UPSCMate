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
fun CurrentAffairsScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Current Affairs") },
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
            // National Affairs
            item {
                ChapterSection(
                    chapterName = "National Affairs",
                    topics = listOf(
                        "Politics & Governance" to listOf(
                            "Political Developments",
                            "Government Policies",
                            "Electoral Updates",
                            "Constitutional Changes"
                        ),
                        "Economy & Finance" to listOf(
                            "Economic Policies",
                            "Budget & Taxation",
                            "Banking & Finance",
                            "Economic Indicators"
                        ),
                        "Social Issues" to listOf(
                            "Social Reforms",
                            "Health & Education",
                            "Women & Children",
                            "Social Justice"
                        )
                    )
                )
            }

            // International Relations
            item {
                ChapterSection(
                    chapterName = "International Relations",
                    topics = listOf(
                        "Bilateral Relations" to listOf(
                            "Indo-US Relations",
                            "Indo-China Relations",
                            "Neighborhood Policy",
                            "Strategic Partnerships"
                        ),
                        "Global Organizations" to listOf(
                            "UN & Bodies",
                            "Regional Groups",
                            "Trade Organizations",
                            "International Forums"
                        ),
                        "Global Issues" to listOf(
                            "Climate Change",
                            "Terrorism",
                            "Trade Wars",
                            "Global Conflicts"
                        )
                    )
                )
            }

            // Science & Technology
            item {
                ChapterSection(
                    chapterName = "Science & Technology",
                    topics = listOf(
                        "Scientific Achievements" to listOf(
                            "Space Missions",
                            "Defense Technology",
                            "Medical Breakthroughs",
                            "Tech Innovations"
                        ),
                        "Digital India" to listOf(
                            "Digital Initiatives",
                            "Cybersecurity",
                            "E-governance",
                            "Digital Economy"
                        )
                    )
                )
            }

            // Environment & Ecology
            item {
                ChapterSection(
                    chapterName = "Environment & Ecology",
                    topics = listOf(
                        "Environmental Issues" to listOf(
                            "Climate Action",
                            "Conservation Efforts",
                            "Pollution Control",
                            "Sustainable Development"
                        ),
                        "Disasters & Management" to listOf(
                            "Natural Disasters",
                            "Relief & Rehabilitation",
                            "Prevention Measures",
                            "Disaster Preparedness"
                        )
                    )
                )
            }

            // Sports & Culture
            item {
                ChapterSection(
                    chapterName = "Sports & Culture",
                    topics = listOf(
                        "Sports Events" to listOf(
                            "International Events",
                            "National Achievements",
                            "Sports Policy",
                            "Sports Infrastructure"
                        ),
                        "Cultural Affairs" to listOf(
                            "Art & Literature",
                            "Cultural Heritage",
                            "Festivals & Events",
                            "Awards & Honors"
                        )
                    )
                )
            }

            // Defense & Security
            item {
                ChapterSection(
                    chapterName = "Defense & Security",
                    topics = listOf(
                        "Defense Updates" to listOf(
                            "Military Exercises",
                            "Defense Acquisitions",
                            "Strategic Developments",
                            "Defense Production"
                        ),
                        "Internal Security" to listOf(
                            "Border Management",
                            "Counter-terrorism",
                            "Cyber Security",
                            "Intelligence"
                        )
                    )
                )
            }
        }
    }
}