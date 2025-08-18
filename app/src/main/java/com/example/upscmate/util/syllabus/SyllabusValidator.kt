package com.example.upscmate.util.syllabus

import com.example.upscmate.data.model.syllabus.ChapterData
import com.example.upscmate.data.model.syllabus.ContentBlock
import com.example.upscmate.data.model.syllabus.ExamType
import com.example.upscmate.data.model.syllabus.ResourceData
import com.example.upscmate.data.model.syllabus.SubSubjectData
import com.example.upscmate.data.model.syllabus.SubjectData
import com.example.upscmate.data.model.syllabus.SubtopicData
import com.example.upscmate.data.model.syllabus.SyllabusData
import com.example.upscmate.data.model.syllabus.TopicData
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Validates syllabus files against the schema requirements
 * Checks for common issues like missing required fields, empty arrays, and content issues
 */
@Singleton
class SyllabusValidator @Inject constructor() {

    // Validation result class to track validation issues
    data class ValidationResult(
        val isValid: Boolean,
        val errors: List<ValidationError> = emptyList()
    ) {
        companion object {
            fun valid() = ValidationResult(true)
            fun invalid(errors: List<ValidationError>) = ValidationResult(false, errors)
            
            // Tag for consistent logging
            private const val TAG = "SyllabusValidationResult"
        }

        fun logErrors() {
            if (!isValid) {
                Timber.tag(TAG).e("Syllabus validation failed with ${errors.size} errors")
                errors.forEachIndexed { index, error ->
                    Timber.tag(TAG).e("Error #${index + 1}: ${error.message} - ${error.path}")
                }
            }
        }
    }

    // Validation error class to track individual errors
    data class ValidationError(
        val message: String,
        val path: String,
        val errorType: ErrorType
    ) {
        enum class ErrorType {
            MISSING_REQUIRED_FIELD,
            EMPTY_REQUIRED_ARRAY,
            INVALID_DATA_FORMAT,
            INCONSISTENT_DATA,
            MISSING_METADATA
        }
    }

    /**
     * Validates a syllabus data object against schema requirements
     */
    fun validate(syllabusData: SyllabusData?): ValidationResult {
        if (syllabusData == null) {
            return ValidationResult.invalid(listOf(
                ValidationError(
                    message = "Syllabus data is null",
                    path = "root",
                    errorType = ValidationError.ErrorType.MISSING_REQUIRED_FIELD
                )
            ))
        }

        val errors = mutableListOf<ValidationError>()

        // Validate required root fields
        validateRequiredField(syllabusData.version, "version", errors)
        validateRequiredField(syllabusData.lastUpdated, "lastUpdated", errors)
        
        // Validate exam types
        validateExamTypes(syllabusData.examTypes, errors)
        
        // Validate subjects
        validateSubjects(syllabusData.subjects, errors)

        return if (errors.isEmpty()) {
            ValidationResult.valid()
        } else {
            ValidationResult.invalid(errors)
        }
    }

    /**
     * Validate exam types
     */
    private fun validateExamTypes(examTypes: List<ExamType>, errors: MutableList<ValidationError>) {
        if (examTypes.isEmpty()) {
            errors.add(
                ValidationError(
                    message = "ExamTypes array must not be empty",
                    path = "examTypes",
                    errorType = ValidationError.ErrorType.EMPTY_REQUIRED_ARRAY
                )
            )
            return
        }

        examTypes.forEachIndexed { index, examType ->
            val path = "examTypes[$index]"
            validateRequiredField(examType.id, "$path.id", errors)
            validateRequiredField(examType.name, "$path.name", errors)
            validateRequiredField(examType.description, "$path.description", errors)
        }
    }

    /**
     * Validate subjects array
     */
    private fun validateSubjects(subjects: List<SubjectData>, errors: MutableList<ValidationError>) {
        if (subjects.isEmpty()) {
            errors.add(
                ValidationError(
                    message = "Subjects array must not be empty",
                    path = "subjects",
                    errorType = ValidationError.ErrorType.EMPTY_REQUIRED_ARRAY
                )
            )
            return
        }

        // Validate each subject
        subjects.forEachIndexed { index, subject ->
            validateSubject(subject, "subjects[$index]", errors)
        }
    }

