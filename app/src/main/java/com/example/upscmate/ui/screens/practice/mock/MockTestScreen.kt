package com.example.upscmate.ui.screens.practice.mock

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.domain.model.practice.Question
import com.example.upscmate.ui.components.common.errors.ErrorMessage
import com.example.upscmate.ui.components.common.progress.FlashCardProgress
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.practice.MockTestUiState
import com.example.upscmate.ui.viewmodel.practice.MockTestViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ... rest of the code stays the same ...

private fun formatSeconds(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}

@Composable
private fun QuestionCard(
    question: Question,
    isSelected: Int?,
    showAnswer: Boolean,
    onAnswerSelected: (Int) -> Unit,
    textScale: Float,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onTextSizeChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Question Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${question.index + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF303F9F)
                )
                Row {
                    IconButton(
                        onClick = { onTextSizeChanged((textScale - 0.1f).coerceIn(0.75f, 1.8f)) },
                        enabled = textScale > 0.75f
                    ) {
                        Icon(Icons.Default.TextDecrease, "Decrease text size", tint = Color(0xFF303F9F))
                    }
                    IconButton(
                        onClick = { onTextSizeChanged((textScale + 0.1f).coerceIn(0.75f, 1.8f)) },
                        enabled = textScale < 1.8f
                    ) {
                        Icon(Icons.Default.TextIncrease, "Increase text size", tint = Color(0xFF303F9F))
                    }
                    IconButton(onClick = onBookmarkToggle) {
                        Icon(
                            if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            "Bookmark question",
                            tint = if (isBookmarked) Color(0xFFFFA000) else Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 1.dp,
                color = Color(0xFFE0E0E0)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Question Text
            val questionParts = question.text.split("\n")
            questionParts.forEach { part ->
                if (part.trim().matches(Regex("^\\d+\\."))) {
                    Text(
                        text = part,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize * textScale,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4
                        ),
                        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
                        color = Color(0xFF1A237E)
                    )
                } else {
                    Text(
                        text = part,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize * textScale,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
                        ),
                        modifier = Modifier.padding(bottom = 8.dp),
                        color = Color(0xFF1A237E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Options
            question.options.forEachIndexed { index, option ->
                val isHighlighted = isSelected == index || (showAnswer && index == question.correctOptionIndex)
                OutlinedButton(
                    onClick = { onAnswerSelected(index) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = when {
                            isSelected == index && showAnswer && index == question.correctOptionIndex ->
                                Color(0xFFE8F5E9)  // Light green
                            isSelected == index && showAnswer ->
                                Color(0xFFFFEBEE)  // Light red
                            isSelected == index ->
                                Color(0xFFBBDEFB)  // Slightly darker light blue
                            showAnswer && index == question.correctOptionIndex ->
                                Color(0xFFF1F8E9)  // Very light green
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected == index) 2.dp else 1.dp,
                        color = when {
                            isSelected == index && showAnswer && index == question.correctOptionIndex ->
                                Color(0xFF4CAF50)  // Green
                            isSelected == index && showAnswer ->
                                Color(0xFFF44336)  // Red
                            isSelected == index ->
                                Color(0xFF2196F3)  // Blue
                            showAnswer && index == question.correctOptionIndex ->
                                Color(0xFF8BC34A)  // Light green
                            else -> Color(0xFFBDBDBD)  // Gray
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Option label with circle background
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = when {
                                        isSelected == index -> Color(0xFF2196F3)
                                        else -> Color(0xFFBDBDBD)
                                    },
                                    shape = CircleShape
                                )
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ('A' + index).toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = MaterialTheme.typography.bodyLarge.fontSize * textScale,
                                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
                            ),
                            color = if (isHighlighted) Color(0xFF1A237E) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Show explanation when answers are visible
            if (showAnswer) {
                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = Color(0xFFE0E0E0)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Explanation",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF303F9F)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = question.explanation ?: "No explanation available",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = MaterialTheme.typography.bodyMedium.fontSize * textScale,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.4
                    ),
                    color = Color(0xFF424242)
                )
            }
        }
    }
}

@Composable
private fun QuestionPaletteDialog(
    questions: List<com.example.upscmate.domain.model.practice.Question>,
    currentIndex: Int,
    answeredQuestions: Set<Int>,
    bookmarkedQuestions: List<Int>,
    onQuestionSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Questions Overview",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF303F9F)
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(items = questions, key = { _, q -> q.id }) { index, _ ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .background(
                                color = when {
                                    index == currentIndex -> Color(0xFF9C27B0)
                                    index in answeredQuestions -> Color(0xFF4CAF50)
                                    index in bookmarkedQuestions -> Color(0xFFFFA000)
                                    else -> Color(0xFFBDBDBD)
                                },
                                shape = MaterialTheme.shapes.small
                            )
                            .clickable { onQuestionSelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (index == currentIndex) Color.White else Color.Black
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFF303F9F))
            }
        }
    )
}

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
                    LoadingSpinner(message = "Preparing your mock test...")
                }
            }
            is MockTestUiState.InProgress -> {
                if (state.questions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorMessage(
                            message = "No questions available for this mock test.",
                            onRetry = { viewModel.startTest(difficulty) }
                        )
                    }
                    return@Scaffold
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(8.dp)
                ) {
                    // Add progress indicator at the top
                    FlashCardProgress(
                        progress = ((state.currentQuestionIndex + 1).toFloat() / state.questions.size).coerceIn(0f, 1f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    MockTestContent(
                        state = state,
                        onAnswerSelected = viewModel::answerQuestion,
                        onMoveToNext = viewModel::moveToNextQuestion,
                        onMoveToPrevious = viewModel::moveToPreviousQuestion,
                        onQuestionIndexChanged = viewModel::updateQuestionIndex,
                        onSubmitTest = viewModel::submitTest,
                        onToggleShowAnswers = viewModel::toggleShowAnswers,
                        modifier = Modifier.weight(1f)
                    )
                }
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
                    ErrorMessage(
                        message = state.message,
                        onRetry = { viewModel.startTest(difficulty) }
                    )
                }
            }
            is MockTestUiState.Initial -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingSpinner(message = "Initializing mock test...")
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MockTestContent(
    state: MockTestUiState.InProgress,
    onAnswerSelected: (Int, Int) -> Unit,
    onMoveToNext: () -> Unit,
    onMoveToPrevious: () -> Unit,
    onQuestionIndexChanged: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onToggleShowAnswers: () -> Unit,
    modifier: Modifier = Modifier
) {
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
    
    var textScale by remember { mutableStateOf(1f) }
    var showQuestionPalette by remember { mutableStateOf(false) }
    val bookmarkedQuestions = remember { mutableStateListOf<Int>() }
    val coroutineScope = rememberCoroutineScope()

    // Calculate time per question (in seconds)
    val totalTimeInSeconds = (state.mockTest?.entity?.duration ?: 120L) * 60 // Default 120 minutes
    val timePerQuestion = if (state.questions.isNotEmpty()) totalTimeInSeconds / state.questions.size else 0L
    
    // Calculate time remaining for current question
    // Use a timer that updates every second
    var questionTimeElapsed by remember { mutableStateOf(0L) }
    LaunchedEffect(state.currentQuestionIndex, state.currentQuestionStartTime) {
        // Reset timer when question changes
        questionTimeElapsed = 0L
        while (true) {
            delay(1000)
            questionTimeElapsed = (System.currentTimeMillis() - state.currentQuestionStartTime) / 1000
        }
    }
    val questionTimeRemaining = (timePerQuestion - questionTimeElapsed).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        state.timeRemaining > 600 -> Color(0xFFE8F5E9)
                        state.timeRemaining > 300 -> Color(0xFFFFF3E0)
                        else -> Color(0xFFFFEBEE)
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val timerTint = when {
                        state.timeRemaining > 600 -> Color(0xFF2E7D32)
                        state.timeRemaining > 300 -> Color(0xFFE65100)
                        else -> Color(0xFFC62828)
                    }
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = timerTint
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatSeconds(state.timeRemaining.toLong()),
                        style = MaterialTheme.typography.titleLarge,
                        color = timerTint
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(0.7f)
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = formatSeconds(questionTimeRemaining),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1565C0)
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.currentQuestionIndex + 1}/${state.questions.size}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF4A148C)
                    )
                }
            }
        }

        // Question Pager
        val pagerState = rememberPagerState(
            initialPage = state.currentQuestionIndex.coerceIn(0, (state.questions.size - 1).coerceAtLeast(0)),
            initialPageOffsetFraction = 0f,
            pageCount = { state.questions.size }
        )

        // Sync VM index -> pager
        LaunchedEffect(state.currentQuestionIndex, state.questions.size) {
            if (state.currentQuestionIndex in state.questions.indices && pagerState.currentPage != state.currentQuestionIndex) {
                pagerState.animateScrollToPage(state.currentQuestionIndex)
            }
        }

        // Sync pager swipes -> VM index (use settledPage to avoid mid-animation feedback loops)
        LaunchedEffect(pagerState.settledPage, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress &&
                pagerState.settledPage != state.currentQuestionIndex &&
                pagerState.settledPage in state.questions.indices
            ) {
                onQuestionIndexChanged(pagerState.settledPage)
            }
        }

        // Main Question Area (Larger space)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 8.dp
            ) { page ->
                val question = state.questions.getOrNull(page) ?: return@HorizontalPager
                QuestionCard(
                    question = question,
                    isSelected = state.answers[page],
                    showAnswer = state.showAnswers,
                    onAnswerSelected = { onAnswerSelected(page, it) },
                    textScale = textScale,
                    isBookmarked = page in bookmarkedQuestions,
                    onBookmarkToggle = {
                        if (page in bookmarkedQuestions) {
                            bookmarkedQuestions.remove(page)
                        } else {
                            bookmarkedQuestions.add(page)
                        }
                    },
                    onTextSizeChanged = { textScale = it.coerceIn(0.75f, 1.8f) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onMoveToPrevious,
                modifier = Modifier.weight(1f),
                enabled = state.currentQuestionIndex > 0
            ) {
                Text("Previous")
            }
            
            OutlinedButton(
                onClick = { showQuestionPalette = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("All")
            }
            
            OutlinedButton(
                onClick = onToggleShowAnswers,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (state.showAnswers) "Hide" else "Check")
            }
            
            Button(
                onClick = if (state.currentQuestionIndex == state.questions.size - 1) {
                    onSubmitTest
                } else {
                    onMoveToNext
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (state.currentQuestionIndex == state.questions.size - 1)
                        "Submit"
                    else
                        "Next"
                )
            }
        }

        if (showQuestionPalette) {
            QuestionPaletteDialog(
                questions = state.questions,
                currentIndex = state.currentQuestionIndex,
                answeredQuestions = state.answers.keys,
                bookmarkedQuestions = bookmarkedQuestions,
                onQuestionSelected = { index ->
                    onQuestionIndexChanged(index)
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                    showQuestionPalette = false
                },
                onDismiss = { showQuestionPalette = false }
            )
        }
    }
}

@Composable
private fun MockTestResult(
    result: com.example.upscmate.ui.viewmodel.practice.MockTestResult,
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
                    color = ThemeConfig.AppColors.practice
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
                containerColor = ThemeConfig.AppColors.practice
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
