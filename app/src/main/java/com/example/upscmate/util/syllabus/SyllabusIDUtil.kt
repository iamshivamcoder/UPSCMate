package com.example.upscmate.util.syllabus

/**
 * Utility object for standardized ID generation across the app
 */
object SyllabusIDUtil {
    private const val FNV_OFFSET_BASIS = -3750763034362895579L // 0xcbf29ce484222325uL.toLong()
    private const val FNV_PRIME = 1099511628211L

    /**
     * Generates a stable, positive, non-zero 64-bit ID from delimited key parts using FNV-1a.
     * Avoids 32-bit hashCode() collisions across subjects/chapters/topics.
     */
    fun generateScopedId(subjectId: Long, vararg parts: String): Long {
        val raw = buildString {
            append(subjectId)
            for (part in parts) {
                append('|')
                append(part.trim().lowercase())
            }
        }
        var hash = FNV_OFFSET_BASIS
        for (byte in raw.toByteArray(Charsets.UTF_8)) {
            hash = hash xor (byte.toLong() and 0xffL)
            hash *= FNV_PRIME
        }
        val positive = hash and Long.MAX_VALUE
        return if (positive == 0L) 1L else positive
    }

    fun generateChapterId(subjectName: String, chapterName: String): Long {
        return generateScopedId(0L, "chapter", subjectName, chapterName)
    }

    fun generateTopicId(chapterName: String, topicName: String): Long {
        return generateScopedId(0L, "topic", chapterName, topicName)
    }

    fun generateSubtopicId(topicName: String, subtopicName: String): Long {
        return generateScopedId(0L, "subtopic", topicName, subtopicName)
    }

    fun generateSubSubjectId(subjectName: String, subSubjectName: String): Long {
        return generateScopedId(0L, "subsubject", subjectName, subSubjectName)
    }
}
