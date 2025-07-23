package com.example.upscmate.util.syllabus

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import timber.log.Timber
import java.io.IOException

/**
 * Utility class for handling the new syllabus format that includes attributes
 * This provides backward compatibility with existing app components while
 * supporting the enhanced syllabus structure.
 */
object SyllabusFormatAdapter {
    private const val TAG = "SyllabusFormatAdapter"
    
    // Common attribute categories to avoid duplication
    private val DEFAULT_ATTRIBUTES = listOf(
        "Definition & Characteristics"
    )
    
    // Common keyword mappings for attribute derivation
    private val KEYWORD_TO_ATTRIBUTE_MAP = mapOf(
        listOf("origin", "history", "evolved", "developed", "established") to "Origin & Evolution",
        listOf("feature", "character", "quality", "property", "attribute") to "Key Features",
        listOf("technique", "method", "process", "approach", "procedure") to "Techniques & Methods",
        listOf("material", "resource", "component", "element", "ingredient") to "Materials & Resources",
        listOf("style", "school", "tradition", "movement", "genre") to "Styles & Schools",
        listOf("impact", "influence", "effect", "significance", "importance") to "Impact & Significance"
    )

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
            Timber.e(e, "Error reading syllabus JSON from $assetPath")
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
                    for (i in 0 until attributes.size()) {
                        val attributeName = attributes[i].asString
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
     * @return List of attributes as strings, or default attributes if none found
     */
    fun getAttributesFromSubtopic(subtopic: JsonObject): List<String> {
        val attributes = ArrayList<String>()
        
        if (subtopic.has("subSubtopics") && subtopic.get("subSubtopics").isJsonArray) {
            val subSubtopics = subtopic.getAsJsonArray("subSubtopics")
            
            for (i in 0 until subSubtopics.size()) {
                val subSubtopic = subSubtopics[i].asJsonObject
                
                if (subSubtopic.has("attributes") && subSubtopic.get("attributes").isJsonArray) {
                    val attributesArray = subSubtopic.getAsJsonArray("attributes")
                    
                    for (j in 0 until attributesArray.size()) {
                        attributes.add(attributesArray[j].asString)
                    }
                }
            }
        }
        
        // Return default attributes if none found
        return if (attributes.isEmpty()) DEFAULT_ATTRIBUTES else attributes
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
            
            for (i in 0 until subSubtopics.size()) {
                val subSubtopic = subSubtopics[i].asJsonObject
                if (!subSubtopic.has("name")) continue
                
                val name = subSubtopic.get("name").asString
                val attributes = ArrayList<String>()
                
                if (subSubtopic.has("attributes") && subSubtopic.get("attributes").isJsonArray) {
                    val attributesArray = subSubtopic.getAsJsonArray("attributes")
                    
                    for (j in 0 until attributesArray.size()) {
                        attributes.add(attributesArray[j].asString)
                    }
                }
                
                groupedAttributes[name] = attributes
            }
        }
        
        // Ensure there's at least one entry for the "Details" section
        if (groupedAttributes.isEmpty()) {
            groupedAttributes["Details"] = DEFAULT_ATTRIBUTES.toMutableList()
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
        if (contentText.isBlank()) {
            return DEFAULT_ATTRIBUTES
        }
        
        val contentLower = contentText.lowercase()
        val attributes = mutableSetOf<String>()  // Using Set to avoid duplicates
        
        // Add the default attribute
        attributes.add(DEFAULT_ATTRIBUTES[0])
        
        // Check content for keywords and add corresponding attributes
        for ((keywords, attribute) in KEYWORD_TO_ATTRIBUTE_MAP) {
            if (keywords.any { contentLower.contains(it) }) {
                attributes.add(attribute)
            }
        }
        
        return attributes.toList()
    }
}