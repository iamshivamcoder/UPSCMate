package com.example.upscmate.util.core

import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.concurrent.TimeUnit
import java.util.Locale
import java.util.TimeZone
import java.util.Locale

/**
* Utilities for time and date formatting operations
*/
object TimeUtils {
   // Original TimeUtils functionality
   /**
    * Formats seconds into MM:SS format
    */
   fun formatTime(seconds: Int): String {
       val minutes = seconds / 60
       val remainingSeconds = seconds % 60
       return "%02d:%02d".format(minutes, remainingSeconds)
   }
   
   // Moved from FormatUtils
   /**
    * Format a timestamp as a date with a consistent format across API levels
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