package com.example.upscmate.ui.screens.study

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.data.repository.firestore.SessionStats
import com.example.upscmate.util.Resource

@Composable
fun StudyStatsDialog(
    viewModel: StudySessionViewModel,
    onDismiss: () -> Unit
) {
    val stats by viewModel.sessionStats.collectAsState()
    val todaysSessions by viewModel.todaysSessions.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Study Statistics",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Overall Stats
                item {
                    when (stats) {
                        is Resource.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is Resource.Success -> {
                            val sessionStats = (stats as Resource.Success<SessionStats>).data
                            OverallStatsSection(sessionStats)
                        }
                        is Resource.Error -> {
                            Text(
                                text = "Failed to load stats: ${(stats as Resource.Error<*>).message}",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        null -> {
                            Text("No stats available")
                        }
                    }
                }

                // Today's Sessions
                item {
                    Text(
                        text = "Today's Sessions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    when (todaysSessions) {
                        is Resource.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is Resource.Success -> {
                            val sessions = (todaysSessions as Resource.Success<List<FirestoreStudySession>>).data
                            if (sessions.isEmpty()) {
                                Text("No sessions recorded today")
                            } else {
                                TodaysSessionsList(sessions)
                            }
                        }
                        is Resource.Error -> {
                            Text(
                                text = "Failed to load sessions: ${(todaysSessions as Resource.Error<*>).message}",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        null -> {
                            Text("No sessions available")
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun OverallStatsSection(stats: SessionStats) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Overall Stats",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        StatRow("Total Sessions", stats.totalSessions.toString())
        StatRow("Completed Sessions", stats.completedSessions.toString())
        StatRow("Total Study Time", "${stats.totalDurationMinutes} minutes")
        StatRow("Average Session Duration", "${stats.averageDurationMinutes} minutes")
        StatRow("Targets Achieved", stats.targetAchievedCount.toString())
        
        if (stats.typeDistribution.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Session Types",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            stats.typeDistribution.forEach { (type, count) ->
                StatRow(type.name.lowercase().replaceFirstChar { it.uppercase() }, count.toString())
            }
        }
    }
}

@Composable
private fun TodaysSessionsList(sessions: List<FirestoreStudySession>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        sessions.forEach { session ->
            Card(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${session.subject} - ${session.topic}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${session.durationMinutes} minutes",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (session.notes.isNotEmpty()) {
                        Text(
                            text = session.notes,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = session.studyType.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = if (session.targetAchieved) "Target Achieved" else "In Progress",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (session.targetAchieved) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label)
        Text(text = value, fontWeight = FontWeight.Medium)
    }
}