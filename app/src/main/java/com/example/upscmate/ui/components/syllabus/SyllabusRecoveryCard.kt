package com.example.upscmate.ui.components.syllabus

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.util.syllabus.SyllabusRecoveryUtil

/**
 * Reusable recovery card that can be added to any syllabus screen
 * when users are experiencing issues with missing topics.
 */
@Composable
fun SyllabusRecoveryCard(
    context: Context,
    viewModel: SyllabusViewModel,
    modifier: Modifier = Modifier,
    title: String = "🔄 Recover Missing Syllabus Data",
    subtitle: String = "Use this if topics are missing or progress shows 0/0"
) {
    SyllabusCard(
        title = title,
        subtitle = subtitle,
        progress = 0f,
        modifier = modifier.fillMaxWidth(),
        onClick = {
            // Show loading state
            viewModel.onEvent(SyllabusEvent.SetLoading(true, "Recovering syllabus data..."))
            
            // Call the recovery utility
            SyllabusRecoveryUtil.recoverSyllabusData(
                context = context,
                onComplete = { success ->
                    if (success) {
                        viewModel.onEvent(SyllabusEvent.SetMessage("Syllabus data recovered successfully. Refreshing..."))
                        viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson)
                        viewModel.onEvent(SyllabusEvent.RefreshTopics)
                    } else {
                        viewModel.onEvent(SyllabusEvent.SetError("Failed to recover syllabus data. Try again."))
                        viewModel.onEvent(SyllabusEvent.SetLoading(false))
                    }
                }
            )
        }
    )
}

/**
 * More aggressive recovery card that clears all syllabus data and reloads it
 * Only use this as a last resort when normal recovery fails
 */
@Composable
fun EmergencySyllabusRecoveryCard(
    context: Context,
    viewModel: SyllabusViewModel,
    modifier: Modifier = Modifier
) {
    SyllabusCard(
        title = "⚠️ Emergency Syllabus Recovery",
        subtitle = "Use this ONLY as a last resort. Will clear and reload ALL syllabus data.",
        progress = 0f,
        modifier = modifier.fillMaxWidth(),
        onClick = {
            // Show loading state
            viewModel.onEvent(SyllabusEvent.SetLoading(true, "Performing emergency syllabus recovery..."))
            
            // Call the clear and reload utility
            SyllabusRecoveryUtil.clearAndReloadSyllabusData(
                context = context,
                onComplete = { success ->
                    if (success) {
                        viewModel.onEvent(SyllabusEvent.SetMessage("Syllabus data completely rebuilt. Refreshing..."))
                        viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson)
                        viewModel.onEvent(SyllabusEvent.RefreshTopics)
                    } else {
                        viewModel.onEvent(SyllabusEvent.SetError("Emergency recovery failed. Please restart the app."))
                        viewModel.onEvent(SyllabusEvent.SetLoading(false))
                    }
                }
            )
        }
    )
}