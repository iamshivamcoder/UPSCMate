package com.example.upscmate.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyCard(
    title: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick
    ) {
        Text(title)
    }
} 