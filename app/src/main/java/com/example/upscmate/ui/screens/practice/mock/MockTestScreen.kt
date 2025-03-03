package com.example.upscmate.ui.screens.practice.mock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.viewmodel.practice.MockTestViewModel
import com.example.upscmate.ui.viewmodel.practice.MockTestUiState
import com.example.upscmate.ui.viewmodel.practice.MockTestResult
import kotlinx.coroutines.delay

// ... rest of the code stays the same ...

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockTestScreen(
    navController: NavController,
    difficulty: String,
    viewModel: MockTestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(difficulty) {
        viewModel.startTest(difficulty)
    }
    
    // Update timer every second
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            val currentState = viewModel.uiState.value as? MockTestUiState.InProgress
            if (currentState != null && currentState.timeRemaining > 0) {
                viewModel.updateTimeRemaining(currentState.timeRemaining - 1)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mock Test (${difficulty.replaceFirstChar { it.uppercase() }})") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Show instructions */ }) {
                        Icon(Icons.Default.Info, "Instructions")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is MockTestUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is MockTestUiState.InProgress -> {
                // Color Test Box - Will display a fixed lavender color for reference
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .background(Color(0xFF7C4DFF)) // Hardcoded lavender color
                        .padding(padding)
                )
                
                // Color Test Box - Will display the BackwardCompatColors.practice
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .background(BackwardCompatColors.practice)
                        .padding(padding)
                )
                
                // Debug info about the state
                println("DEBUG: InProgress state with ${state.questions.size} questions, current index: ${state.currentQuestionIndex}")
                val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex)
                println("DEBUG: Current question is ${currentQuestion?.text ?: "null"}")
                
                MockTestContent(
                    state = state,
                    onAnswerSelected = viewModel::answerQuestion,
                    onMoveToNext = viewModel::moveToNextQuestion,
                    onMoveToPrevious = viewModel::moveToPreviousQuestion,
                    onSubmitTest = viewModel::submitTest,
                    onToggleShowAnswers = viewModel::toggleShowAnswers,
                    modifier = Modifier.padding(padding)
                )
            }
            is MockTestUiState.Completed -> {
                MockTestResult(
                    result = state.result,
                    onClose = { navController.navigateUp() },
                    modifier = Modifier.padding(padding)
                )
            }
            is MockTestUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { navController.navigateUp() }
                        ) {
                            Text("Go Back")
                        }
                    }
                }
            }
            is MockTestUiState.Initial -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Preparing test...")
                }
            }
        }
    }
}

