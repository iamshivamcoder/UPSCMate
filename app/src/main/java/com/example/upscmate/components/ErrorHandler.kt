package com.example.upscmate.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * This file is deprecated. Please use ErrorView from CommonComponents.kt instead.
 * The ErrorMessage component has been consolidated into ErrorView for better consistency.
 */
@Deprecated(
    message = "Use ErrorView from CommonComponents instead",
    replaceWith = ReplaceWith(
        "ErrorView",
        "com.example.upscmate.components.ErrorView"
    ),
    level = DeprecationLevel.WARNING
)
@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    if (onRetry != null) {
        ErrorView(
            message = message,
            modifier = modifier,
            onRetry = onRetry
        )
    }
}