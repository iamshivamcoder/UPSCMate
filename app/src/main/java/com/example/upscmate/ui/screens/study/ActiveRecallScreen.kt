package com.example.upscmate.screens.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.components.UPSCTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveRecallScreen(navController: NavController) {
    var currentQuestion by remember { mutableStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            UPSCTopAppBar(
                title = "Active Recall",
                onBackClick = { navController.navigateUp() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Progress indicator
            LinearProgressIndicator(
                progress = (currentQuestion + 1) / questions.size.toFloat(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
            
            // Question counter
            Text(
                text = "Question ${currentQuestion + 1}/${questions.size}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Question card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = questions[currentQuestion].question,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (showAnswer) {
                        Text(
                            text = questions[currentQuestion].answer,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        if (currentQuestion > 0) {
                            currentQuestion--
                            showAnswer = false
                        }
                    },
                    enabled = currentQuestion > 0
                ) {
                    Icon(Icons.Default.ArrowBack, "Previous")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Previous")
                }
                
                Button(
                    onClick = { showAnswer = !showAnswer }
                ) {
                    Text(if (showAnswer) "Hide Answer" else "Show Answer")
                }
                
                Button(
                    onClick = {
                        if (currentQuestion < questions.size - 1) {
                            currentQuestion++
                            showAnswer = false
                        }
                    },
                    enabled = currentQuestion < questions.size - 1
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, "Next")
                }
            }
        }
    }
}

private data class Question(
    val question: String,
    val answer: String
)

private val questions = listOf(
    Question(
        "What is the capital of India?",
        "New Delhi is the capital of India"
    ),
    Question(
        "Who was the first Prime Minister of India?",
        "Jawaharlal Nehru was the first Prime Minister of India"
    ),
    Question(
        "When did India gain independence?",
        "India gained independence on 15th August 1947"
    )
    // Add more questions here
)