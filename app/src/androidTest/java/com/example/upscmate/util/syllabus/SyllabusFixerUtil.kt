package com.example.upscmate.util.syllabus

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.example.upscmate.data.model.syllabus.SyllabusData
import kotlinx.coroutines.runBlocking
import org.junit.Test
import timber.log.Timber
import java.io.File
import javax.inject.Inject

/**
 * Command-line utility for validating and fixing syllabus files
 * This can be run as an instrumented test, but it's primarily designed for direct use
 * during development to maintain syllabus file quality.
 */
class SyllabusFixerUtil {
    
    @Inject
    lateinit var syllabusFileUpdater: SyllabusFileUpdater
    
    @Inject
    lateinit var syllabusJsonLoader: SyllabusJsonLoader
    
    @Inject
    lateinit var syllabusValidator: SyllabusValidator
    
    @Inject
    lateinit var syllabusAssetManager: SyllabusAssetManager
    
    private val context: Context by lazy {
        InstrumentationRegistry.getInstrumentation().targetContext
    }
    
    /**
     * Run as a test to validate all syllabus files and print a report
     */
    @Test
    fun validateAllFiles() = runBlocking {
        // Initialize components if needed
        if (!::syllabusValidator.isInitialized) {
            initializeDependencies()
        }
        
        // Get all JSON files from assets
        val allFiles = syllabusAssetManager.getAllSyllabusJsonFiles()
        println("Found ${allFiles.size} syllabus JSON files to validate")
        
        // For each file, validate it
        val results = allFiles.map { fileName ->
            val result = syllabusJsonLoader.validateSyllabusFile(fileName)
            fileName to result
        }
        
        // Sort by number of errors
        val sortedResults = results.sortedByDescending { (_, result) -> result.errors.size }
        
        // Count total errors
        val totalErrors = results.sumOf { (_, result) -> result.errors.size }
        
        // Group errors by type
        val errorsByType = results.flatMap { (_, result) -> result.errors }
            .groupBy { it.errorType }
            .mapValues { it.value.size }
        
        // Log summary
        println("Validation summary: ${results.count { it.second.isValid }} valid files, ${results.count { !it.second.isValid }} invalid files")
        println("Total errors: $totalErrors")
        println("Errors by type: $errorsByType")
        
        // Log detailed errors for files with issues
        sortedResults.filter { !it.second.isValid }.forEach { (fileName, result) ->
            println("File $fileName has ${result.errors.size} errors:")
            result.errors.groupBy { it.errorType }.forEach { (errorType, errors) ->
                println("  $errorType: ${errors.size} errors")
                errors.take(5).forEach { error ->  // Show just first 5 of each type to avoid flooding logs
                    println("    - ${error.message} at ${error.path}")
                }
                if (errors.size > 5) {
                    println("    ... and ${errors.size - 5} more ${errorType.name} errors")
                }
            }
        }
    }
    
    /**
     * Run as a test to fix all syllabus files and save them to the external storage
     */
    @Test
    fun fixAndSaveAllFiles() = runBlocking {
        // Initialize components if needed
        if (!::syllabusFileUpdater.isInitialized) {
            initializeDependencies()
        }
        
        // Create output directory in external storage
        val outputDir = File(context.getExternalFilesDir(null), "fixed_syllabus")
        outputDir.mkdirs()
        
        println("Saving fixed syllabus files to ${outputDir.absolutePath}")
        
        // Fix all files
        val fixedCount = syllabusFileUpdater.fixAllSyllabusFiles(outputDir)
        
        println("Fixed and saved $fixedCount syllabus files")
        
        // Verify the fixes by validating the saved files
        println("Validating fixed files...")
        var totalErrors = 0
        
        outputDir.walkTopDown().filter { it.isFile && it.extension == "json" }.forEach { file ->
            val relativePath = file.relativeTo(outputDir).path
            println("Validating $relativePath...")
            
            val syllabusData = try {
                val json = file.readText()
                val moshi = com.squareup.moshi.Moshi.Builder()
                    .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                    .build()
                moshi.adapter(SyllabusData::class.java).fromJson(json)
            } catch (e: Exception) {
                println("Error parsing JSON: ${e.message}")
                null
            }
            
            if (syllabusData != null) {
                val result = syllabusValidator.validate(syllabusData)
                if (!result.isValid) {
                    totalErrors += result.errors.size
                    println("  File still has ${result.errors.size} errors")
                    result.errors.groupBy { it.errorType }.forEach { (errorType, errors) ->
                        println("    $errorType: ${errors.size} errors")
                    }
                } else {
                    println("  File is valid")
                }
            }
        }
        
        println("Validation complete. Fixed files have $totalErrors remaining errors.")
    }
    
    /**
     * Initialize dependencies for standalone use
     */
    private fun initializeDependencies() {
        // Initialize Timber
        if (Timber.forest().isEmpty()) {
            Timber.plant(Timber.DebugTree())
        }
        
        // Create components manually
        syllabusValidator = SyllabusValidator()
        syllabusAssetManager = SyllabusAssetManager(context)
        
        // Use Moshi builder 
        val moshi = com.squareup.moshi.Moshi.Builder()
            .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
            
        syllabusJsonLoader = SyllabusJsonLoader(
            context = context,
            assetManager = syllabusAssetManager,
            syllabusValidator = syllabusValidator,
            moshi = moshi
        )
        
        syllabusFileUpdater = SyllabusFileUpdater(
            context = context,
            syllabusValidator = syllabusValidator,
            syllabusJsonLoader = syllabusJsonLoader,
            syllabusAssetManager = syllabusAssetManager,
            moshi = moshi
        )
    }
}