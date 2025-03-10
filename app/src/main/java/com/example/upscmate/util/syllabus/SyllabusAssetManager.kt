package com.example.upscmate.util.syllabus

import android.content.Context
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for managing access to syllabus JSON files in assets
 */
@Singleton
class SyllabusAssetManager @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val TAG = "SyllabusAssetManager"
        private const val BASE_SYLLABUS_PATH = "syllabus"
    }

    // Lazy initialization of available files
    private val availableFiles by lazy { 
        refreshAvailableFiles().also {
            Timber.d("Found ${it.size} syllabus JSON files: ${it.joinToString()}")
        }
    }

    /**
     * Lists all JSON files in the syllabus directory and subdirectories
     */
    private fun refreshAvailableFiles(): List<String> {
        val result = mutableListOf<String>()
        try {
            // Check main syllabus directory
            listAssetsInDirectory(BASE_SYLLABUS_PATH, result)
        } catch (e: IOException) {
            Timber.e(e, "Error listing syllabus files")
        }
        return result
    }

    /**
     * Recursively list all JSON files in a directory and its subdirectories
     */
    private fun listAssetsInDirectory(path: String, result: MutableList<String>) {
        try {
            val files = context.assets.list(path) ?: return
            
            for (file in files) {
                val fullPath = if (path.isEmpty()) file else "$path/$file"
                
                try {
                    // If this doesn't throw an exception, it's a directory
                    val subFiles = context.assets.list(fullPath)
                    if (subFiles != null && subFiles.isNotEmpty()) {
                        // It's a directory, recurse into it
                        listAssetsInDirectory(fullPath, result)
                    }
                } catch (e: IOException) {
                    // It's a file, check if it's a JSON file
                    if (file.endsWith(".json")) {
                        // Remove syllabus/ prefix for normalized path
                        val relativePath = normalizeFilePath(fullPath)
                        result.add(relativePath)
                    }
                }
            }
        } catch (e: IOException) {
            Timber.e(e, "Error listing assets in $path")
        }
    }

    /**
     * Get all available JSON files
     */
    private fun normalizeFilePath(path: String): String {
        return if (path.startsWith("$BASE_SYLLABUS_PATH/")) {
            path.substring("$BASE_SYLLABUS_PATH/".length)
        } else {
            path
        }
    }

    /**
     * Ensure path starts with syllabus/
     */
    private fun ensureFullPath(fileName: String): String {
        return if (fileName.startsWith("$BASE_SYLLABUS_PATH/")) {
            fileName
        } else {
            "$BASE_SYLLABUS_PATH/$fileName"
        }
    }

    /**
     * Get all available JSON files
     */
    fun getAllSyllabusJsonFiles(): List<String> = availableFiles

    /**
     * Checks if a syllabus file exists in assets
     */
    fun syllabusFileExists(fileName: String): Boolean {
        return try {
            val fullPath = ensureFullPath(fileName)
            context.assets.open(fullPath).use { true }
        } catch (e: IOException) {
            false
        }
    }

    /**
     * Returns the correct path to a syllabus file, searching in subdirectories if needed
     */
    fun findSyllabusFile(fileName: String): String? {
        // First check if the file exists as is
        if (syllabusFileExists(fileName)) {
            return fileName
        }
        
        // Try to find in available files (lazy loaded if not already done)
        return availableFiles.firstOrNull { it.endsWith("/$fileName") || it == fileName }
    }

    /**
     * Returns a map of all available syllabus files grouped by subject type
     */
    fun getSyllabusFilesByType(): Map<String, List<String>> {
        val result = mutableMapOf<String, MutableList<String>>()
        
        for (file in availableFiles) {
            val type = when {
                file.startsWith("preliminary/") -> "preliminary"
                file.startsWith("mains/") -> "mains"
                file.startsWith("optionals/") -> "optionals"
                else -> "other"
            }
            result.getOrPut(type) { mutableListOf() }.add(file)
        }
        return result
    }
}