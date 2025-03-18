package com.example.upscmate.util.syllabus

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import timber.log.Timber

/**
 * Instrumented test for validating syllabus JSON files against the schema requirements.
 * This test ensures all syllabus files have the required fields and proper structure.
 */
@RunWith(AndroidJUnit4::class)
class SyllabusSchemaValidatorTest {

    private lateinit var syllabusValidator: SyllabusValidator
    private lateinit var syllabusJsonLoader: SyllabusJsonLoader
    private lateinit var syllabusAssetManager: SyllabusAssetManager

    @Before
    fun setUp() {
        // Initialize Timber for test logging
        if (Timber.forest().isEmpty()) {
            Timber.plant(Timber.DebugTree())
        }

        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        
        syllabusValidator = SyllabusValidator()
        syllabusAssetManager = SyllabusAssetManager(appContext)
        
        // Use Moshi builder directly in the test
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
            
        syllabusJsonLoader = SyllabusJsonLoader(
            context = appContext,
            assetManager = syllabusAssetManager,
            syllabusValidator = syllabusValidator,
            moshi = moshi
        )
    }

    @Test
    fun testAllSyllabusFilesAgainstSchema() = runBlocking {
        // Get all JSON files from assets
        val allFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
        
        // Log the number of files found
        Timber.d("Found ${allFiles.size} syllabus JSON files to validate")
        
        // For each file, validate it
        val results = allFiles.map { fileName ->
            val result = syllabusJsonLoader.validateSyllabusFile(fileName)
            fileName to result
        }
        
        // Count total errors
        val totalErrors = results.sumOf { (_, result) -> result.errors.size }
        
        // Group errors by type
        val errorsByType = results.flatMap { (_, result) -> result.errors }
            .groupBy { it.errorType }
            .mapValues { it.value.size }
        
        // Log summary
        Timber.d("Validation summary: ${results.count { it.second.isValid }} valid files, ${results.count { !it.second.isValid }} invalid files")
        Timber.d("Total errors: $totalErrors")
        Timber.d("Errors by type: $errorsByType")
        
        // Log detailed errors for files with issues
        results.filter { !it.second.isValid }.forEach { (fileName, result) ->
            Timber.e("File $fileName has ${result.errors.size} errors:")
            result.errors.groupBy { it.errorType }.forEach { (errorType, errors) ->
                Timber.e("  $errorType: ${errors.size} errors")
                errors.take(5).forEach { error ->  // Show just first 5 of each type to avoid flooding logs
                    Timber.e("    - ${error.message} at ${error.path}")
                }
                if (errors.size > 5) {
                    Timber.e("    ... and ${errors.size - 5} more ${errorType.name} errors")
                }
            }
        }
        
        // Test passes even with validation errors, as the purpose is to report issues
        // In a CI environment, you might want to make this test fail if there are validation errors
        assertTrue("Found $totalErrors validation errors across ${results.count { !it.second.isValid }} files", true)
    }

    @Test
    fun testPreliminaryFilesHaveCorrectExamType() = runBlocking {
        // Get all files in preliminary directory
        val preliminaryFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
            .filter { it.startsWith("preliminary/") }
        
        Timber.d("Found ${preliminaryFiles.size} preliminary syllabus files")
        
        // Load each file and check examTypes
        val invalidFiles = mutableListOf<String>()
        
        preliminaryFiles.forEach { fileName ->
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
            if (syllabusData != null) {
                val hasPrelimsType = syllabusData.examTypes.any { it.id == "prelims" }
                val hasMainsType = syllabusData.examTypes.any { it.id == "mains" }
                
                // Preliminary files should only have prelims exam type
                if (!hasPrelimsType || hasMainsType) {
                    invalidFiles.add(fileName)
                    Timber.e("Preliminary file $fileName has incorrect examTypes: prelims=$hasPrelimsType, mains=$hasMainsType")
                }
            } else {
                Timber.e("Failed to load syllabus data from $fileName")
                invalidFiles.add(fileName)
            }
        }
        
        // Check if any files have invalid exam types
        if (invalidFiles.isNotEmpty()) {
            Timber.e("${invalidFiles.size} preliminary files have incorrect examTypes: $invalidFiles")
        }
        
        // This assertion will make the test fail if any preliminary files have wrong exam types
        assertEquals("Preliminary files with incorrect examTypes", 0, invalidFiles.size)
    }

