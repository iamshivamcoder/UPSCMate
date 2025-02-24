package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummarizerScreen(
    navController: NavController
) {
    var inputText by remember { mutableStateOf("") }
    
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
        }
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
                    onClick = { /* TODO: Implement summarization */ },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Icon(
                        Icons.Default.Summarize,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Summarize")
                }
            }
            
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
                            Icons.Default.Summarize,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = ThemeConfig.AppColors.study
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Coming Soon!",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = ThemeConfig.AppColors.getTextColor(true)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "We're working on integrating AI-powered summarization capabilities to help you study more effectively.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.getTextColor(false)
                        )
                    }
                }
            }
        }
    }
}