package com.example.upscmate.ui.screens.study.revision

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import java.util.Locale
import kotlin.math.roundToInt

private const val REVISION_PREFS = "revision_settings_prefs"

data class RevisionSettings(
    val intervalMultiplier: Float = 2.0f,
    val initialInterval: Int = 1,
    val minimumConfidence: Float = 0.7f,
    val enableReminders: Boolean = true,
    val reminderTime: String = "20:00",
    val useSpacedRepetition: Boolean = true,
    val adaptToPerformance: Boolean = true
)

private fun loadRevisionSettings(context: Context): RevisionSettings {
    val prefs = context.getSharedPreferences(REVISION_PREFS, Context.MODE_PRIVATE)
    return RevisionSettings(
        intervalMultiplier = prefs.getFloat("interval_multiplier", 2.0f).coerceIn(1.5f, 3.0f),
        initialInterval = prefs.getInt("initial_interval", 1).coerceAtLeast(1),
        minimumConfidence = prefs.getFloat("minimum_confidence", 0.7f).coerceIn(0.5f, 0.9f),
        enableReminders = prefs.getBoolean("enable_reminders", true),
        reminderTime = prefs.getString("reminder_time", "20:00") ?: "20:00",
        useSpacedRepetition = prefs.getBoolean("use_spaced_repetition", true),
        adaptToPerformance = prefs.getBoolean("adapt_to_performance", true)
    )
}

private fun saveRevisionSettings(context: Context, settings: RevisionSettings) {
    context.getSharedPreferences(REVISION_PREFS, Context.MODE_PRIVATE).edit {
        putFloat("interval_multiplier", settings.intervalMultiplier)
        putInt("initial_interval", settings.initialInterval)
        putFloat("minimum_confidence", settings.minimumConfidence)
        putBoolean("enable_reminders", settings.enableReminders)
        putString("reminder_time", settings.reminderTime)
        putBoolean("use_spaced_repetition", settings.useSpacedRepetition)
        putBoolean("adapt_to_performance", settings.adaptToPerformance)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionSettingsScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(loadRevisionSettings(context)) }

    fun updateSettings(newSettings: RevisionSettings) {
        settings = newSettings
        saveRevisionSettings(context, newSettings)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Revision Settings",
                        color = ThemeConfig.AppColors.memory,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SettingsSection(title = "Spaced Repetition", icon = Icons.Default.Timer) {
                    SettingsSwitchItem(
                        title = "Enable Spaced Repetition",
                        description = "Use scientifically proven spacing for better retention",
                        checked = settings.useSpacedRepetition,
                        onCheckedChange = { updateSettings(settings.copy(useSpacedRepetition = it)) }
                    )

                    if (settings.useSpacedRepetition) {
                        SettingsSliderItem(
                            title = "Interval Multiplier",
                            description = "How quickly intervals increase (2.0 recommended)",
                            value = settings.intervalMultiplier,
                            onValueChange = { raw ->
                                val snapped = ((raw * 4f).roundToInt() / 4f).coerceIn(1.5f, 3.0f)
                                updateSettings(settings.copy(intervalMultiplier = snapped))
                            },
                            valueRange = 1.5f..3.0f,
                            steps = 5,
                            valueText = String.format(Locale.US, "%.2fx", settings.intervalMultiplier)
                        )

                        SettingsSliderItem(
                            title = "Minimum Confidence",
                            description = "Required confidence to increase interval",
                            value = settings.minimumConfidence,
                            onValueChange = { raw ->
                                val snapped = ((raw * 10f).roundToInt() / 10f).coerceIn(0.5f, 0.9f)
                                updateSettings(settings.copy(minimumConfidence = snapped))
                            },
                            valueRange = 0.5f..0.9f,
                            steps = 3,
                            valueText = "${(settings.minimumConfidence * 100).roundToInt()}%"
                        )
                    }
                }
            }

            item {
                SettingsSection(title = "Reminders", icon = Icons.Default.Notifications) {
                    SettingsSwitchItem(
                        title = "Enable Reminders",
                        description = "Get notified when it's time to revise",
                        checked = settings.enableReminders,
                        onCheckedChange = { updateSettings(settings.copy(enableReminders = it)) }
                    )

                    if (settings.enableReminders) {
                        SettingsTimeItem(
                            title = "Reminder Time",
                            description = "When to send daily reminders",
                            time = settings.reminderTime,
                            onTimeChange = { updateSettings(settings.copy(reminderTime = it)) }
                        )
                    }
                }
            }

            item {
                SettingsSection(title = "Advanced", icon = Icons.Default.Tune) {
                    SettingsSwitchItem(
                        title = "Adapt to Performance",
                        description = "Automatically adjust intervals based on performance",
                        checked = settings.adaptToPerformance,
                        onCheckedChange = { updateSettings(settings.copy(adaptToPerformance = it)) }
                    )
                }
            }

            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Recommendations",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        RecommendationItem(
                            text = "Use a multiplier between 2.0–2.5 for optimal spacing",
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
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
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
                Icon(imageVector = icon, contentDescription = null, tint = ThemeConfig.AppColors.memory)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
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
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ThemeConfig.AppColors.memory,
                checkedTrackColor = ThemeConfig.AppColors.memory.copy(alpha = 0.35f)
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
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(
            onClick = { showTimePicker = true },
            colors = ButtonDefaults.textButtonColors(contentColor = ThemeConfig.AppColors.memory)
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (showTimePicker) {
        val parts = time.split(":")
        val initialHour = (parts.getOrNull(0)?.toIntOrNull() ?: 20).coerceIn(0, 23)
        val initialMinute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeChange(String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute))
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@Composable
private fun RecommendationItem(
    text: String,
    icon: ImageVector,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}