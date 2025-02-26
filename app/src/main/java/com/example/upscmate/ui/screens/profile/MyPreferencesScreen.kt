package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.clickable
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
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.ThemeType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPreferencesScreen(navController: NavController) {
    var showThemeDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "My Preferences",
                        color = ThemeConfig.AppColors.focus,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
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
                        subtitle = when (ThemeConfig.currentTheme) {
                            ThemeType.LIGHT -> "Light Theme"
                            ThemeType.DARK -> "Dark Theme"
                            ThemeType.SYSTEM -> "System Default"
                        },
                        iconTint = ThemeConfig.AppColors.focus,
                        textColor = ThemeConfig.AppColors.textPrimary,
                        subtitleColor = ThemeConfig.AppColors.textSecondary
                    ) {
                        IconButton(onClick = { showThemeDialog = true }) {
                            Icon(
                                Icons.Default.DarkMode,
                                contentDescription = "Change Theme",
                                tint = ThemeConfig.AppColors.focus
                            )
                        }
                    }

                    // Language Preference
                    var selectedLanguage by remember { mutableStateOf("English") }
                    PreferenceItem(
                        icon = Icons.Default.Language,
                        title = "Language",
                        subtitle = selectedLanguage,
                        iconTint = ThemeConfig.AppColors.creativity,
                        textColor = ThemeConfig.AppColors.textPrimary,
                        subtitleColor = ThemeConfig.AppColors.textSecondary
                    ) {
                        TextButton(
                            onClick = { /* Show language picker */ },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ThemeConfig.AppColors.creativity
                            )
                        ) {
                            Text("Change")
                        }
                    }

                    // Eye Comfort Mode
                    PreferenceItem(
                        icon = Icons.Default.RemoveRedEye,
                        title = "Eye Comfort",
                        subtitle = if (ThemeConfig.isEyeComfortMode) "Enabled" else "Disabled",
                        iconTint = ThemeConfig.AppColors.success,
                        textColor = ThemeConfig.AppColors.textPrimary,
                        subtitleColor = ThemeConfig.AppColors.textSecondary
                    ) {
                        Switch(
                            checked = ThemeConfig.isEyeComfortMode,
                            onCheckedChange = { ThemeConfig.isEyeComfortMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ThemeConfig.AppColors.success,
                                checkedTrackColor = ThemeConfig.AppColors.success.copy(alpha = 0.5f),
                                uncheckedThumbColor = ThemeConfig.AppColors.inactive,
                                uncheckedTrackColor = ThemeConfig.AppColors.inactive.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }

            item {
                PreferenceSection(title = "UPSC Preferences") {
                    // Exam Target
                    PreferenceItem(
                        icon = Icons.Default.Assignment,
                        title = "Exam Target",
                        subtitle = "UPSC CSE 2025",
                        iconTint = ThemeConfig.AppColors.analysis,
                        textColor = ThemeConfig.AppColors.textPrimary,
                        subtitleColor = ThemeConfig.AppColors.textSecondary
                    ) {
                        TextButton(
                            onClick = { /* Show year picker */ },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ThemeConfig.AppColors.analysis
                            )
                        ) {
                            Text("Change")
                        }
                    }

                    // Optional Subject
                    PreferenceItem(
                        icon = Icons.Default.School,
                        title = "Optional Subject",
                        subtitle = "Not Selected",
                        iconTint = ThemeConfig.AppColors.study,
                        textColor = ThemeConfig.AppColors.textPrimary,
                        subtitleColor = ThemeConfig.AppColors.textSecondary
                    ) {
                        TextButton(
                            onClick = { /* Show subject picker */ },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ThemeConfig.AppColors.study
                            )
                        ) {
                            Text("Select")
                        }
                    }

                    // Study Goals
                    PreferenceItem(
                        icon = Icons.Default.Grade,
                        title = "Study Goals",
                        subtitle = "Daily study targets and reminders",
                        iconTint = ThemeConfig.AppColors.important,
                        textColor = ThemeConfig.AppColors.textPrimary,
                        subtitleColor = ThemeConfig.AppColors.textSecondary
                    ) {
                        IconButton(onClick = { /* Open goals settings */ }) {
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = "Open",
                                tint = ThemeConfig.AppColors.important
                            )
                        }
                    }
                }
            }
        }
    }
    
    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { 
                Text(
                    "Choose Theme",
                    color = ThemeConfig.AppColors.focus,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeOption(
                        title = "Light Theme",
                        selected = ThemeConfig.currentTheme == ThemeType.LIGHT,
                        onClick = {
                            ThemeConfig.currentTheme = ThemeType.LIGHT
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        title = "Dark Theme",
                        selected = ThemeConfig.currentTheme == ThemeType.DARK,
                        onClick = {
                            ThemeConfig.currentTheme = ThemeType.DARK
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        title = "System Default",
                        selected = ThemeConfig.currentTheme == ThemeType.SYSTEM,
                        onClick = {
                            ThemeConfig.currentTheme = ThemeType.SYSTEM
                            showThemeDialog = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showThemeDialog = false },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeConfig.AppColors.focus
                    )
                ) {
                    Text("Cancel")
                }
            },
            containerColor = ThemeConfig.AppColors.getSurfaceColor(2),
            titleContentColor = ThemeConfig.AppColors.focus,
            textContentColor = ThemeConfig.AppColors.textPrimary
        )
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
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp),
                color = ThemeConfig.AppColors.focus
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
    iconTint: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    subtitleColor: androidx.compose.ui.graphics.Color,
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
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = textColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor
            )
        }
        action()
    }
}

@Composable
private fun ThemeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = ThemeConfig.AppColors.focus,
                unselectedColor = ThemeConfig.AppColors.inactive
            )
        )
        Text(
            title,
            color = ThemeConfig.AppColors.textPrimary
        )
    }
}