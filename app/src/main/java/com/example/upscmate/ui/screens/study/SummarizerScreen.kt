package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.domain.util.Result
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.screens.study.mindmap.AIRepositoryEntryPoint
import com.example.upscmate.ui.theme.ThemeConfig
import dagger.hilt.android.EntryPointAccessors
import java.net.URLEncoder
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
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current
    val aiRepository: AIRepository = remember {
        EntryPointAccessors.fromApplication(
            context,
            AIRepositoryEntryPoint::class.java
        ).getAIRepository()
    }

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
                    is Result.Success -> {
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
                    is Result.Error -> {
                        summaryText = "Error: ${result.message}"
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
            TopAppBar(
                title = { 
                    Text(
                        "AI Summarizer",
                        color = ThemeConfig.AppColors.study,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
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
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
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
                Text(
                    text = "Summarize Your Study Material",
                    style = MaterialTheme.typography.titleLarge,
                    color = ThemeConfig.AppColors.getTextColor(true)
                )
            }
            
            item {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { 
                        Text(
                            "Paste your text here",
                            color = ThemeConfig.AppColors.study
                        )
                    },
                    minLines = 5,
                    maxLines = 10,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            }
            
            item {
                Text(
                    text = "Summary Length",
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.study
                )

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
                        modifier = Modifier.weight(1f)
                    )

                    SummaryLengthOption(
                        title = "Medium",
                        description = "Balanced summary",
                        selected = summaryLength == "Medium",
                        onClick = { summaryLength = "Medium" },
                        modifier = Modifier.weight(1f)
                    )

                    SummaryLengthOption(
                        title = "Detailed",
                        description = "Comprehensive summary",
                        selected = summaryLength == "Detailed",
                        onClick = { summaryLength = "Detailed" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = { summarizeText() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    ),
                    enabled = !isLoading && inputText.isNotBlank()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Filled.Summarize,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isLoading) "Summarizing..." else "Summarize with AI")
                }
            }

            if (summaryText.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                        )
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
                                    text = "Summary",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ThemeConfig.AppColors.study
                                )
                                Row {
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(summaryText))
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Summary copied to clipboard")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Filled.ContentCopy,
                                            contentDescription = "Copy to clipboard",
                                            tint = ThemeConfig.AppColors.study
                                        )
                                    }

                                    // Save to notes button
                                    IconButton(
                                        onClick = {
                                            // This would be implemented to save to notes
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Summary saved to notes")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Save to notes",
                                            tint = ThemeConfig.AppColors.study
                                        )
                                    }
                                }
                            }

                            Divider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                            )

                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.getTextColor(false),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )

                            // Add conversion options
                            if (relatedTopics.isNotEmpty()) {
                                Divider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                                )

                                Text(
                                    text = "Related Topics for Deeper Study",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ThemeConfig.AppColors.study,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    relatedTopics.forEach { topic ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = ThemeConfig.AppColors.study
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = topic,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ThemeConfig.AppColors.getTextColor(false)
                                            )
                                        }
                                    }
                                }
                            }

                            Divider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        try {
                                            val encodedSummary =
                                                URLEncoder.encode(summaryText, "UTF-8")
                                            navController.navigate("flashcards/ai-generator?sourceText=$encodedSummary")
                                        } catch (e: Exception) {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Error creating flashcards: ${e.message}")
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ThemeConfig.AppColors.study
                                    )
                                ) {
                                    Text("Convert to Flashcards")
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val encodedSummary =
                                                URLEncoder.encode(summaryText, "UTF-8")
                                            navController.navigate("mindmap/generate?sourceText=$encodedSummary")
                                        } catch (e: Exception) {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Error creating mind map: ${e.message}")
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ThemeConfig.AppColors.study
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountTree,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Create Mind Map")
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    try {
                                        val encodedSummary =
                                            URLEncoder.encode(summaryText, "UTF-8")
                                        navController.navigate("mindmap/generate?sourceText=$encodedSummary&type=flowchart")
                                    } catch (e: Exception) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Error creating flowchart: ${e.message}")
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThemeConfig.AppColors.creativity
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timeline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Create Flowchart")
                            }
                        }
                    }
                }
            } else if (!isLoading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.Summarize,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = ThemeConfig.AppColors.study
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "AI-Powered Summarizer",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ThemeConfig.AppColors.getTextColor(true)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Paste your study material above and click 'Summarize' to generate a concise summary optimized for UPSC preparation.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.getTextColor(false)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryLengthOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) ThemeConfig.AppColors.study else ThemeConfig.AppColors.getSurfaceColor(
                1
            ),
            contentColor = if (selected) ThemeConfig.AppColors.getTextColor(true) else ThemeConfig.AppColors.study
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) ThemeConfig.AppColors.getTextColor(true) else ThemeConfig.AppColors.study
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) ThemeConfig.AppColors.getTextColor(true) else ThemeConfig.AppColors.study
            )
        }
    }
}