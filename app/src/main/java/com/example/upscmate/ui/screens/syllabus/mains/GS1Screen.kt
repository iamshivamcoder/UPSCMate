package com.example.upscmate.ui.screens.syllabus.mains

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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GS1Screen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("GS Paper 1") },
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
            // Indian Heritage & Culture
            item {
                ChapterSection(
                    chapterName = "Indian Heritage & Culture",
                    topics = listOf(
                        "Art & Culture" to listOf(
                            "Indian Architecture",
                            "Paintings & Sculptures",
                            "Classical Dances",
                            "Folk Traditions"
                        ),
                        "Modern History" to listOf(
                            "Freedom Movement",
                            "Social Reform Movements",
                            "Post-Independence India",
                            "Important Personalities"
                        ),
                        "World History" to listOf(
                            "Industrial Revolution",
                            "World Wars",
                            "Colonialism",
                            "Cold War"
                        )
                    )
                )
            }

            // Geography
            item {
                ChapterSection(
                    chapterName = "Geography",
                    topics = listOf(
                        "Physical Geography" to listOf(
                            "Earth's Structure",
                            "Geomorphology",
                            "Oceanography",
                            "Climatology"
                        ),
                        "Indian Geography" to listOf(
                            "Physical Features",
                            "Climate & Resources",
                            "Agriculture",
                            "Industrial Regions"
                        ),
                        "Economic Geography" to listOf(
                            "Resources Distribution",
                            "Industries",
                            "Transport",
                            "Population"
                        )
                    )
                )
            }

            // Society
            item {
                ChapterSection(
                    chapterName = "Society",
                    topics = listOf(
                        "Social Structure" to listOf(
                            "Caste System",
                            "Class & Status",
                            "Kinship & Marriage",
                            "Tribal Communities"
                        ),
                        "Social Issues" to listOf(
                            "Gender Issues",
                            "Poverty & Inequality",
                            "Population Issues",
                            "Urbanization"
                        ),
                        "Social Change" to listOf(
                            "Modernization",
                            "Globalization Impact",
                            "Social Movements",
                            "Social Empowerment"
                        )
                    )
                )
            }

            // Art & Culture
            item {
                ChapterSection(
                    chapterName = "Art & Culture",
                    topics = listOf(
                        "Ancient India" to listOf(
                            "Indus Valley Art",
                            "Buddhist Art",
                            "Temple Architecture",
                            "Classical Literature"
                        ),
                        "Medieval India" to listOf(
                            "Indo-Islamic Architecture",
                            "Painting Schools",
                            "Music Traditions",
                            "Regional Cultures"
                        ),
                        "Modern Period" to listOf(
                            "Renaissance & Reform",
                            "Contemporary Art",
                            "Cultural Synthesis",
                            "Cultural Institutions"
                        )
                    )
                )
            }
        }
    }
}