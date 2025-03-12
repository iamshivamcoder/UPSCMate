package com.example.upscmate.util.syllabus

import android.content.Context
import android.util.Log
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.time.OffsetDateTime

/**
 * Utility for converting legacy syllabus JSON files to the new attribute-based format.
 * This is intended to be used as a one-time migration tool.
 */
object SyllabusFormatConverter {
    private const val TAG = "SyllabusConverter"
    
    private val gson = GsonBuilder().setPrettyPrinting().create()

    /**
     * Convert a syllabus JSON file from the old format to the new format
     * @param context Android context
     * @param inputAssetPath Path to the input JSON file in assets
     * @param outputFilePath Path where the output JSON file should be written
     * @return true if conversion was successful, false otherwise
     */
    fun convertSyllabusFile(context: Context, inputAssetPath: String, outputFilePath: String): Boolean {
        try {
            Log.d(TAG, "Starting conversion of: $inputAssetPath")
            
            // Read the input JSON from assets
            Log.d(TAG, "Reading input JSON from assets")
            val inputJson = readJsonFromAssets(context, inputAssetPath)
            Log.d(TAG, "Successfully read input JSON with ${inputJson.entrySet().size} top-level entries")
            
            // Convert to the new format
            Log.d(TAG, "Converting to new format")
            val outputJson = convertToNewFormat(inputJson)
            Log.d(TAG, "Conversion complete with ${outputJson.entrySet().size} top-level entries")
            
            // Write the output JSON to a file
            Log.d(TAG, "Writing output to: $outputFilePath")
            val outputFile = File(context.filesDir, outputFilePath)
            outputFile.parentFile?.let { parentFile ->
                if (!parentFile.exists()) {
                    Log.d(TAG, "Creating parent directory: ${parentFile.absolutePath}")
                    parentFile.mkdirs()
                }
            }

            FileWriter(outputFile).use { writer ->
                gson.toJson(outputJson, writer)
            }
            
            Log.i(TAG, "Successfully converted $inputAssetPath to $outputFilePath")
            Log.d(TAG, "Output file path: ${File(context.filesDir, outputFilePath).absolutePath}")
            
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error converting syllabus file $inputAssetPath: ${e.message}", e)
            return false
        }
    }
    
