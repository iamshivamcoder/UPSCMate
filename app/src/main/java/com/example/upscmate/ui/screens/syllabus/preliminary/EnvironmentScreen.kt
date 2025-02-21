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
fun EnvironmentScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Environment & Ecology") },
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
            // Basic Ecology
            item {
                ChapterSection(
                    chapterName = "Basic Ecology",
                    topics = listOf(
                        "Ecosystem" to listOf(
                            "Components & Types",
                            "Food Chain & Web",
                            "Ecological Succession",
                            "Ecological Pyramids"
                        ),
                        "Biodiversity" to listOf(
                            "Types & Importance",
                            "Hotspots in India",
                            "Threats & Conservation",
                            "Endemic Species"
                        ),
                        "Natural Resources" to listOf(
                            "Renewable Resources",
                            "Non-renewable Resources",
                            "Resource Management",
                            "Sustainable Use"
                        )
                    )
                )
            }

            // Environmental Issues
            item {
                ChapterSection(
                    chapterName = "Environmental Issues",
                    topics = listOf(
                        "Pollution" to listOf(
                            "Air Pollution",
                            "Water Pollution",
                            "Soil Pollution",
                            "Noise Pollution"
                        ),
                        "Climate Change" to listOf(
                            "Global Warming",
                            "Greenhouse Effect",
                            "Ozone Depletion",
                            "Acid Rain"
                        ),
                        "Disasters" to listOf(
                            "Natural Disasters",
                            "Man-made Disasters",
                            "Disaster Management",
                            "Mitigation Strategies"
                        )
                    )
                )
            }

            // Conservation
            item {
                ChapterSection(
                    chapterName = "Conservation",
                    topics = listOf(
                        "Wildlife Conservation" to listOf(
                            "Protected Areas",
                            "Conservation Projects",
                            "Wildlife Protection Act",
                            "IUCN Categories"
                        ),
                        "Forest Conservation" to listOf(
                            "Forest Types",
                            "Deforestation",
                            "Afforestation",
                            "Forest Rights"
                        ),
                        "Water Conservation" to listOf(
                            "Water Resources",
                            "Watershed Management",
                            "Rainwater Harvesting",
                            "Water Policy"
                        )
                    )
                )
            }

            // Environmental Governance
            item {
                ChapterSection(
                    chapterName = "Environmental Governance",
                    topics = listOf(
                        "Laws & Policies" to listOf(
                            "Environmental Acts",
                            "International Treaties",
                            "Environmental Standards",
                            "Policy Framework"
                        ),
                        "Institutions" to listOf(
                            "Ministry of Environment",
                            "Pollution Control Boards",
                            "NGT",
                            "Environmental Organizations"
                        )
                    )
                )
            }

            // Sustainable Development
            item {
                ChapterSection(
                    chapterName = "Sustainable Development",
                    topics = listOf(
                        "Sustainable Practices" to listOf(
                            "Green Technologies",
                            "Renewable Energy",
                            "Waste Management",
                            "Sustainable Cities"
                        ),
                        "International Efforts" to listOf(
                            "Paris Agreement",
                            "SDGs",
                            "International Cooperation",
                            "Climate Finance"
                        ),
                        "India's Initiatives" to listOf(
                            "National Action Plans",
                            "Green India Mission",
                            "Clean India Campaign",
                            "Environmental Projects"
                        )
                    )
                )
            }
        }
    }
}