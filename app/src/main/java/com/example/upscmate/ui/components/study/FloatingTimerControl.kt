package com.example.upscmate.ui.components.study.pomodoro

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * A floating timer control component that can be used to display and control the timer state.
 *
 * @param isPaused Whether the timer is paused
 * @param sessionType The type of session (e.g., "Focus", "Break")
 * @param remainingTime The formatted remaining time to display
 * @param onToggle Callback for when the timer control is toggled
 * @param modifier Optional modifier for the control
 */
@Composable
fun FloatingTimerControl(
    isPaused: Boolean,
    sessionType: String,
    remainingTime: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    if (isPaused) 
                        Icons.Default.PlayArrow 
                    else 
                        Icons.Default.Pause,
                    contentDescription = if (isPaused) "Resume" else "Pause",
                    tint = ThemeConfig.AppColors.textSecondary
                )
            }

            Text(
                text = remainingTime,
                style = MaterialTheme.typography.titleMedium,
                color = if (sessionType == "Break") 
                    ThemeConfig.AppColors.success 
                else 
                    ThemeConfig.AppColors.focus,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sessionType,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.textSecondary
            )
        }
    }
}