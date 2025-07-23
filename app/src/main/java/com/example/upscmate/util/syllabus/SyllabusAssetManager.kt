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
            Timber.d("Available files: $it")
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
     * Normalize a path by removing any asset/ prefix
     */
    private fun normalizePath(path: String): String {
        return if (path.startsWith("assets/")) {
            path.substring("assets/".length)
        } else {
            path
        }
    }

    /**
     * Ensure path starts with syllabus/
     */
    private fun ensureFullPath(fileName: String): String {
        val cleanPath = normalizePath(fileName)
        return if (cleanPath.startsWith("$BASE_SYLLABUS_PATH/")) {
            cleanPath
        } else {
            "$BASE_SYLLABUS_PATH/$cleanPath"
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
        val normalizedPath = normalizePath(fileName)
        Timber.d("Finding syllabus file for: $normalizedPath")

        // Check direct paths first
        if (syllabusFileExists(normalizedPath)) {
            Timber.d("Found file at normalized path: $normalizedPath")
            return normalizedPath
        }

        val fullPath = ensureFullPath(normalizedPath)
        if (syllabusFileExists(fullPath)) {
            Timber.d("Found file at full path: $fullPath")
            return fullPath
        }
        
        // Special case for syllabus subdirectories - try more paths
        val subdirectories = listOf("preliminary", "mains", "optionals")
        for (subdir in subdirectories) {
            // Try various path combinations
            val paths = listOf(
                // Direct path in subdirectory
                "$BASE_SYLLABUS_PATH/$subdir/${normalizedPath.substringAfterLast("/")}",
                // With syllabus prefix
                "$BASE_SYLLABUS_PATH/$subdir/${normalizedPath.substringAfterLast("/syllabus/")}",
                // Direct file name only
                "$BASE_SYLLABUS_PATH/$subdir/${normalizedPath.substringAfterLast("/")}"
            )
            
            for (path in paths) {
                if (syllabusFileExists(path)) {
                    Timber.d("Found file in subdirectory path: $path")
                    return path
                } else {
                    Timber.d("File not found at subdirectory path: $path")
                }
            }
        }

        // Try to find in available files
        val result = availableFiles.firstOrNull { 
            it.endsWith("/" + normalizedPath.substringAfterLast("/")) || 
            it == normalizedPath || 
            it == normalizedPath.substringAfterLast("/")
        }

        if (result != null) {
            val resultPath = "$BASE_SYLLABUS_PATH/$result"
            Timber.d("Found file in available files: $resultPath")
            return resultPath
        } else {
            Timber.d("File not found in available files for: $normalizedPath")
        }

        // Final attempt - look for file by just the name without directories
        @Suppress("NAME_SHADOWING") val fileName = normalizedPath.substringAfterLast("/")
        val foundFile = availableFiles.firstOrNull { it.endsWith("/$fileName") }
        if (foundFile != null) {
            val finalPath = "$BASE_SYLLABUS_PATH/$foundFile"
            Timber.d("Found file by name match: $finalPath")
            return finalPath
        } else {
            Timber.d("File not found by name match for: $fileName")
        }

        Timber.e("Syllabus file not found: $normalizedPath")
        return null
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