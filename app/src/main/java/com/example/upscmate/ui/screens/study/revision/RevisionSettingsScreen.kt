package com.example.upscmate.ui.screens.study.revision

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TimePicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

data class RevisionSettings(
    val intervalMultiplier: Float = 2.0f,
    val initialInterval: Int = 1,
    val minimumConfidence: Float = 0.7f,
    val enableReminders: Boolean = true,
    val reminderTime: String = "20:00",
    val useSpacedRepetition: Boolean = true,
    val adaptToPerformance: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionSettingsScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    var settings by remember { mutableStateOf(RevisionSettings()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Revision Settings",
                        color = ThemeConfig.AppColors.memory,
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
                            tint = ThemeConfig.AppColors.memory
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
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Spaced Repetition Section
            item {
                SettingsSection(
                    title = "Spaced Repetition",
                    icon = Icons.Default.Timer
                ) {
                    SettingsSwitchItem(
                        title = "Enable Spaced Repetition",
                        description = "Use scientifically proven spacing for better retention",
                        checked = settings.useSpacedRepetition,
                        onCheckedChange = { 
                            settings = settings.copy(useSpacedRepetition = it)
                        }
                    )
                    
                    if (settings.useSpacedRepetition) {
                        SettingsSliderItem(
                            title = "Interval Multiplier",
                            description = "How quickly intervals increase (2.0 recommended)",
                            value = settings.intervalMultiplier,
                            onValueChange = { 
                                settings = settings.copy(intervalMultiplier = it)
                            },
                            valueRange = 1.5f..3.0f,
                            steps = 6,
                            valueText = String.format("%.1fx", settings.intervalMultiplier)
                        )
                        
                        SettingsSliderItem(
                            title = "Minimum Confidence",
                            description = "Required confidence to increase interval",
                            value = settings.minimumConfidence,
                            onValueChange = { 
                                settings = settings.copy(minimumConfidence = it)
                            },
                            valueRange = 0.5f..0.9f,
                            steps = 4,
                            valueText = "${(settings.minimumConfidence * 100).toInt()}%"
                        )
                    }
                }
            }

            // Reminders Section
            item {
                SettingsSection(
                    title = "Reminders",
                    icon = Icons.Default.Notifications
                ) {
                    SettingsSwitchItem(
                        title = "Enable Reminders",
                        description = "Get notified when it's time to revise",
                        checked = settings.enableReminders,
                        onCheckedChange = { 
                            settings = settings.copy(enableReminders = it)
                        }
                    )
                    
                    if (settings.enableReminders) {
                        SettingsTimeItem(
                            title = "Reminder Time",
                            description = "When to send daily reminders",
                            time = settings.reminderTime,
                            onTimeChange = { 
                                settings = settings.copy(reminderTime = it)
                            }
                        )
                    }
                }
            }

            // Advanced Settings
            item {
                SettingsSection(
                    title = "Advanced",
                    icon = Icons.Default.Tune
                ) {
                    SettingsSwitchItem(
                        title = "Adapt to Performance",
                        description = "Automatically adjust intervals based on performance",
                        checked = settings.adaptToPerformance,
                        onCheckedChange = { 
                            settings = settings.copy(adaptToPerformance = it)
                        }
                    )
                }
            }

            // Recommendations
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Recommendations",
                            style = MaterialTheme.typography.titleMedium,
                            color = ThemeConfig.AppColors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        
                        RecommendationItem(
                            text = "Use a multiplier between 2.0-2.5 for optimal spacing",
                            icon = Icons.Default.TipsAndUpdates,
                            color = ThemeConfig.AppColors.special
                        )
                        
                        RecommendationItem(
                            text = "Set minimum confidence above 70% for better retention",
                            icon = Icons.Default.Psychology,
                            color = ThemeConfig.AppColors.energy
                        )
                        
                        RecommendationItem(
                            text = "Enable adaptive intervals for personalized learning",
                            icon = Icons.Default.AutoAwesome,
                            color = ThemeConfig.AppColors.creativity
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.memory
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = ThemeConfig.AppColors.textPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.textSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ThemeConfig.AppColors.memory,
                checkedTrackColor = ThemeConfig.AppColors.memory.copy(alpha = 0.5f),
                uncheckedThumbColor = ThemeConfig.AppColors.inactive,
                uncheckedTrackColor = ThemeConfig.AppColors.inactive.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun SettingsSliderItem(
    title: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueText: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ThemeConfig.AppColors.textPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.textSecondary
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                color = ThemeConfig.AppColors.memory,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = ThemeConfig.AppColors.memory,
                activeTrackColor = ThemeConfig.AppColors.memory,
                inactiveTrackColor = ThemeConfig.AppColors.memory.copy(alpha = 0.2f)
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTimeItem(
    title: String,
    description: String,
    time: String,
    onTimeChange: (String) -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = ThemeConfig.AppColors.textPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.textSecondary
            )
        }
        TextButton(
            onClick = { showTimePicker = true },
            colors = ButtonDefaults.textButtonColors(
                contentColor = ThemeConfig.AppColors.memory
            )
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (showTimePicker) {
        val timeComponents = time.split(":").map { it.toInt() }
        val initialHour = timeComponents[0]
        val initialMinute = timeComponents[1]
        
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute
        )

        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = {
                val newTime = String.format("%02d:%02d", 
                    timePickerState.hour, 
                    timePickerState.minute
                )
                onTimeChange(newTime)
                showTimePicker = false
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }
}

@Composable
private fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        text = { content() }
    )
}

@Composable
private fun RecommendationItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.textSecondary
        )
    }
}