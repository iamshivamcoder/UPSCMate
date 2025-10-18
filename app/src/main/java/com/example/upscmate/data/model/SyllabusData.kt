package com.example.upscmate.data.model

data class SyllabusData(
    val version: String,
    val lastUpdated: String,
    val examTypes: List<ExamType>,
    val subjects: List<Subject>
)

data class ExamType(
    val id: String,
    val name: String,
    val description: String
)

data class Subject(
    val id: String,
    val name: String,
    val description: String?,
    val type: String,
    val paperCode: String?,
    val examType: String?,
    val totalMarks: Int?,
    val duration: Int?,
    val iconUrl: String?,
    val orderIndex: Int?,
    val chapters: List<Chapter>
)

data class Chapter(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int?,
    val topics: List<Topic>
)

data class Topic(
    val id: String,
    val name: String,
    val description: String?,
    val importance: Int?,
    val subtopics: List<Subtopic>?
)

data class Subtopic(
    val id: String,
    val name: String,
    val description: String?,
    val content: List<Content>?,
    val resources: List<Resource>?
)

data class Content(
    val type: String,
    val content: String,
    val metadata: Map<String, String>?
)

data class Resource(
    val type: String,
    val title: String,
    val url: String,
    val notes: String?
)
