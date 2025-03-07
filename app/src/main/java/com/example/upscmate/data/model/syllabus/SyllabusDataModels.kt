package com.example.upscmate.data.model.syllabus

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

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
    val type: String,
    @Json(name = "paperCode") val paperCode: String?,
    @Json(name = "examType") val examType: String?,
    @Json(name = "totalMarks") val totalMarks: Int?,
    val duration: Int?,
    @Json(name = "iconUrl") val iconUrl: String?,
    @Json(name = "orderIndex") val orderIndex: Int?,
    val chapters: List<ChapterData>
)

@JsonClass(generateAdapter = true)
data class ChapterData(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int?,
    val topics: List<TopicData>
)

@JsonClass(generateAdapter = true)
data class TopicData(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int?,
    val subtopics: List<SubtopicData>?
)

@JsonClass(generateAdapter = true)
data class SubtopicData(
    val id: String,
    val name: String,
    val description: String?,
    val content: List<ContentBlock>?,
    val resources: List<Resource>?
)

@JsonClass(generateAdapter = true)
data class ContentBlock(
    val type: String,
    val content: String,
    val metadata: String? // Changed from Map<String, Any>? to String? to avoid Moshi issues
)

@JsonClass(generateAdapter = true)
data class Resource(
    val type: String,
    val title: String,
    val url: String,
    val notes: String?
)