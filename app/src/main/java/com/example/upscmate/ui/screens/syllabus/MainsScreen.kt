package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.screens.syllabus.components.SyllabusCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SmallTopAppBar(
            title = { Text("Mains") },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.Default.ArrowBack, "Back")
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Using Screen objects for navigation
            items(Screen.mainsScreens) { screen ->
                SyllabusCard(
                    title = screen.title,
                    progress = when(screen) {
                        Screen.MainsGSI -> 0.70f
                        Screen.MainsGSII -> 0.55f
                        Screen.MainsGSIII -> 0.45f
                        Screen.MainsGSIV -> 0.40f
                        Screen.MainsEssay -> 0.30f
                        else -> 0f
                    },
                    onClick = { navController.navigate(screen.route) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaperCard(
    title: String,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}