    /**
     * Validate a single subject
     */
    private fun validateSubject(subject: SubjectData, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(subject.id, "$path.id", errors)
        validateRequiredField(subject.name, "$path.name", errors)
        validateRequiredField(subject.type, "$path.type", errors)
        
        // Description is technically optional in the data class but should be required
        validateRequiredField(subject.description, "$path.description", errors)

        // Validate that either chapters or subSubjects exists and is not empty
        if ((subject.chapters == null || subject.chapters.isEmpty()) && 
            (subject.subSubjects == null || subject.subSubjects.isEmpty())) {
            errors.add(
                ValidationError(
                    message = "Subject must have either non-empty chapters array or non-empty subSubjects array",
                    path = path,
                    errorType = ValidationError.ErrorType.EMPTY_REQUIRED_ARRAY
                )
            )
        }

        // Validate the chapters if present
        subject.chapters?.forEachIndexed { index, chapter ->
            validateChapter(chapter, "$path.chapters[$index]", errors)
        }

        // Validate the subSubjects if present
        subject.subSubjects?.forEachIndexed { index, subSubject ->
            validateSubSubject(subSubject, "$path.subSubjects[$index]", errors)
        }
    }

    /**
     * Validate a subject's subSubject
     */
    private fun validateSubSubject(subSubject: SubSubjectData, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(subSubject.id, "$path.id", errors)
        validateRequiredField(subSubject.name, "$path.name", errors)
        validateRequiredField(subSubject.description, "$path.description", errors)

        if (subSubject.chapters.isEmpty()) {
            errors.add(
                ValidationError(
                    message = "SubSubject must have a non-empty chapters array",
                    path = path,
                    errorType = ValidationError.ErrorType.EMPTY_REQUIRED_ARRAY
                )
            )
        } else {
            subSubject.chapters.forEachIndexed { index, chapter ->
                validateChapter(chapter, "$path.chapters[$index]", errors)
            }
        }
    }

    /**
     * Validate a chapter
     */
    private fun validateChapter(chapter: ChapterData, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(chapter.id, "$path.id", errors)
        validateRequiredField(chapter.name, "$path.name", errors)
        validateRequiredField(chapter.description, "$path.description", errors)

        if (chapter.topics.isEmpty()) {
            errors.add(
                ValidationError(
                    message = "Chapter must have a non-empty topics array",
                    path = path,
                    errorType = ValidationError.ErrorType.EMPTY_REQUIRED_ARRAY
                )
            )
        } else {
            chapter.topics.forEachIndexed { index, topic ->
                validateTopic(topic, "$path.topics[$index]", errors)
            }
        }
    }

    /**
     * Validate a topic
     */
    private fun validateTopic(topic: TopicData, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(topic.id, "$path.id", errors)
        validateRequiredField(topic.name, "$path.name", errors)
        validateRequiredField(topic.description, "$path.description", errors)

        topic.subtopics?.forEachIndexed { index, subtopic ->
            validateSubtopic(subtopic, "$path.subtopics[$index]", errors)
        }
    }

    /**
     * Validate a subtopic
     */
    private fun validateSubtopic(subtopic: SubtopicData, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(subtopic.id, "$path.id", errors)
        validateRequiredField(subtopic.name, "$path.name", errors)
        validateRequiredField(subtopic.description, "$path.description", errors)

        // Content should be present and not empty
        if (subtopic.content == null || subtopic.content.isEmpty()) {
            errors.add(
                ValidationError(
                    message = "Subtopic should have content",
                    path = path,
                    errorType = ValidationError.ErrorType.EMPTY_REQUIRED_ARRAY
                )
            )
        } else {
            // Validate the content blocks
            subtopic.content.forEachIndexed { index, contentBlock ->
                validateContentBlock(contentBlock, "$path.content[$index]", errors)
            }
        }

        // Resources are recommended but optional
        subtopic.resources?.forEachIndexed { index, resource ->
            validateResource(resource, "$path.resources[$index]", errors)
        }
    }

