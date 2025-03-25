@file:JvmName("StringUtils")
package com.example.upscmate.util

/**
 * Converts a string to Title Case format
 * Example: "who was vijaya laksh" → "Who Was Vijaya Laksh"
 * 
 * @return The string in title case format
 */
fun String.toTitleCase(): String {
    // List of words that should remain lowercase unless at the beginning
    val minorWords = setOf("a", "an", "the", "and", "but", "or", "for", "nor", 
                         "on", "at", "to", "from", "by", "in", "of")
                         
    return this.split(" ").mapIndexed { index, word ->
        when {
            word.isEmpty() -> ""
            index == 0 || !minorWords.contains(word.lowercase()) -> 
                word.first().uppercase() + word.drop(1).lowercase()
            else -> word.lowercase()
        }
    }.joinToString(" ")
}