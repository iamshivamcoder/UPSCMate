package com.example.upscmate.util.syllabus

import android.content.SharedPreferences
import android.util.Log
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Responsible for initializing syllabus data from JSON files
 */
@Singleton
class SyllabusInitializer @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val topicRepository: TopicRepository,
    private val syllabusJsonLoader: SyllabusJsonLoader,
    @Named("syllabusPrefs") private val syllabusPrefs: SharedPreferences
) {
    companion object {
        private const val TAG = "SyllabusInitializer"
        private const val KEY_SYLLABUS_VERSION = "syllabus_version"
        private const val KEY_SYLLABUS_INITIALIZED = "syllabus_initialized"
        private const val CURRENT_VERSION = "1.0.0"
    }

    /**
     * Initialize or update the syllabus data from JSON files
     * @param forceReload If true, forces reinitialization regardless of current state
     * @param isUpdate If true, updates existing data instead of reloading
     * @return true if initialization/update was performed, false if it was skipped
     */
    suspend fun initializeSyllabusIfNeeded(
        forceReload: Boolean = true,
        isUpdate: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        if (!forceReload) {
            val initialized = syllabusPrefs.getBoolean(KEY_SYLLABUS_INITIALIZED, false)
            val version = syllabusPrefs.getString(KEY_SYLLABUS_VERSION, null)
            if (initialized && version == CURRENT_VERSION) {
                Timber.d("Syllabus already initialized with version $version")
                return@withContext false
            }
        }

        try {
            // Clear previous initialization flag if needed
            if (!isUpdate) {
                syllabusPrefs.edit()
                    .putBoolean(KEY_SYLLABUS_INITIALIZED, false)
                    .apply()
                
                Timber.d("Initializing syllabus data from JSON...")
                
                // Ensure all subject references exist before loading topics
                topicRepository.ensureSubjectsInMainTable()
            } else {
                Timber.d("Updating syllabus data from JSON...")
            }
            
            // List of all syllabus files to process
            val syllabusFiles = listOf(
                "history_syllabus.json",
                "geography_syllabus.json",
                "polity_syllabus.json",
                "economy_syllabus.json",
                "environment_syllabus.json",
                "science_tech_syllabus.json",
                "prelims_gs_syllabus.json",
                "csat_syllabus.json",
                "gs_paper1_syllabus.json",
                "gs_paper2_syllabus.json",
                "gs_paper3_syllabus.json",
                "gs_paper4_syllabus.json",
                "essay_syllabus.json",
                "optional_subjects_syllabus.json"
            )
            
            var totalLoaded = 0
            
            // Process each file
            syllabusFiles.forEach { fileName ->
                val count = if (isUpdate) {
                    subjectRepository.updateSyllabusFromJson(fileName)
                } else {
                    subjectRepository.loadSyllabusFromJson(fileName)
                }
                Timber.d("${if (isUpdate) "Updated" else "Loaded"} $count subjects from $fileName")
                totalLoaded += count
            }
            
            // Mark as initialized with current version
            syllabusPrefs.edit()
                .putBoolean(KEY_SYLLABUS_INITIALIZED, true)
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .apply()
            
            Timber.d("Total subjects ${if (isUpdate) "updated" else "loaded"}: $totalLoaded")
            return@withContext true
        } catch (e: Exception) {
            Timber.e(e, "Error ${if (isUpdate) "updating" else "initializing"} syllabus data")
            throw e
        }
    }

    /**
     * Updates the syllabus data from JSON files, regardless of initialization status
     * @return Number of subjects updated
     */
    suspend fun updateSyllabusData(): Int = withContext(Dispatchers.IO) {
        var totalUpdated = 0
        
        try {
            // Update history syllabus
            val historyUpdated = subjectRepository.updateSyllabusFromJson("history_syllabus.json")
            Log.d(TAG, "Updated $historyUpdated entities from history_syllabus.json")
            totalUpdated += historyUpdated
            
            // Update additional preliminary syllabus files
            val geographyUpdated = subjectRepository.updateSyllabusFromJson("geography_syllabus.json")
            Log.d(TAG, "Updated $geographyUpdated entities from geography_syllabus.json")
            totalUpdated += geographyUpdated
            
            val polityUpdated = subjectRepository.updateSyllabusFromJson("polity_syllabus.json")
            Log.d(TAG, "Updated $polityUpdated entities from polity_syllabus.json")
            totalUpdated += polityUpdated
            
            val economyUpdated = subjectRepository.updateSyllabusFromJson("economy_syllabus.json")
            Log.d(TAG, "Updated $economyUpdated entities from economy_syllabus.json")
            totalUpdated += economyUpdated
            
            val environmentUpdated = subjectRepository.updateSyllabusFromJson("environment_syllabus.json")
            Log.d(TAG, "Updated $environmentUpdated entities from environment_syllabus.json")
            totalUpdated += environmentUpdated
            
            val scienceTechUpdated = subjectRepository.updateSyllabusFromJson("science_tech_syllabus.json")
            Log.d(TAG, "Updated $scienceTechUpdated entities from science_tech_syllabus.json")
            totalUpdated += scienceTechUpdated
            
            val prelimsGsUpdated = subjectRepository.updateSyllabusFromJson("prelims_gs_syllabus.json")
            Log.d(TAG, "Updated $prelimsGsUpdated entities from prelims_gs_syllabus.json")
            totalUpdated += prelimsGsUpdated
            
            val csatUpdated = subjectRepository.updateSyllabusFromJson("csat_syllabus.json")
            Log.d(TAG, "Updated $csatUpdated entities from csat_syllabus.json")
            totalUpdated += csatUpdated
            
            // Update mains syllabus files
            val gs1Updated = subjectRepository.updateSyllabusFromJson("gs_paper1_syllabus.json")
            Log.d(TAG, "Updated $gs1Updated entities from gs_paper1_syllabus.json")
            totalUpdated += gs1Updated
            
            val gs2Updated = subjectRepository.updateSyllabusFromJson("gs_paper2_syllabus.json")
            Log.d(TAG, "Updated $gs2Updated entities from gs_paper2_syllabus.json")
            totalUpdated += gs2Updated
            
            val gs3Updated = subjectRepository.updateSyllabusFromJson("gs_paper3_syllabus.json")
            Log.d(TAG, "Updated $gs3Updated entities from gs_paper3_syllabus.json")
            totalUpdated += gs3Updated
            
            val gs4Updated = subjectRepository.updateSyllabusFromJson("gs_paper4_syllabus.json")
            Log.d(TAG, "Updated $gs4Updated entities from gs_paper4_syllabus.json")
            totalUpdated += gs4Updated
            
            val essayUpdated = subjectRepository.updateSyllabusFromJson("essay_syllabus.json")
            Log.d(TAG, "Updated $essayUpdated entities from essay_syllabus.json")
            totalUpdated += essayUpdated
            
            // Update optional subject
            val optionalUpdated = subjectRepository.updateSyllabusFromJson("optional_subjects_syllabus.json")
            Log.d(TAG, "Updated $optionalUpdated entities from optional_subjects_syllabus.json")
            totalUpdated += optionalUpdated
            
            // Update version even if already initialized
            syllabusPrefs.edit()
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .apply()
            
            return@withContext totalUpdated
        } catch (e: Exception) {
            Log.e(TAG, "Error updating syllabus data", e)
            throw e
        }
    }
}