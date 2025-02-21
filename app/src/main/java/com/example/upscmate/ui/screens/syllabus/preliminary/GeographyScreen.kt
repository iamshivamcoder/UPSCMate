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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeographyScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Geography") },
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
            // Physical Geography
            item {
                ChapterSection(
                    chapterName = "Physical Geography",
                    topics = listOf(
                        "Universe and Solar System" to listOf(
                            "Origin of Universe",
                            "Solar System",
                            "Earth's Movements",
                            "Latitude and Longitude"
                        ),
                        "Geomorphology" to listOf(
                            "Interior of Earth",
                            "Rocks and Minerals",
                            "Earthquakes and Volcanoes",
                            "Weathering and Erosion"
                        ),
                        "Climatology" to listOf(
                            "Atmosphere Composition",
                            "Pressure and Winds",
                            "Precipitation",
                            "Climate Types"
                        ),
                        "Oceanography" to listOf(
                            "Ocean Relief",
                            "Ocean Currents",
                            "Tides",
                            "Marine Resources"
                        )
                    )
                )
            }

            // Indian Geography
            item {
                ChapterSection(
                    chapterName = "Indian Geography",
                    topics = listOf(
                        "Physical Features" to listOf(
                            "Physiographic Divisions",
                            "Drainage System",
                            "Climate",
                            "Natural Vegetation"
                        ),
                        "Resources" to listOf(
                            "Mineral Resources",
                            "Water Resources",
                            "Forest Resources",
                            "Energy Resources"
                        ),
                        "Agriculture" to listOf(
                            "Crop Patterns",
                            "Agriculture Types",
                            "Green Revolution",
                            "Agricultural Issues"
                        ),
                        "Industries" to listOf(
                            "Industrial Regions",
                            "Major Industries",
                            "Industrial Policies",
                            "Industrial Clusters"
                        )
                    )
                )
            }

            // World Geography
            item {
                ChapterSection(
                    chapterName = "World Geography",
                    topics = listOf(
                        "Continents" to listOf(
                            "Major Landforms",
                            "Climate Regions",
                            "Natural Resources",
                            "Population Distribution"
                        ),
                        "Economic Geography" to listOf(
                            "World Economic Patterns",
                            "International Trade",
                            "Transport Networks",
                            "Global Economic Centers"
                        ),
                        "Environmental Geography" to listOf(
                            "Ecosystems",
                            "Environmental Issues",
                            "Conservation",
                            "Climate Change"
                        )
                    )
                )
            }
        }
    }
}