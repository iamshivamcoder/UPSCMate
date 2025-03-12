package com.example.upscmate.util.syllabus

import android.content.Context
import android.util.Log
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.IOException

/**
 * Utility class for handling the new syllabus format that includes attributes
 * This provides backward compatibility with existing app components while
 * supporting the enhanced syllabus structure.
 */
object SyllabusFormatAdapter {
    private const val TAG = "SyllabusFormatAdapter"

    /**
     * Reads a syllabus JSON file from assets and determines its format version
     * @param context Android context
     * @param assetPath Path to the JSON file within assets
     * @return The parsed JsonObject
     */
    fun readSyllabusJson(context: Context, assetPath: String): JsonObject {
        try {
            context.assets.open(assetPath).use { inputStream ->
                val size = inputStream.available()
                val buffer = ByteArray(size)
                inputStream.read(buffer)
                val json = String(buffer, Charsets.UTF_8)
                return JsonParser.parseString(json).asJsonObject
            }
        } catch (e: IOException) {
            Log.e(TAG, "Error reading syllabus JSON from $assetPath", e)
            return JsonObject()
        }
    }

    /**
     * Determines if the provided JSON is in the new format (with attributes)
     * @param syllabusJson The syllabus JSON object
     * @return true if it's the new format, false otherwise
     */
    fun isNewFormat(syllabusJson: JsonObject): Boolean {
        if (syllabusJson.has("version")) {
            val version = syllabusJson.get("version").asString
            return version.startsWith("2.") // Version 2.x indicates new format
        }
        return false
    }

    /**
     * Creates a compatibility layer that adapts new format to work with existing components
     * @param subtopic The subtopic JSON object from the new format
     * @return A modified JSON object that can be used with existing UI components
     */
    fun adaptSubtopicForBackwardCompatibility(subtopic: JsonObject): JsonObject {
        val compatible = JsonObject()
        
        // Copy basic properties
        for ((key, value) in subtopic.entrySet()) {
            if (key != "subSubtopics") {
                compatible.add(key, value)
            }
        }
        
        // Handle subSubtopics by converting them to content (old format)
        if (subtopic.has("subSubtopics") && subtopic.get("subSubtopics").isJsonArray) {
            val subSubtopics = subtopic.getAsJsonArray("subSubtopics")
            val content = JsonArray()
            
            for (subSubtopicElement in subSubtopics) {
                val subSubtopic = subSubtopicElement.asJsonObject
                
                if (subSubtopic.has("attributes") && subSubtopic.get("attributes").isJsonArray) {
                    val attributes = subSubtopic.getAsJsonArray("attributes")
                    
                    // Create a content entry for each attribute
                    for (attributeElement in attributes) {
                        val attributeName = attributeElement.asString
                        val contentItem = JsonObject()
                        contentItem.addProperty("type", "TEXT")
                        contentItem.addProperty("content", attributeName)
                        contentItem.add("metadata", null)
                        content.add(contentItem)
                    }
                }
            }
            
            // Add the synthesized content to the compatible object
            compatible.add("content", content)
        } else if (!subtopic.has("content")) {
            // If no content or subSubtopics, add empty content array
            compatible.add("content", JsonArray())
        }
        
        // Add empty resources array if not present
        if (!subtopic.has("resources")) {
            compatible.add("resources", JsonArray())
        }
        
        return compatible
    }

    /**
     * Gets attributes from a subtopic in the new format
     * @param subtopic The subtopic JSON object
     * @return List of attributes as strings, or empty list if none found
     */
    fun getAttributesFromSubtopic(subtopic: JsonObject): List<String> {
        val attributes = ArrayList<String>()
        
        if (subtopic.has("subSubtopics") && subtopic.get("subSubtopics").isJsonArray) {
            val subSubtopics = subtopic.getAsJsonArray("subSubtopics")
            
            for (subSubtopicElement in subSubtopics) {
                val subSubtopic = subSubtopicElement.asJsonObject
                
                if (subSubtopic.has("attributes") && subSubtopic.get("attributes").isJsonArray) {
                    val attributesArray = subSubtopic.getAsJsonArray("attributes")
                    
                    for (attributeElement in attributesArray) {
                        attributes.add(attributeElement.asString)
                    }
                }
            }
        }
        
        return attributes
    }

    /**
     * Creates a map of attributes grouped by their sub-subtopic
     * This is useful for displaying hierarchical attributes
     * @param subtopic The subtopic JSON object
     * @return Map of sub-subtopic name to its attributes
     */
    fun getGroupedAttributes(subtopic: JsonObject): Map<String, List<String>> {
        val groupedAttributes = mutableMapOf<String, MutableList<String>>()
        
        if (subtopic.has("subSubtopics") && subtopic.get("subSubtopics").isJsonArray) {
            val subSubtopics = subtopic.getAsJsonArray("subSubtopics")
            
            for (subSubtopicElement in subSubtopics) {
                val subSubtopic = subSubtopicElement.asJsonObject
                val name = subSubtopic.get("name").asString
                val attributes = ArrayList<String>()
                
                if (subSubtopic.has("attributes") && subSubtopic.get("attributes").isJsonArray) {
                    val attributesArray = subSubtopic.getAsJsonArray("attributes")
                    
                    for (attributeElement in attributesArray) {
                        attributes.add(attributeElement.asString)
                    }
                }
                
                groupedAttributes[name] = attributes
            }
        }
        
        return groupedAttributes
    }
    
    /**
     * Helper utility to extract content text from old format content array
     * @param content JsonArray containing content entries
     * @return Combined content text
     */
    fun extractContentText(content: JsonArray): String {
        val sb = StringBuilder()
        
        for (i in 0 until content.size()) {
            val contentItem = content.get(i).asJsonObject
            if (contentItem.has("content")) {
                if (sb.isNotEmpty()) {
                    sb.append("\n")
                }
                sb.append(contentItem.get("content").asString)
            }
        }
        
        return sb.toString()
    }

    /**
     * Creates attribute categories from simple content text
     * This is used when migrating old content to the new attribute format
     * @param contentText The content text to categorize
     * @return List of attributes derived from content
     */
    fun deriveAttributesFromContent(contentText: String): List<String> {
        val attributes = ArrayList<String>()
        
        // Default attributes that will be used if we can't derive specific ones
        attributes.add("Definition & Characteristics")
        
        // Try to identify specific attributes based on content keywords
        if (contentText.toLowerCase().contains("origin") || 
            contentText.toLowerCase().contains("history") ||
            contentText.toLowerCase().contains("develop")) {
            attributes.add("Origin & Evolution")
        }
        
        if (contentText.toLowerCase().contains("feature") || 
            contentText.toLowerCase().contains("character")) {
            attributes.add("Key Features")
        }
        
        if (contentText.toLowerCase().contains("technique") || 
            contentText.toLowerCase().contains("material") ||
            contentText.toLowerCase().contains("method")) {
            attributes.add("Techniques & Materials")
        }
        
        return attributes
    }
}