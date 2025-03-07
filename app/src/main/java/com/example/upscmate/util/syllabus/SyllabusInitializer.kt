package com.example.upscmate.util.syllabus

import android.content.SharedPreferences
import android.util.Log
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
     * Initialize the syllabus data from JSON files if needed
     * @return true if initialization was performed, false if it was skipped (already initialized)
     */
    suspend fun initializeSyllabusIfNeeded(): Boolean = withContext(Dispatchers.IO) {
        // These variables are used to track whether the syllabus has already been initialized and what version it is.
        // They are currently commented out because we are forcing reinitialization every time for testing purposes.
        // val initialized = syllabusPrefs.getBoolean(KEY_SYLLABUS_INITIALIZED, false)
        // val version = syllabusPrefs.getString(KEY_SYLLABUS_VERSION, null)
        // if (initialized && version == CURRENT_VERSION) {
        //    Log.d(TAG, "Syllabus already initialized with version $version")
        //    return@withContext false
        // }

        // Force reinitialization every time for testing
        try {
            // Clear previous initialization flag
            syllabusPrefs.edit()
                .putBoolean(KEY_SYLLABUS_INITIALIZED, false)
                .apply()
            
            Log.d(TAG, "Initializing syllabus data from JSON...")
            
            // Ensure all subject references exist before loading topics
            Log.d(TAG, "Ensuring all subject references exist in the main subjects table")
            topicRepository.ensureSubjectsInMainTable()

            // Load history syllabus
            val historyCount = subjectRepository.loadSyllabusFromJson("history_syllabus.json")
            Log.d(TAG, "Loaded $historyCount subjects from history_syllabus.json")
            
            // Load additional preliminary syllabus files
            val geographyCount = subjectRepository.loadSyllabusFromJson("geography_syllabus.json")
            Log.d(TAG, "Loaded $geographyCount subjects from geography_syllabus.json")
            
            val polityCount = subjectRepository.loadSyllabusFromJson("polity_syllabus.json")
            Log.d(TAG, "Loaded $polityCount subjects from polity_syllabus.json")
            
            val economyCount = subjectRepository.loadSyllabusFromJson("economy_syllabus.json")
            Log.d(TAG, "Loaded $economyCount subjects from economy_syllabus.json")
            
            // Load mains syllabus files
            val gs1Count = subjectRepository.loadSyllabusFromJson("gs_paper1_syllabus.json")
            Log.d(TAG, "Loaded $gs1Count subjects from gs_paper1_syllabus.json")
            
            // Mark as initialized with current version
            syllabusPrefs.edit()
                .putBoolean(KEY_SYLLABUS_INITIALIZED, true)
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .apply()
            
            // Log total subjects loaded
            Log.d(TAG, "Total subjects loaded: ${historyCount + geographyCount + polityCount + economyCount + gs1Count}")
            
            return@withContext true
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing syllabus data", e)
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
            
            // Update mains syllabus files
            val gs1Updated = subjectRepository.updateSyllabusFromJson("gs_paper1_syllabus.json")
            Log.d(TAG, "Updated $gs1Updated entities from gs_paper1_syllabus.json")
            totalUpdated += gs1Updated
            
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