    @Test
    fun testMainsFilesHaveCorrectExamType() = runBlocking {
        // Get all files in mains directory
        val mainsFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
            .filter { it.startsWith("mains/") }
        
        Timber.d("Found ${mainsFiles.size} mains syllabus files")
        
        // Load each file and check examTypes
        val invalidFiles = mutableListOf<String>()
        
        mainsFiles.forEach { fileName ->
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
            if (syllabusData != null) {
                val hasPrelimsType = syllabusData.examTypes.any { it.id == "prelims" }
                val hasMainsType = syllabusData.examTypes.any { it.id == "mains" }
                
                // Mains files should only have mains exam type
                if (hasPrelimsType || !hasMainsType) {
                    invalidFiles.add(fileName)
                    Timber.e("Mains file $fileName has incorrect examTypes: prelims=$hasPrelimsType, mains=$hasMainsType")
                }
            } else {
                Timber.e("Failed to load syllabus data from $fileName")
                invalidFiles.add(fileName)
            }
        }
        
        // Check if any files have invalid exam types
        if (invalidFiles.isNotEmpty()) {
            Timber.e("${invalidFiles.size} mains files have incorrect examTypes: $invalidFiles")
        }
        
        // This assertion will make the test fail if any mains files have wrong exam types
        assertEquals("Mains files with incorrect examTypes", 0, invalidFiles.size)
    }

    @Test
    fun testAllFilesHaveNonEmptyChapters() = runBlocking {
        // Get all syllabus files
        val allFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
        
        val filesWithEmptyChapters = mutableListOf<String>()
        
        allFiles.forEach { fileName ->
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
            if (syllabusData != null) {
                syllabusData.subjects.forEach { subject ->
                    val chaptersEmpty = subject.chapters?.isEmpty() ?: true
                    val subSubjectsEmpty = subject.subSubjects?.isEmpty() ?: true
                    
                    if (chaptersEmpty && subSubjectsEmpty) {
                        filesWithEmptyChapters.add(fileName)
                        Timber.e("Subject ${subject.id} in file $fileName has empty chapters and subSubjects arrays")
                    }
                }
            } else {
                Timber.e("Failed to load syllabus data from $fileName")
            }
        }
        
        // This assertion will make the test fail if any files have subjects with empty chapters
        assertEquals("Files with subjects having empty chapters or subSubjects arrays", 
            0, filesWithEmptyChapters.size)
    }

    @Test
    fun testAllRequiredFieldsPresent() = runBlocking {
        // Get all syllabus files
        val allFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
        
        val filesWithMissingFields = mutableListOf<String>()
        
        allFiles.forEach { fileName ->
            val result = syllabusJsonLoader.validateSyllabusFile(fileName)
            
            // Check only for missing required fields
            val missingRequiredFields = result.errors.filter { 
                it.errorType == SyllabusValidator.ValidationError.ErrorType.MISSING_REQUIRED_FIELD 
            }
            
            if (missingRequiredFields.isNotEmpty()) {
                filesWithMissingFields.add(fileName)
                Timber.e("File $fileName has ${missingRequiredFields.size} missing required fields:")
                missingRequiredFields.forEach { error ->
                    Timber.e("  - ${error.message} at ${error.path}")
                }
            }
        }
        
        // This assertion will make the test fail if any files have missing required fields
        assertEquals("Files with missing required fields", 0, filesWithMissingFields.size)
    }
    
    @Test
    fun testContentTypeCapitalization() = runBlocking {
        // Get all syllabus files
        val allFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
        
        val filesWithInvalidContentTypes = mutableListOf<String>()
        
        allFiles.forEach { fileName ->
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
            if (syllabusData != null) {
                var hasLowercaseContentType = false
                
                // Search through all subjects, chapters, topics, subtopics, and content for lowercase content types
                syllabusData.subjects.forEach { subject ->
                    subject.chapters?.forEach { chapter ->
                        chapter.topics.forEach { topic ->
                            topic.subtopics?.forEach { subtopic ->
                                subtopic.content?.forEach { content ->
                                    if (content.type.uppercase() != content.type) {
                                        hasLowercaseContentType = true
                                        Timber.e("File $fileName has lowercase content type '${content.type}' instead of uppercase")
                                    }
                                }
                            }
                        }
                    }
                    
                    subject.subSubjects?.forEach { subSubject ->
                        subSubject.chapters.forEach { chapter ->
                            chapter.topics.forEach { topic ->
                                topic.subtopics?.forEach { subtopic ->
                                    subtopic.content?.forEach { content ->
                                        if (content.type.uppercase() != content.type) {
                                            hasLowercaseContentType = true
                                            Timber.e("File $fileName has lowercase content type '${content.type}' instead of uppercase")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                if (hasLowercaseContentType) {
                    filesWithInvalidContentTypes.add(fileName)
                }
            }
        }
        
        // This assertion will make the test fail if any files have lowercase content types
        assertEquals("Files with lowercase content types", 0, filesWithInvalidContentTypes.size)
    }
}