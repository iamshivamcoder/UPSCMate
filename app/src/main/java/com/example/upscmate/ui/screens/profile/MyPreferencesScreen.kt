package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.LocalThemeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPreferencesScreen(navController: NavController) {
    val themeState = LocalThemeState.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Preferences") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                PreferenceSection(title = "App Preferences") {
                    // Theme Preference
                    PreferenceItem(
                        icon = Icons.Default.DarkMode,
                        title = "Theme",
                        subtitle = if (themeState.isDarkMode) "Dark Mode" else "Light Mode"
                    ) {
                        Switch(
                            checked = themeState.isDarkMode,
                            onCheckedChange = { themeState.toggleTheme() }
                        )
                    }

                    // Language Preference
                    var selectedLanguage by remember { mutableStateOf("English") }
                    PreferenceItem(
                        icon = Icons.Default.Language,
                        title = "Language",
                        subtitle = selectedLanguage
                    ) {
                        TextButton(onClick = { /* Show language picker */ }) {
                            Text("Change")
                        }
                    }
                }
            }

            item {
                PreferenceSection(title = "UPSC Preferences") {
                    // Exam Target
                    PreferenceItem(
                        icon = Icons.Default.Assignment,
                        title = "Exam Target",
                        subtitle = "UPSC CSE 2025"
                    ) {
                        TextButton(onClick = { /* Show year picker */ }) {
                            Text("Change")
                        }
                    }

                    // Optional Subject
                    PreferenceItem(
                        icon = Icons.Default.School,
                        title = "Optional Subject",
                        subtitle = "Not Selected"
                    ) {
                        TextButton(onClick = { /* Show subject picker */ }) {
                            Text("Select")
                        }
                    }

                    // Study Goals
                    PreferenceItem(
                        icon = Icons.Default.Grade,
                        title = "Study Goals",
                        subtitle = "Daily study targets and reminders"
                    ) {
                        IconButton(onClick = { /* Open goals settings */ }) {
                            Icon(Icons.Default.ChevronRight, "Open")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            content()
        }
    }
}

@Composable
private fun PreferenceItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    action: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        action()
    }
}