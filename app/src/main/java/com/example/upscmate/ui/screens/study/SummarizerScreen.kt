package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.data.model.Result.Error
import com.example.upscmate.data.model.Result.Success
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.ui.components.common.buttons.TextIconButton
import com.example.upscmate.ui.components.common.cards.FeatureCard
import com.example.upscmate.ui.components.common.cards.IconTitleCard
import com.example.upscmate.ui.components.common.cards.ThemedColumnCard
import com.example.upscmate.ui.screens.study.mindmap.AIRepositoryEntryPoint
import com.example.upscmate.ui.screens.study.summarizer.SummarizerLoadingIndicator
import com.example.upscmate.ui.screens.study.summarizer.SummaryLengthOption
import com.example.upscmate.ui.screens.study.summarizer.SummaryResultCard
import com.example.upscmate.ui.theme.ThemeConfig
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummarizerScreen(
    navController: NavController
) {
    var inputText by remember { mutableStateOf("") }
    var summaryText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var summaryLength by remember { mutableStateOf("Medium") }
    var relatedTopics by remember { mutableStateOf<List<String>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current
    val aiRepository: AIRepository = remember {
        EntryPointAccessors.fromApplication(
            context,
            AIRepositoryEntryPoint::class.java
        ).getAIRepository()
    }

    val shortColor = ThemeConfig.AppColors.important
    val mediumColor = ThemeConfig.AppColors.study
    val detailedColor = ThemeConfig.AppColors.focus

    fun summarizeText() {
        if (inputText.isBlank()) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Please enter some text to summarize")
            }
            return
        }

        isLoading = true
        summaryText = ""
        relatedTopics = emptyList()

        coroutineScope.launch {
            try {
                val detailLevel = when (summaryLength) {
                    "Short" -> "Create a brief summary focusing only on the most essential key points. Keep it very concise."
                    "Detailed" -> "Create a comprehensive summary that covers all major points and important details, while still being more concise than the original."
                    else -> "Create a balanced summary that covers the key points and important details with moderate depth."
                }

                val prompt = """
                    As a UPSC exam coach, create a ${summaryLength.lowercase()} summary of the following text.
                    $detailLevel
                    
                    The summary should:
                    - Highlight the key points and main ideas
                    - Organize information in a logical structure
                    - Include relevant facts, dates, and concepts important for UPSC exams
                    - Be clear and easy to understand
                    - Include exam-oriented insights for Prelims, Mains, and Optional papers where relevant
                    
                    Additionally, suggest 3-5 related topics that would be valuable for deeper study.
                    
                    Format your response as follows:
                    
                    SUMMARY:
                    [Your summary here]
                    
                    EXAM INSIGHTS:
                    [Brief insights about how this content applies to different UPSC exams]
                    
                    RELATED TOPICS:
                    [List of 3-5 related topics for further study]
                    
                    Text to summarize:
                    $inputText
                """.trimIndent()

                val result = aiRepository.askUPSCQuestion(prompt)
                when (result) {
                    is Success -> {
                        // Process the result to extract summary and related topics
                        val fullResponse = result.data

                        // Extract the summary (everything between SUMMARY: and EXAM INSIGHTS:)
                        val summaryPattern =
                            "SUMMARY:(.*?)EXAM INSIGHTS:".toRegex(RegexOption.DOT_MATCHES_ALL)
                        val summaryMatch = summaryPattern.find(fullResponse)
                        summaryText = summaryMatch?.groupValues?.get(1)?.trim() ?: fullResponse

                        // Extract related topics (everything after RELATED TOPICS:)
                        val topicsPattern =
                            "RELATED TOPICS:(.*?)$".toRegex(RegexOption.DOT_MATCHES_ALL)
                        val topicsMatch = topicsPattern.find(fullResponse)
                        val topicsText = topicsMatch?.groupValues?.get(1)?.trim() ?: ""

                        // Convert the text to a list of topics
                        relatedTopics = topicsText.split("\n")
                            .map { it.trim().replace("- ", "") }
                            .filter { it.isNotEmpty() }
                    }
                    is Error -> {
                        summaryText = "Error: ${result.exception.message}"
                    }
                    else -> {
                        summaryText = "An unexpected error occurred"
                    }
                }
            } catch (e: Exception) {
                summaryText = "Error: ${e.message ?: "Unknown error occurred"}"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            Box(modifier = Modifier.background(ThemeConfig.AppColors.getSurfaceColor(0))) {
                TopAppBar(
                    title = {
                        Text(
                            "AI Summarizer",
                            color = ThemeConfig.AppColors.creativity,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.navigateUp() },
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clip(CircleShape)
                                .background(ThemeConfig.AppColors.creativity.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ThemeConfig.AppColors.creativity
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { /* Optionally show info dialog */ },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(CircleShape)
                                .background(ThemeConfig.AppColors.creativity.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Summarize,
                                contentDescription = "Summarizer",
                                tint = ThemeConfig.AppColors.creativity
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ThemedColumnCard(
                    color = ThemeConfig.AppColors.creativity,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Summarize Your Study Material",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = ThemeConfig.AppColors.creativity
                    )

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Paste your text here",
                                color = ThemeConfig.AppColors.creativity
                            )
                        },
                        minLines = 5,
                        maxLines = 10,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.creativity,
                            focusedLabelColor = ThemeConfig.AppColors.creativity,
                            cursorColor = ThemeConfig.AppColors.creativity
                        )
                    )
                }
            }

            item {
                IconTitleCard(
                    title = "Summary Length",
                    icon = Icons.Filled.Summarize,
                    color = ThemeConfig.AppColors.memory
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryLengthOption(
                            title = "Short",
                            description = "Brief key points",
                            selected = summaryLength == "Short",
                            onClick = { summaryLength = "Short" },
                            color = shortColor,
                            modifier = Modifier.weight(1f)
                        )

                        SummaryLengthOption(
                            title = "Medium",
                            description = "Balanced summary",
                            selected = summaryLength == "Medium",
                            onClick = { summaryLength = "Medium" },
                            color = mediumColor,
                            modifier = Modifier.weight(1f)
                        )

                        SummaryLengthOption(
                            title = "Detailed",
                            description = "Comprehensive",
                            selected = summaryLength == "Detailed",
                            onClick = { summaryLength = "Detailed" },
                            color = detailedColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                TextIconButton(
                    text = if (isLoading) "Summarizing..." else "Summarize with AI",
                    icon = Icons.Filled.Summarize,
                    onClick = { summarizeText() },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.creativity,
                    enabled = !isLoading && inputText.isNotBlank()
                )
            }

            if (isLoading) {
                item {
                    SummarizerLoadingIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else if (summaryText.isNotBlank()) {
                item {
                    SummaryResultCard(
                        summaryText = summaryText,
                        relatedTopics = relatedTopics,
                        navController = navController,
                        coroutineScope = coroutineScope,
                        snackbarHostState = snackbarHostState,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    FeatureCard(
                        title = "AI-Powered Summarizer",
                        description = "Paste your study material above and click 'Summarize' to generate a concise summary optimized for UPSC preparation.",
                        icon = Icons.Filled.Summarize,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        color = ThemeConfig.AppColors.creativity
                    )
                }
            }
        }
    }
}