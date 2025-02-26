package com.example.upscmate.ui.utils

import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.*

/**
 * Common utilities for formatting values
 */
object FormatUtils {
    /**
     * Formats file size in human-readable format
     */
    fun formatFileSize(bytes: Long?): String {
        if (bytes == null) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format("%.1f MB", mb)
            kb >= 1.0 -> String.format("%.1f KB", kb)
            else -> String.format("%d bytes", bytes)
        }
    }
    
    /**
     * Format a date with a consistent format across API levels
     */
    fun formatDate(timestamp: Long, pattern: String = "MMM dd, yyyy"): String {
        return try {
            DateUtils.formatDateTime(
                null,
                timestamp,
                DateUtils.FORMAT_SHOW_DATE or
                DateUtils.FORMAT_SHOW_YEAR or
                DateUtils.FORMAT_ABBREV_MONTH
            )
        } catch (e: Exception) {
            // Fallback
            val formatter = SimpleDateFormat(pattern, Locale.getDefault())
            formatter.format(Date(timestamp))
        }
    }
    
    /**
     * Format time in 12-hour format
     */
    fun formatTime(timestamp: Long): String {
        return try {
            DateUtils.formatDateTime(
                null,
                timestamp,
                DateUtils.FORMAT_SHOW_TIME
            )
        } catch (e: Exception) {
            val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
            formatter.format(Date(timestamp))
        }
    }
    
    /**
     * Format relative time (e.g., "2 hours ago")
     */
    fun formatRelativeTime(timestamp: Long): String {
        return DateUtils.getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }
}