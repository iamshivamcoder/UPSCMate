package com.example.upscmate.util.syllabus

import kotlin.math.absoluteValue

/**
 * Utility object for standardized ID generation across the app
 */
object SyllabusIDUtil {
    /**
     * Generates a standardized chapter ID based on the subject name
     * @param subjectName The name of the subject
     * @param chapterName The name of the chapter
     * @return A unique chapter ID
     */
    fun generateChapterId(subjectName: String, chapterName: String): Long {
        return (subjectName + chapterName).hashCode().toLong().absoluteValue
    }

    /**
     * Generates a standardized topic ID based on the chapter name and topic name
     * @param chapterName The name of the chapter
     * @param topicName The name of the topic
     * @return A unique topic ID
     */
    fun generateTopicId(chapterName: String, topicName: String): Long {
        return (chapterName + topicName).hashCode().toLong().absoluteValue
    }

    /**
     * Generates a standardized subtopic ID based on the topic name and subtopic name
     * @param topicName The name of the topic
     * @param subtopicName The name of the subtopic
     * @return A unique subtopic ID
     */
    fun generateSubtopicId(topicName: String, subtopicName: String): Long {
        return (topicName + subtopicName).hashCode().toLong().absoluteValue
    }

    /**
     * Generates a standardized sub-subject ID based on subject name and sub-subject name
     * @param subjectName The name of the subject
     * @param subSubjectName The name of the sub-subject
     * @return A unique sub-subject ID
     */
    fun generateSubSubjectId(subjectName: String, subSubjectName: String): Long {
        return (subjectName + subSubjectName).hashCode().toLong().absoluteValue
    }
}
