@file:JvmName("StringUtils")
package com.example.upscmate.util

/**
 * Converts a string to Title Case format
 * Example: "who was vijaya laksh" → "Who Was Vijaya Laksh"
 */
fun String.toTitleCase(): String {
    return this.split(" ").joinToString(" ") { word ->
        if (word.isNotEmpty()) word.first().uppercase() + word.drop(1).lowercase() else ""
    }
}