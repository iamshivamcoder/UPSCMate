package com.example.upscmate.ui.screens.practice

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Data class for questions
data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswer: String
)

@Composable
fun QuestionScreen(
    question: Question,
    onAnswerSelected: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = question.text,
            style = MaterialTheme.typography.titleLarge
        )
        
        question.options.forEach { option ->
            Button(
                onClick = { onAnswerSelected(option == question.correctAnswer) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(option)
            }
        }
    }
}