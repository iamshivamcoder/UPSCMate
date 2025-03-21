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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Summarize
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
import com.example.upscmate.ui.screens.study.mindmap.AIRepositoryEntryPoint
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

        coroutineScope.launch {
            try {
                val prompt = """
                    As a UPSC exam coach, create a concise and comprehensive summary of the following text. 
                    The summary should:
                    - Highlight the key points and main ideas
                    - Organize information in a logical structure
                    - Include relevant facts, dates, and concepts important for UPSC exams
                    - Be clear and easy to understand
                    - Maintain the essential information while being significantly shorter than the original
                    
                    Text to summarize:
                    $inputText
                """.trimIndent()

                val result = aiRepository.askUPSCQuestion(prompt)
                when (result) {
                    is Result.Success -> {
                        summaryText = result.data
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
                    Text(if (isLoading) "Summarizing..." else "Summarize")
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