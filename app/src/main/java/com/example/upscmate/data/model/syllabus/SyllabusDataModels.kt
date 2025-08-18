package com.example.upscmate.data.model.syllabus

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Data model classes for parsing syllabus JSON
 */

@JsonClass(generateAdapter = true)
data class SyllabusData(
    val version: String,
    val lastUpdated: String,
    val examTypes: List<ExamType>,
    val subjects: List<SubjectData>
)

@JsonClass(generateAdapter = true)
data class ExamType(
    val id: String,
    val name: String,
    val description: String
)

@JsonClass(generateAdapter = true)
data class SubjectData(
    val id: String,
    val name: String,
    val description: String?,
    val type: String, // Will be mapped to SubjectType enum
    val paperCode: String? = null,
    val examType: String? = null,
    val totalMarks: Int? = null,
    val duration: Int? = null,
    val iconUrl: String? = null,
    val orderIndex: Int? = null,
    val chapters: List<ChapterData>? = emptyList(),
    val subSubjects: List<SubSubjectData>? = null
)

@JsonClass(generateAdapter = true)
data class SubSubjectData(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int? = null,
    val chapters: List<ChapterData> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ChapterData(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int? = null,
    val topics: List<TopicData> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TopicData(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int? = null,
    val subtopics: List<SubtopicData>? = null
)

@JsonClass(generateAdapter = true)
data class SubtopicData(
    val id: String,
    val name: String,
    val description: String?,
    val content: List<ContentBlock>? = null,
    val resources: List<ResourceData>? = null
)

@JsonClass(generateAdapter = true)
data class ContentBlock(
    val type: String, // TEXT, IMAGE, VIDEO, etc.
    val content: String,
    @Json(name = "metadata")
    val metadata: Any? = null
)

@JsonClass(generateAdapter = true)
data class ResourceData(
    val type: String, // ARTICLE, VIDEO, etc.
    val title: String,
    val url: String,
    val notes: String? = null
)