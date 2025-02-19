package com.example.upscmate.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.SyllabusItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusProgressItem(item: SyllabusItem) {
    Card(modifier = Modifier.padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.topic, style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = item.progress)
            Text(text = "${(item.progress * 100).toInt()}% Complete")
        }
    }
} 