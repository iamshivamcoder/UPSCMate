package com.example.upscmate.ui.screens.study.flashcards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.TextIconButton
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.AIFlashcardViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIFlashcardGeneratorScreen(
    navController: NavController,
    viewModel: AIFlashcardViewModel = hiltViewModel(),
    initialText: String? = null
) {
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val topic by viewModel.topic.collectAsStateWithLifecycle()
    val count by viewModel.count.collectAsStateWithLifecycle()
    val selectedDeckId by viewModel.selectedDeckId.collectAsStateWithLifecycle()
    val selectedDeckName by viewModel.selectedDeckName.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Get deckId from navigation arguments if provided
    LaunchedEffect(Unit) {
        try {
            val deckId = navController.currentBackStackEntry?.arguments?.getLong("deckId") ?: 0L
            if (deckId > 0L) {
                viewModel.setSelectedDeckId(deckId)
            }
            // If initial text is provided, use it as the topic
            initialText?.let {
            viewModel.updateTopic(it)
                // Auto-generate flashcards if initial text is provided
                if (it.isNotBlank()) {
                    viewModel.generateFlashcards()
                }
            }
        } catch (e: Exception) {
            // No deckId provided, or invalid format - that's fine, we'll start without a selected deck
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "AI Flashcard Generator",
                        color = ThemeConfig.AppColors.study
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (generationState) {
                is AIFlashcardViewModel.FlashcardGenerationState.Success -> {
                    val flashcardSet = (generationState as AIFlashcardViewModel.FlashcardGenerationState.Success).flashcards
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        FlashcardResults(
                            flashcardSet = flashcardSet,
                            onSaveFlashcards = { flashcards ->
                                scope.launch {
                                    if (selectedDeckId == 0L) {
                                        // No deck selected, navigate to create a new deck
                                        navController.navigate("flashcards") {
                                            popUpTo("flashcards/ai-generator") { inclusive = true }
                                        }
                                        snackbarHostState.showSnackbar("Please create or select a deck to save flashcards")
                                    } else {
                                        val deckId = selectedDeckId ?: 0L
                                        val message = if (deckId > 0) {
                                            "Flashcards saved to existing deck"
                                        } else {
                                            "Flashcards saved to a new deck"
                                        }
                                        viewModel.saveFlashcards(flashcards, selectedDeckId ?: 0L)
                                        snackbarHostState.showSnackbar(message)
                                        delay(800)
                                        navController.navigateUp()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = "Generate Flashcards with AI",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ThemeConfig.AppColors.study
                                    )

                                    OutlinedTextField(
                                        value = topic,
                                        onValueChange = viewModel::updateTopic,
                                        label = { Text("Study Topic") },
                                        placeholder = { Text("e.g., Indian Constitution") },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Text(
                                        text = "Number of Flashcards: $count",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = ThemeConfig.AppColors.study
                                    )

                                    Slider(
                                        value = count.toFloat(),
                                        onValueChange = { viewModel.updateCount(it.toInt()) },
                                        valueRange = 1f..20f,
                                        steps = 18,
                                        colors = SliderDefaults.colors(
                                            thumbColor = ThemeConfig.AppColors.study,
                                            activeTrackColor = ThemeConfig.AppColors.study,
                                            inactiveTrackColor = ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "1",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                        
                                        Text(
                                            text = when {
                                                count < 5 -> "Quick Review"
                                                count < 10 -> "Standard Set"
                                                count < 15 -> "Comprehensive"
                                                else -> "Deep Dive"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ThemeConfig.AppColors.study
                                        )
                                        
                                        Text(
                                            text = "20",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        TextIconButton(
                                            text = "Generate Flashcards",
                                            icon = Icons.Default.Add,
                                            onClick = { viewModel.generateFlashcards() },
                                            enabled = topic.isNotBlank(),
                                            color = ThemeConfig.AppColors.study,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        
                                        if (topic.isBlank()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 58.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Info,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Enter a study topic to enable the button",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                )
                                            }
                                        }
                                    }

                                    if (selectedDeckId == 0L) {
                                        Text(
                                            text = "No deck selected",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ThemeConfig.AppColors.study
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { navController.navigate("flashcards") },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Create New Deck")
                                            }
                                            OutlinedButton(
                                                onClick = { navController.navigate("flashcards") },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Select Existing Deck")
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Selected Deck: $selectedDeckName",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = ThemeConfig.AppColors.study
                                        )
                                    }
                                }
                            }
                        }

                        when (generationState) {
                            is AIFlashcardViewModel.FlashcardGenerationState.Initial -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Enter a UPSC topic and click Generate to create AI-powered flashcards",
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }

                            is AIFlashcardViewModel.FlashcardGenerationState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            LoadingIndicator(
                                                color = ThemeConfig.AppColors.study,
                                                message = "Generating flashcards",
                                                showBackground = true
                                            )
                                        }
                                    }
                                }
                            }

                            is AIFlashcardViewModel.FlashcardGenerationState.Error -> {
                                val errorMessage =
                                    (generationState as AIFlashcardViewModel.FlashcardGenerationState.Error).message
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "Error: $errorMessage",
                                                color = MaterialTheme.colorScheme.error,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = { viewModel.generateFlashcards() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = ThemeConfig.AppColors.study
                                                )
                                            ) {
                                                Text("Try Again")
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = "Tip: Try entering a more specific topic name",
                                                style = MaterialTheme.typography.bodyMedium,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            is AIFlashcardViewModel.FlashcardGenerationState.Success -> {
                                // This shouldn't happen since we handle Success in the outer when
                                // But needed for exhaustive when check
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardResults(
    flashcardSet: AIFlashcardSet,
    onSaveFlashcards: (List<AIFlashcard>) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Generated ${flashcardSet.flashcards.size} flashcards",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedButton(onClick = { onSaveFlashcards(flashcardSet.flashcards) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text("Save All")
            }
        }

        // List the flashcards
        flashcardSet.flashcards.forEach { flashcard ->
            FlashcardItem(flashcard = flashcard)
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FlashcardItem(flashcard: AIFlashcard) {
    var showAnswer by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (showAnswer)
            MaterialTheme.colorScheme.primaryContainer
            else 
                MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        onClick = { showAnswer = !showAnswer }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (showAnswer) "Answer" else "Question",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (showAnswer)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (showAnswer) flashcard.back else flashcard.front,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Tap to ${if (showAnswer) "show question" else "show answer"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

// Helper to check if text contains complex terms that might benefit from a memory aid
private fun containsComplexTerms(text: String): Boolean {
    val complexTerms = listOf(
        "constitution", "amendment", "article", "parliamentary", "federation", "sovereignty",
        "legislature", "judiciary", "executive", "fundamental", "committee", "commission",
        "protocol", "treaty", "convention", "biodiversity", "sustainable", "ecosystem",
        "international", "constitutional", "development", "governance", "jurisdiction"
    )

    return complexTerms.any { term ->
        text.contains(term, ignoreCase = true)
    }
}

// Generate a simple mnemonic or memory aid based on the card content
private fun generateMnemonic(question: String, answer: String): String {
    // Extract key words from question and answer
    val content = "$question $answer"
    val words = content.split(" ", ".", ",", ":", ";", "(", ")")
        .filter { it.length > 4 }  // Only consider words longer than 4 chars
        .take(5)                    // Take up to 5 key words

    if (words.isEmpty()) return ""

    // Generate mnemonic based on pattern in content
    return when {
        content.contains("steps", ignoreCase = true) || content.contains(
            "process",
            ignoreCase = true
        ) -> {
            "Remember the sequence: " + words.mapIndexed { index, word ->
                "${index + 1}. ${word.take(3).uppercase()}"
            }.joinToString(" → ")
        }

        content.contains("concept", ignoreCase = true) || content.contains(
            "definition",
            ignoreCase = true
        ) -> {
            "Think of it as: " + words.take(3).joinToString(" + ") {
                it.take(1).uppercase() + it.drop(1)
            }
        }

        content.contains("year", ignoreCase = true) || content.contains(
            "date",
            ignoreCase = true
        ) -> {
            val years = content.split(" ")
                .filter { it.matches(Regex("\\d{4}")) }
                .take(3)

            if (years.isNotEmpty()) {
                "Remember: ${years.joinToString(", ")} - " +
                        words.take(2).joinToString(" & ") { it.take(3).uppercase() }
            } else {
                "Associate with: " + words.joinToString(" + ") { it.take(1).uppercase() }
            }
        }

        else -> {
            // Create an acronym from first letters
            val acronym = words.take(4)
                .map { it.first().uppercase() }
                .joinToString("")

            "Remember the acronym: $acronym (${words.take(4).joinToString(", ")})"
        }
    }
}