@Composable
private fun MockTestContent(
    state: MockTestUiState.InProgress,
    onAnswerSelected: (Int, Int) -> Unit,
    onMoveToNext: () -> Unit,
    onMoveToPrevious: () -> Unit,
    onSubmitTest: () -> Unit,
    onToggleShowAnswers: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Additional debugging
    println("DEBUG: MockTestContent called with ${state.questions.size} questions")
    
    fun formatQuestionText(text: String): String {
        // Split by patterns like "(a)", "(b)", etc.
        val optionPatterns = listOf(
            "(a)", "(b)", "(c)", "(d)", "(e)", "(f)",
            "a)", "b)", "c)", "d)", "e)", "f)",
            "(A)", "(B)", "(C)", "(D)", "(E)", "(F)",
            "A)", "B)", "C)", "D)", "E)", "F)"
        )
        
        var formattedText = text
        for (pattern in optionPatterns) {
            // Find the first occurrence of an option pattern
            val index = formattedText.indexOf(pattern)
            if (index > 0) {
                // Keep only text before the first option
                formattedText = formattedText.substring(0, index).trim()
                break
            }
        }
        
        return formattedText
    }
    
    // Handle empty state gracefully
    if (state.questions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "No questions available",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Please try again later",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Timer and Progress Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Timer
            Card(
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Time Remaining",
                        style = MaterialTheme.typography.titleMedium,
                        color = BackwardCompatColors.analysis
                    )
                    Text(
                        text = formatTime(state.timeRemaining),
                        style = MaterialTheme.typography.headlineMedium,
                        color = BackwardCompatColors.memory
                    )
                }
            }

            // Progress
            Card(
                modifier = Modifier.weight(1f).padding(start = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = BackwardCompatColors.analysis
                    )
                    Text(
                        text = "${state.currentQuestionIndex + 1}/${state.questions.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BackwardCompatColors.revision
                    )
                }
            }
        }

        // Question Section
        val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex)
        if (currentQuestion != null) {
            Card(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Question Number and Text
                    Text(
                        text = "Question ${state.currentQuestionIndex + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BackwardCompatColors.analysis
                    )
                    Text(
                        text = formatQuestionText(currentQuestion.text),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                        )
                    )

                    // Options
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentQuestion.options.forEachIndexed { index, option ->
                            val isSelected = state.answers[state.currentQuestionIndex] == index
                            OutlinedButton(
                                onClick = { onAnswerSelected(state.currentQuestionIndex, index) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) {
                                        if (state.showAnswers && index == currentQuestion.correctOptionIndex)
                                            BackwardCompatColors.success.copy(alpha = 0.1f)
                                        else if (state.showAnswers)
                                            BackwardCompatColors.important.copy(alpha = 0.1f)
                                        else
                                            BackwardCompatColors.practice.copy(alpha = 0.1f)
                                    } else if (state.showAnswers && index == currentQuestion.correctOptionIndex) {
                                        BackwardCompatColors.success.copy(alpha = 0.05f)
                                    } else
                                        MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = option,
                                    color = if (isSelected) {
                                        if (state.showAnswers && index == currentQuestion.correctOptionIndex)
                                            BackwardCompatColors.success
                                        else if (state.showAnswers)
                                            BackwardCompatColors.important
                                        else
                                            BackwardCompatColors.practice
                                    } else if (state.showAnswers && index == currentQuestion.correctOptionIndex) {
                                        BackwardCompatColors.success
                                    } else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onMoveToPrevious,
                modifier = Modifier.weight(1f),
                enabled = state.currentQuestionIndex > 0,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = BackwardCompatColors.focus
                )
            ) {
                Text("Previous")
            }
            
            // Check Answer Button
            OutlinedButton(
                onClick = onToggleShowAnswers,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (state.showAnswers)
                        BackwardCompatColors.success.copy(alpha = 0.1f)
                    else
                        MaterialTheme.colorScheme.surface
                )
            ) {
                Text(
                    text = if (state.showAnswers) "Hide" else "Check",
                    color = if (state.showAnswers)
                        BackwardCompatColors.success
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
            
            Button(
                onClick = if (state.currentQuestionIndex == state.questions.size - 1) {
                    onSubmitTest
                } else {
                    onMoveToNext
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BackwardCompatColors.practice
                )
            ) {
                Text(
                    if (state.currentQuestionIndex == state.questions.size - 1)
                        "Submit"
                    else
                        "Next"
                )
            }
        }
    }
}

@Composable
private fun MockTestResult(
    result: MockTestResult,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Test Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BackwardCompatColors.practice
                )
                Text(
                    text = "Score: ${result.score}/${result.totalMarks}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Time taken: ${result.timeTaken} minutes",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Summary",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ResultItem(
                        label = "Correct",
                        value = result.correctAnswers.toString(),
                        color = MaterialTheme.colorScheme.primary
                    )
                    ResultItem(
                        label = "Wrong",
                        value = result.wrongAnswers.toString(),
                        color = MaterialTheme.colorScheme.error
                    )
                    ResultItem(
                        label = "Unattempted",
                        value = result.unattempted.toString(),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = BackwardCompatColors.practice
            )
        ) {
            Text("Close")
        }
    }
}

@Composable
private fun ResultItem(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun formatTime(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return "%02d:%02d".format(hours, mins)
}