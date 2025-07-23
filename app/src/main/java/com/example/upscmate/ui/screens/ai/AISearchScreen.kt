package com.example.upscmate.ui.screens.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.upscmate.ui.components.common.FeatureCard
import com.example.upscmate.ui.components.common.ThemedColumnCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.ai.AISearchViewModel
import com.halilibo.richtext.markdown.Markdown
import com.halilibo.richtext.ui.material3.Material3RichText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AISearchScreen(
    viewModel: AISearchViewModel = hiltViewModel(),
    navigateBack: () -> Unit
) {
    val searchState by viewModel.searchState.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val focusManager = LocalFocusManager.current
    
    val searchColor = ThemeConfig.AppColors.memory
    val surfaceColor = ThemeConfig.AppColors.getSurfaceColor(0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "AI Search Assistant",
                        color = searchColor,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = searchColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surfaceColor,
                    titleContentColor = searchColor
                ),
                actions = {
                    // AI Assistant Icon
                    IconButton(
                        onClick = { /* Optional: Show AI info dialog */ },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(CircleShape)
                            .background(searchColor.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = "AI Assistant",
                            tint = searchColor
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Search Box
            ThemedColumnCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                color = searchColor
            ) {
                Text(
                    text = "Ask any UPSC-related question",
                    style = MaterialTheme.typography.titleMedium,
                    color = searchColor,
                    fontWeight = FontWeight.Medium
                )
                
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::updateSearchQuery,
                    label = { Text("Search UPSC topics") },
                    placeholder = { Text("e.g., Indian Constitution features") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = searchColor
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = viewModel::clearSearch) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear",
                                    tint = searchColor
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            viewModel.search()
                            focusManager.clearFocus()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = searchColor,
                        focusedLabelColor = searchColor,
                        cursorColor = searchColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
                
                Button(
                    onClick = {
                        viewModel.search()
                        focusManager.clearFocus()
                    },
                    enabled = query.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = searchColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = searchColor.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(text = if (query.isEmpty()) "Enter a query to search" else "Search")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Results Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                when (searchState) {
                    is AISearchViewModel.AISearchState.Initial -> {
                        SuggestionsGrid(
                            modifier = Modifier.fillMaxWidth(),
                            onSuggestionClick = { suggestion ->
                                viewModel.updateSearchQuery(suggestion)
                                viewModel.search()
                                focusManager.clearFocus()
                            }
                        )
                    }
                    
                    is AISearchViewModel.AISearchState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = searchColor
                            )
                        }
                    }
                    
                    is AISearchViewModel.AISearchState.Success -> {
                        val response = (searchState as AISearchViewModel.AISearchState.Success).response
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                            )
                        ) {
                            Material3RichText(
                                modifier = Modifier
                                    .padding(16.dp)
                                    // Setting a fixed height for the content to be scrollable
                                    .height(500.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                // Render the response as markdown for better formatting
                                Markdown(response)
                            }
                        }
                    }
                    
                    is AISearchViewModel.AISearchState.Error -> {
                        val errorMessage = (searchState as AISearchViewModel.AISearchState.Error).message
                        ThemedColumnCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            color = ThemeConfig.AppColors.important
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Error,
                                    contentDescription = "Error",
                                    tint = ThemeConfig.AppColors.important,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = errorMessage,
                                    color = ThemeConfig.AppColors.important,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionsGrid(
    modifier: Modifier = Modifier,
    onSuggestionClick: (String) -> Unit
) {
    val studyColor = ThemeConfig.AppColors.study
    val expertColor = ThemeConfig.AppColors.expert
    val creativeColor = ThemeConfig.AppColors.creativity
    val importantColor = ThemeConfig.AppColors.important
    
    Column(modifier = modifier.padding(8.dp)) {
        Text(
            text = "Try these example queries:",
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.memory,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        SuggestionRow(
            title = "Constitution Features",
            description = "Explain key features of Indian Constitution",
            icon = Icons.Filled.Search,
            color = studyColor,
            onClick = { onSuggestionClick("Explain key features of Indian Constitution") }
        )
        
        SuggestionRow(
            title = "1857 Revolt",
            description = "Important events of the 1857 revolt",
            icon = Icons.Filled.Search,
            color = expertColor,
            onClick = { onSuggestionClick("Important events of the 1857 revolt") }
        )
        
        SuggestionRow(
            title = "Water Policy",
            description = "Summarize India's water policy framework",
            icon = Icons.Filled.Search,
            color = creativeColor,
            onClick = { onSuggestionClick("Summarize India's water policy framework") }
        )
        
        SuggestionRow(
            title = "Environmental Impact",
            description = "Create notes on Environmental Impact Assessment",
            icon = Icons.Filled.Search,
            color = importantColor,
            onClick = { onSuggestionClick("Create notes on Environmental Impact Assessment") }
        )
    }
}

@Composable
private fun SuggestionRow(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FeatureCard(
        title = title,
        description = description,
        icon = icon,
        onClick = onClick,
        modifier = modifier.padding(vertical = 4.dp),
        color = color
    )
}