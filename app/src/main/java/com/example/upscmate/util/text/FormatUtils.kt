package com.example.upscmate.util.text

import java.text.NumberFormat
import java.util.Date
import java.util.UUID
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.Currency

/**
 * Common utilities for formatting text values
 */
object FormatUtils {
   /**
    * Formats a percentage with the given precision
    */
   fun formatPercentage(value: Float, precision: Int = 1): String {
       return String.format("%.${precision}f%%", value * 100)
   }
   
   /**
    * Format a number with commas as thousands separators
    */
   fun formatNumber(number: Int): String {
       return NumberFormat.getNumberInstance(Locale.getDefault()).format(number)
   }
   
   /**
    * Format a number with commas as thousands separators
    */
   fun formatNumber(number: Long): String {
       return NumberFormat.getNumberInstance(Locale.getDefault()).format(number)
   }
   
   /**
    * Format currency based on the device's locale
    */
   fun formatCurrency(amount: Double, currencyCode: String = "INR"): String {
       val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
       format.currency = Currency.getInstance(currencyCode)
       return format.format(amount)
   }
   
   /**
    * Format a score as a fraction
    */
   fun formatScore(correct: Int, total: Int): String {
       return "$correct/$total"
   }
   
   /**
    * Format duration in milliseconds to HH:MM:SS format
    */
   fun formatDuration(millis: Long): String {
       val hours = millis / (1000 * 60 * 60)
       val minutes = millis % (1000 * 60 * 60) / (1000 * 60)
       val seconds = millis % (1000 * 60) / 1000
       
       return if (hours > 0) {
           String.format("%02d:%02d:%02d", hours, minutes, seconds)
       } else {
           String.format("%02d:%02d", minutes, seconds)
       }
   }
}