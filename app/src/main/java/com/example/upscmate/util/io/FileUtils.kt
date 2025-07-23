package com.example.upscmate.util.io

/**
 * Utilities for working with files
 */
object FileUtils {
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
     * Gets the file extension from a file name
     */
    fun getFileExtension(fileName: String): String? {
        return if (fileName.contains(".")) {
            fileName.substring(fileName.lastIndexOf(".") + 1)
        } else {
            null
        }
    }
    
    /**
     * Checks if a file is an image based on its extension
     */
    fun isImageFile(fileName: String): Boolean {
        val extension = getFileExtension(fileName)?.lowercase() ?: return false
        return extension in listOf("jpg", "jpeg", "png", "gif", "bmp", "webp")
    }
    
    /**
     * Checks if a file is a document based on its extension
     */
    fun isDocumentFile(fileName: String): Boolean {
        val extension = getFileExtension(fileName)?.lowercase() ?: return false
        return extension in listOf("pdf", "doc", "docx", "txt", "rtf", "odt")
    }
}