    /**
     * Read a JSON file from assets
     * @param context Android context
     * @param assetPath Path to the JSON file in assets
     * @return JsonObject representing the file contents
     * @throws IOException if the file cannot be read
     */
    @Throws(IOException::class)
    private fun readJsonFromAssets(context: Context, assetPath: String): JsonObject {
        try {
            context.assets.open(assetPath).use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    val jsonElement = JsonParser.parseReader(reader)
                    if (jsonElement.isJsonObject) {
                        return jsonElement.asJsonObject
                    } else {
                        Log.e(TAG, "JSON at path $assetPath is not a valid JSON object")
                        throw IOException("Invalid JSON format: Not a JSON object")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading JSON from assets at path $assetPath: ${e.message}")
            throw IOException("Failed to read JSON file: ${e.message}", e)
        }
    }
    
    /**
     * Convert a JSON object from the old format to the new format
     * @param oldFormat JSON object in the old format
     * @return JSON object in the new format
     */
    private fun convertToNewFormat(oldFormat: JsonObject): JsonObject {
        val newFormat = JsonObject()
        
        // Copy all top-level properties
        for ((key, value) in oldFormat.entrySet()) {
            when (key) {
                // Update version to indicate new format
                "version" -> newFormat.addProperty("version", "2.0.0")
                // Update lastUpdated to current date
                "lastUpdated" -> newFormat.addProperty("lastUpdated", getCurrentIsoDate())
                // Process subjects array specially
                "subjects" -> {
                    val newSubjects = convertSubjects(oldFormat.getAsJsonArray("subjects"))
                    newFormat.add("subjects", newSubjects)
                }
                // Copy all other properties as-is
                else -> newFormat.add(key, value)
            }
        }
        
        return newFormat
    }
    
    /**
     * Convert an array of subjects from the old format to the new format
     * @param oldSubjects JsonArray of subjects in the old format
     * @return JsonArray of subjects in the new format
     */
    private fun convertSubjects(oldSubjects: JsonArray): JsonArray {
        val newSubjects = JsonArray()
        
        for (subjectElement in oldSubjects) {
            val oldSubject = subjectElement.asJsonObject
            val newSubject = JsonObject()
            
            // Copy basic subject properties
            for ((key, value) in oldSubject.entrySet()) {
                if (key != "subSubjects") {
                    newSubject.add(key, value)
                }
            }
            
            // Process subSubjects specially
            if (oldSubject.has("subSubjects")) {
                val oldSubSubjects = oldSubject.getAsJsonArray("subSubjects")
                val newSubSubjects = convertSubSubjects(oldSubSubjects)
                newSubject.add("subSubjects", newSubSubjects)
            } else {
                newSubject.add("subSubjects", JsonArray())
            }
            
            newSubjects.add(newSubject)
        }
        
        return newSubjects
    }
    
    /**
     * Convert an array of sub-subjects from the old format to the new format
     * @param oldSubSubjects JsonArray of sub-subjects in the old format
     * @return JsonArray of sub-subjects in the new format
     */
    private fun convertSubSubjects(oldSubSubjects: JsonArray): JsonArray {
        val newSubSubjects = JsonArray()
        
        for (subSubjectElement in oldSubSubjects) {
            val oldSubSubject = subSubjectElement.asJsonObject
            val newSubSubject = JsonObject()
            
            // Copy basic sub-subject properties
            for ((key, value) in oldSubSubject.entrySet()) {
                if (key != "chapters") {
                    newSubSubject.add(key, value)
                }
            }
            
            // Process chapters specially
            if (oldSubSubject.has("chapters")) {
                val oldChapters = oldSubSubject.getAsJsonArray("chapters")
                val newChapters = convertChapters(oldChapters)
                newSubSubject.add("chapters", newChapters)
            } else {
                newSubSubject.add("chapters", JsonArray())
            }
            
            newSubSubjects.add(newSubSubject)
        }
        
        return newSubSubjects
    }
    
    /**
     * Convert an array of chapters from the old format to the new format
     * @param oldChapters JsonArray of chapters in the old format
     * @return JsonArray of chapters in the new format
     */
    private fun convertChapters(oldChapters: JsonArray): JsonArray {
        val newChapters = JsonArray()
        
        for (chapterElement in oldChapters) {
            val oldChapter = chapterElement.asJsonObject
            val newChapter = JsonObject()
            
            // Copy basic chapter properties
            for ((key, value) in oldChapter.entrySet()) {
                if (key != "topics") {
                    newChapter.add(key, value)
                }
            }
            
            // Process topics specially
            if (oldChapter.has("topics")) {
                val oldTopics = oldChapter.getAsJsonArray("topics")
                val newTopics = convertTopics(oldTopics)
                newChapter.add("topics", newTopics)
            } else {
                newChapter.add("topics", JsonArray())
            }
            
            newChapters.add(newChapter)
        }
        
        return newChapters
    }
    
    /**
     * Convert an array of topics from the old format to the new format
     * @param oldTopics JsonArray of topics in the old format
     * @return JsonArray of topics in the new format
     */
    private fun convertTopics(oldTopics: JsonArray): JsonArray {
        val newTopics = JsonArray()
        
        for (topicElement in oldTopics) {
            val oldTopic = topicElement.asJsonObject
            val newTopic = JsonObject()
            
            // Copy basic topic properties
            for ((key, value) in oldTopic.entrySet()) {
                if (key != "subtopics") {
                    newTopic.add(key, value)
                }
            }
            
            // Process subtopics specially
            if (oldTopic.has("subtopics")) {
                val oldSubtopics = oldTopic.getAsJsonArray("subtopics")
                val newSubtopics = convertSubtopics(oldSubtopics)
                newTopic.add("subtopics", newSubtopics)
            } else {
                newTopic.add("subtopics", JsonArray())
            }
            
            newTopics.add(newTopic)
        }
        
        return newTopics
    }
    
    /**
     * Convert an array of subtopics from the old format to the new format
     * @param oldSubtopics JsonArray of subtopics in the old format
     * @return JsonArray of subtopics in the new format
     */
    private fun convertSubtopics(oldSubtopics: JsonArray): JsonArray {
        val newSubtopics = JsonArray()
        
        for (subtopicElement in oldSubtopics) {
            val oldSubtopic = subtopicElement.asJsonObject
            val newSubtopic = JsonObject()
            
            // Copy basic subtopic properties except content and resources
            for ((key, value) in oldSubtopic.entrySet()) {
                if (key != "content" && key != "resources") {
                    newSubtopic.add(key, value)
                }
            }
            
            // Process content to create attributes
            val subSubtopics = JsonArray()
            val subSubtopic = JsonObject()
            
            // Use the same name for the sub-subtopic
            if (oldSubtopic.has("id")) {
                subSubtopic.addProperty("id", oldSubtopic.get("id").asString + "_details")
            } else {
                subSubtopic.addProperty("id", "details")
            }
            
            if (oldSubtopic.has("name")) {
                subSubtopic.addProperty("name", oldSubtopic.get("name").asString)
            } else {
                subSubtopic.addProperty("name", "Details")
            }
            
            // Create attributes from content
            val attributes = createAttributesFromContent(oldSubtopic)
            subSubtopic.add("attributes", attributes)
            
            subSubtopics.add(subSubtopic)
            newSubtopic.add("subSubtopics", subSubtopics)
            
            newSubtopics.add(newSubtopic)
        }
        
        return newSubtopics
    }
    
    /**
     * Create attributes from the content of a subtopic
     * @param subtopic JsonObject representing a subtopic
     * @return JsonArray of attributes
     */
    private fun createAttributesFromContent(subtopic: JsonObject): JsonArray {
        val attributes = JsonArray()
        
        // Map to keep track of attribute categories
        val attributeCategories = mutableMapOf<String, Boolean>()
        
        // Default attributes to include
        attributeCategories["Definition & Characteristics"] = true
        
        // If we have content, analyze it to determine attribute categories
        if (subtopic.has("content") && subtopic.get("content").isJsonArray) {
            val content = subtopic.getAsJsonArray("content")
            val combinedContent = extractCombinedContent(content)
            
            // Look for keywords to determine attribute categories
            if (containsKeyword(combinedContent, "origin", "history", "evolved", "developed", "established")) {
                attributeCategories["Origin & Evolution"] = true
            }
            
            if (containsKeyword(combinedContent, "feature", "characteristic", "quality", "property", "attribute")) {
                attributeCategories["Key Features"] = true
            }
            
            if (containsKeyword(combinedContent, "technique", "method", "process", "approach", "procedure")) {
                attributeCategories["Techniques & Methods"] = true
            }
            
            if (containsKeyword(combinedContent, "material", "resource", "component", "element", "ingredient")) {
                attributeCategories["Materials & Resources"] = true
            }
            
            if (containsKeyword(combinedContent, "style", "school", "tradition", "movement", "genre")) {
                attributeCategories["Styles & Schools"] = true
            }
            
            if (containsKeyword(combinedContent, "impact", "influence", "effect", "significance", "importance")) {
                attributeCategories["Impact & Significance"] = true
            }
        }
        
        // Add the determined attribute categories to the result
        for (category in attributeCategories.keys) {
            attributes.add(category)
        }
        
        return attributes
    }
    
    /**
     * Extract combined content text from a JsonArray of content items
     * @param content JsonArray of content items
     * @return Combined content text
     */
    private fun extractCombinedContent(content: JsonArray): String {
        val builder = StringBuilder()
        
        for (contentElement in content) {
            if (contentElement.isJsonObject) {
                val contentItem = contentElement.asJsonObject
                if (contentItem.has("content")) {
                    if (builder.isNotEmpty()) {
                        builder.append(" ")
                    }
                    builder.append(contentItem.get("content").asString)
                }
            }
        }
        
        return builder.toString()
    }
    
    /**
     * Check if a text contains any of the specified keywords
     * @param text The text to search
     * @param keywords The keywords to look for
     * @return true if the text contains any of the keywords, false otherwise
     */
    private fun containsKeyword(text: String, vararg keywords: String): Boolean {
        val lowerText = text.lowercase()
        return keywords.any { lowerText.contains(it.lowercase()) }
    }
    
    /**
     * Get the current date in ISO format
     * @return Current date in ISO format (YYYY-MM-DDThh:mm:ssZ)
     */
    private fun getCurrentIsoDate(): String {
        return OffsetDateTime.now().toString()
    }
}