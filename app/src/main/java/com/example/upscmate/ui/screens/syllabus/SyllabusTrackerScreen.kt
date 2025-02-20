package com.example.upscmate.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Folder
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.components.SyllabusProgressItem
import com.example.upscmate.data.sampleSyllabusItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusTrackerScreen(navController: NavController) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Syllabus Tracker") }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(sampleSyllabusItems) { item ->
                SyllabusProgressItem(item = item)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaperFolder(
    title: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.Folder, contentDescription = null)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectItem(
    subject: String
) {
    var progress by remember { mutableStateOf(0f) }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = progress,
                onValueChange = { progress = it }
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
} 