    /**
     * Validate a content block
     */
    private fun validateContentBlock(content: ContentBlock, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(content.type, "$path.type", errors)
        validateRequiredField(content.content, "$path.content", errors)

        // Validate content type is one of the allowed values
        if (!VALID_CONTENT_TYPES.contains(content.type.uppercase())) {
            errors.add(
                ValidationError(
                    message = "Content type must be one of: ${VALID_CONTENT_TYPES.joinToString()}",
                    path = "$path.type",
                    errorType = ValidationError.ErrorType.INVALID_DATA_FORMAT
                )
            )
        }

        // Metadata should be present for most content types
        if (content.metadata == null && CONTENT_TYPES_WITH_METADATA.contains(content.type.uppercase())) {
            errors.add(
                ValidationError(
                    message = "Metadata should be present for content type ${content.type}",
                    path = "$path.metadata",
                    errorType = ValidationError.ErrorType.MISSING_METADATA
                )
            )
        }

        // Validate specific content by type
        when (content.type.uppercase()) {
            "QUIZ" -> {
                // Should be a valid JSON string for quiz
                if (!content.content.startsWith("{") || !content.content.endsWith("}")) {
                    errors.add(
                        ValidationError(
                            message = "QUIZ content should be a valid JSON string",
                            path = "$path.content",
                            errorType = ValidationError.ErrorType.INVALID_DATA_FORMAT
                        )
                    )
                }
            }
            "IMAGE", "VIDEO", "DIAGRAM" -> {
                // Should be a path or URL
                if (!content.content.startsWith("http") && 
                    !content.content.startsWith("assets/") && 
                    !content.content.startsWith("/")) {
                    errors.add(
                        ValidationError(
                            message = "${content.type} content should be a valid path or URL",
                            path = "$path.content",
                            errorType = ValidationError.ErrorType.INVALID_DATA_FORMAT
                        )
                    )
                }
            }
        }
    }

    /**
     * Validate a resource
     */
    private fun validateResource(resource: ResourceData, path: String, errors: MutableList<ValidationError>) {
        validateRequiredField(resource.type, "$path.type", errors)
        validateRequiredField(resource.title, "$path.title", errors)
        validateRequiredField(resource.url, "$path.url", errors)

        // Validate resource type is one of the allowed values
        if (!VALID_RESOURCE_TYPES.contains(resource.type.uppercase())) {
            errors.add(
                ValidationError(
                    message = "Resource type must be one of: ${VALID_RESOURCE_TYPES.joinToString()}",
                    path = "$path.type",
                    errorType = ValidationError.ErrorType.INVALID_DATA_FORMAT
                )
            )
        }

        // URL should not be a placeholder example.com URL
        if (resource.url.contains("example.com")) {
            errors.add(
                ValidationError(
                    message = "Resource URL should not be a placeholder example.com URL",
                    path = "$path.url",
                    errorType = ValidationError.ErrorType.INVALID_DATA_FORMAT
                )
            )
        }
    }

    /**
     * Helper method to validate a required field is not null or blank
     */
    private fun validateRequiredField(value: String?, path: String, errors: MutableList<ValidationError>) {
        if (value.isNullOrBlank()) {
            errors.add(
                ValidationError(
                    message = "Required field '$path' is missing or empty",
                    path = path,
                    errorType = ValidationError.ErrorType.MISSING_REQUIRED_FIELD
                )
            )
        }
    }

    companion object {
        // Allowed content types from the schema
        private val VALID_CONTENT_TYPES = setOf(
            "TEXT", "IMAGE", "VIDEO", "QUIZ", "FLASHCARD", "DIAGRAM", "MINDMAP"
        )

        // Content types that should have metadata
        private val CONTENT_TYPES_WITH_METADATA = setOf(
            "IMAGE", "VIDEO", "QUIZ", "FLASHCARD", "DIAGRAM", "MINDMAP"
        )

        // Allowed resource types from the schema
        private val VALID_RESOURCE_TYPES = setOf(
            "ARTICLE", "VIDEO", "BOOK", "QUESTION_PAPER", "NOTES", "OTHER"
        )
    }
}