@file:JvmName("SyllabusFileUpdater")

package com.example.upscmate.util.syllabus

import android.content.Context
import com.example.upscmate.data.model.syllabus.ChapterData
import com.example.upscmate.data.model.syllabus.ContentBlock
import com.example.upscmate.data.model.syllabus.ExamType
import com.example.upscmate.data.model.syllabus.ResourceData
import com.example.upscmate.data.model.syllabus.SubjectData
import com.example.upscmate.data.model.syllabus.SubtopicData
import com.example.upscmate.data.model.syllabus.SyllabusData
import com.example.upscmate.data.model.syllabus.TopicData
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility for updating syllabus files based on schema validation rules
 * This class can be used to fix common issues in syllabus files
 */
@Singleton
class SyllabusFileUpdater @Inject constructor(
    private val context: Context,
    private val syllabusValidator: SyllabusValidator,
    private val syllabusJsonLoader: SyllabusJsonLoader,
    private val syllabusAssetManager: SyllabusAssetManager,
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
) {
    // Cache the JSON adapter for better performance
    private val syllabusAdapter: JsonAdapter<SyllabusData> by lazy {
        moshi.adapter(SyllabusData::class.java).indent("  ")
    }

    /**
     * Fix common issues in all syllabus files
     * @param outputDir Directory to save the fixed JSON files
     * @return Number of files fixed
     */
    suspend fun fixAllSyllabusFiles(outputDir: File): Int {
        return withContext(Dispatchers.IO) {
            val allFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
            var fixedCount = 0
            
            // Create output directory if it doesn't exist
            if (!outputDir.exists()) {
                outputDir.mkdirs()
            }
            
            allFiles.forEach { fileName ->
                try {
                    val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
                    if (syllabusData != null) {
                        val validation = syllabusValidator.validate(syllabusData)
                        if (!validation.isValid) {
                            Timber.d("Fixing issues in $fileName")
                            val fixedSyllabus = fixSyllabusData(syllabusData, fileName)
                            
                            // Verify fixes
                            val verifiedResults = syllabusValidator.validate(fixedSyllabus)
                            if (verifiedResults.isValid) {
                                Timber.d("Successfully fixed all issues in $fileName")
                            } else {
                                Timber.w("Fixed some issues in $fileName, but ${verifiedResults.errors.size} errors remain")
                                verifiedResults.logErrors()
                            }
                            
                            // Save the fixed file
                            val outputFile = File(outputDir, fileName)
                            // Create parent directories if needed
                            outputFile.parentFile?.mkdirs()
                            
                            FileOutputStream(outputFile).use { fos ->
                                val json = syllabusAdapter.toJson(fixedSyllabus)
                                fos.write(json.toByteArray())
                            }
                            
                            fixedCount++
                        }
                    } else {
                        Timber.e("Failed to load syllabus data from $fileName")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error fixing $fileName: ${e.message}")
                }
            }
            
            fixedCount
        }
    }
    
    /**
     * Fix issues in a syllabus file based on the schema validation errors
     * @param syllabusData The original syllabus data
     * @param fileName The name of the file (for context in error messages)
     * @return The fixed syllabus data
     */
    private fun fixSyllabusData(syllabusData: SyllabusData, fileName: String): SyllabusData {
        val validation = syllabusValidator.validate(syllabusData)
        
        if (validation.isValid) {
            return syllabusData // Already valid, no fixes needed
        }
        
        Timber.d("Found ${validation.errors.size} issues to fix in $fileName")
        
        // Create a mutable copy of the syllabus data
        val fixedSyllabus = syllabusData.copy(
            examTypes = fixExamTypes(syllabusData.examTypes, fileName),
            subjects = fixSubjects(syllabusData.subjects, fileName)
        )
        
        return fixedSyllabus
    }
    
    /**
     * Fix issues with exam types
     */
    private fun fixExamTypes(examTypes: List<ExamType>, fileName: String): List<ExamType> {
        // Make sure there's exactly one exam type based on the file path
        val fixedExamTypes = when {
            fileName.startsWith("preliminary/") -> {
                // Ensure only prelims exam type
                listOf(
                    ExamType(
                        id = "prelims",
                        name = "Preliminary Examination",
                        description = "First stage of UPSC Civil Services Examination"
                    )
                )
            }
            fileName.startsWith("mains/") -> {
                // Ensure only mains exam type
                listOf(
                    ExamType(
                        id = "mains",
                        name = "Main Examination",
                        description = "Second stage of UPSC Civil Services Examination"
                    )
                )
            }
            fileName.startsWith("optionals/") -> {
                // Optionals are part of mains
                listOf(
                    ExamType(
                        id = "mains",
                        name = "Main Examination",
                        description = "Second stage of UPSC Civil Services Examination"
                    )
                )
            }
            else -> {
                // For other files, keep existing exam types but ensure they're valid
                val validExamTypes = examTypes.filter { 
                    !it.id.isNullOrBlank() && 
                    !it.name.isNullOrBlank() && 
                    !it.description.isNullOrBlank() 
                }
                
                if (validExamTypes.isEmpty()) {
                    // Fallback to a default
                    listOf(
                        ExamType(
                            id = "prelims",
                            name = "Preliminary Examination",
                            description = "First stage of UPSC Civil Services Examination"
                        )
                    )
                } else {
                    validExamTypes
                }
            }
        }
        
        return fixedExamTypes
    }
    
    /**
     * Fix issues with subjects
     */
    private fun fixSubjects(subjects: List<SubjectData>, fileName: String): List<SubjectData> {
        val fixedSubjects = subjects.map { subject ->
            fixSubject(subject, fileName)
        }
        
        return fixedSubjects
    }
    
    /**
     * Fix issues with a single subject
     */
    private fun fixSubject(subject: SubjectData, fileName: String): SubjectData {
        // Fix required fields that might be missing
        val fixedDescription = subject.description.takeIf { !it.isNullOrBlank() } 
            ?: "Description for ${subject.name}"
        
        // Fix type capitalization
        val fixedType = when (subject.type.uppercase()) {
            "PRELIMINARY" -> "PRELIMINARY"
            "MAINS" -> "MAINS"
            "OPTIONAL" -> "OPTIONAL"
            else -> when {
                fileName.startsWith("preliminary/") -> "PRELIMINARY"
                fileName.startsWith("mains/") -> "MAINS"
                fileName.startsWith("optionals/") -> "OPTIONAL"
                else -> subject.type // Keep as is if we can't determine
            }
        }
        
        // Fix chapters or subSubjects if needed
        val fixedChapters = if ((subject.chapters == null || subject.chapters.isEmpty()) &&
            (subject.subSubjects == null || subject.subSubjects.isEmpty())) {
            // Create a default chapter if both are empty
            listOf(
                ChapterData(
                    id = "${subject.id}_chapter1",
                    name = "Introduction to ${subject.name}",
                    description = "Overview of ${subject.name}",
                    importance = 3,
                    topics = listOf(
                        TopicData(
                            id = "${subject.id}_chapter1_topic1",
                            name = "Getting Started",
                            description = "Introduction to the basics",
                            importance = 3,
                            subtopics = listOf(
                                SubtopicData(
                                    id = "${subject.id}_chapter1_topic1_subtopic1",
                                    name = "Key Concepts",
                                    description = "Fundamental concepts to understand",
                                    content = listOf(
                                        ContentBlock(
                                            type = "TEXT",
                                            content = "This is a placeholder content for ${subject.name}. Please replace with actual content.",
                                            metadata = null
                                        )
                                    ),
                                    resources = listOf(
                                        ResourceData(
                                            type = "ARTICLE",
                                            title = "Introduction to ${subject.name}",
                                            url = "https://upsc.gov.in",
                                            notes = "Official resource for reference"
                                        )
                                    )
                                )
                            )
                        )
                    )
                )
            )
        } else {
            subject.chapters
        }
        
        return subject.copy(
            description = fixedDescription,
            type = fixedType,
            chapters = fixedChapters
        )
    }

    /**
     * Extract a directory name for a syllabus file based on its type
     */
    private fun getDirectoryFromSubjectType(type: String): String {
        return when (type.uppercase()) {
            "PRELIMINARY" -> "preliminary"
            "MAINS" -> "mains"
            "OPTIONAL" -> "optionals"
            else -> "other"
        }
    }

    /**
     * Update the file path based on subject type to ensure consistent organization
     */
    fun getProperFilePath(subject: SubjectData, currentPath: String): String {
        val fileName = currentPath.substringAfterLast("/")
        val targetDir = getDirectoryFromSubjectType(subject.type)
        
        return if (currentPath.contains("/$targetDir/")) {
            // Already in the correct directory
            currentPath
        } else {
            // Move to the correct directory
            "$targetDir/$fileName"
        }
    }
}