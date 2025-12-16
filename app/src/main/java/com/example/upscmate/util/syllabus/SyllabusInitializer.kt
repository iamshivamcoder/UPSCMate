package com.example.upscmate.util.syllabus

import android.content.SharedPreferences
import com.example.upscmate.data.remote.SyllabusRemoteDataSource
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
    private val syllabusRemoteDataSource: SyllabusRemoteDataSource,
    @Named("syllabusPrefs") private val syllabusPrefs: SharedPreferences
) {

    suspend fun updateSyllabusFromRemote() {
        try {
            val remoteSyllabus = syllabusRemoteDataSource.getRemoteSyllabus()
            val localVersion = syllabusPrefs.getString(KEY_SYLLABUS_VERSION, "0.0.0")
            if (remoteSyllabus.version > (localVersion ?: "0.0.0")) {
                val (subjects, topics) = syllabusJsonLoader.convertToEntities(remoteSyllabus)
                subjectRepository.deleteAllSubjects()
                topicRepository.deleteAllTopics()
                subjectRepository.insertSubjects(subjects)
                topicRepository.insertTopics(topics)
                syllabusPrefs.edit().putString(KEY_SYLLABUS_VERSION, remoteSyllabus.version).apply()
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating syllabus from remote")
        }
    }

    companion object {
        private const val TAG = "SyllabusInitializer"
        private const val KEY_SYLLABUS_VERSION = "syllabus_version"
        private const val KEY_SYLLABUS_INITIALIZED = "syllabus_initialized"
        private const val KEY_SYLLABUS_VALIDATED = "syllabus_validated"
        private const val CURRENT_VERSION = "1.0.0"

        // Centralized list of syllabus files to avoid duplication
        val SYLLABUS_FILES = SyllabusConstants.ALL_SYLLABUS_FILES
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

            // First validate all syllabus files
            val validationResults = validateAllSyllabusFiles()
            val allValid = validationResults.all { it.second.isValid }

            if (!allValid) {
                Timber.w("Some syllabus files have validation errors. Please check the logs.")
                // We'll continue anyway but log the errors
                validationResults.filter { !it.second.isValid }.forEach { (fileName, result) ->
                    Timber.w("File $fileName has ${result.errors.size} validation errors")
                    result.logErrors()
                }
            }

            var totalLoaded = 0

            // Process each file
            for (fileName in SYLLABUS_FILES) {
                try {
                    val count = if (isUpdate) {
                        subjectRepository.updateSyllabusFromJson(fileName)
                    } else {
                        subjectRepository.loadSyllabusFromJson(fileName)
                    }
                    Timber.d("${if (isUpdate) "Updated" else "Loaded"} $count subjects from $fileName")
                    totalLoaded += count
                } catch (e: Exception) {
                    Timber.e(e, "Error processing $fileName: ${e.message}")
                }
            }

            // Mark as initialized with current version
            syllabusPrefs.edit()
                .putBoolean(KEY_SYLLABUS_INITIALIZED, true)
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .putBoolean(KEY_SYLLABUS_VALIDATED, allValid)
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
            // Validate all files before updating
            val validationResults = validateAllSyllabusFiles()
            val allValid = validationResults.all { it.second.isValid }

            if (!allValid) {
                Timber.w("Some syllabus files have validation errors. Updates may not be complete.")
                validationResults.filter { !it.second.isValid }.forEach { (fileName, result) ->
                    Timber.w("File $fileName has ${result.errors.size} validation errors")
                }
            }

            // Use the centralized list of files for consistency
            for (fileName in SYLLABUS_FILES) {
                try {
                    val updated = subjectRepository.updateSyllabusFromJson(fileName)
                    Timber.d("Updated $updated entities from $fileName")
                    totalUpdated += updated
                } catch (e: Exception) {
                    Timber.e(e, "Error updating $fileName: ${e.message}")
                }
            }

            // Update version even if already initialized
            syllabusPrefs.edit()
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .putBoolean(KEY_SYLLABUS_VALIDATED, allValid)
                .apply()

            return@withContext totalUpdated
        } catch (e: Exception) {
            Timber.e(e, "Error updating syllabus data")
            throw e
        }
    }

    /**
     * Validates all syllabus files and returns the results
     */
    suspend fun validateAllSyllabusFiles(): List<Pair<String, SyllabusValidator.ValidationResult>> {
        return withContext(Dispatchers.IO) {
            val results = mutableListOf<Pair<String, SyllabusValidator.ValidationResult>>()

            for (fileName in SYLLABUS_FILES) {
                try {
                    Timber.d("Validating $fileName")
                    val result = syllabusJsonLoader.validateSyllabusFile(fileName)
                    results.add(fileName to result)

                    if (!result.isValid) {
                        Timber.w("$fileName has ${result.errors.size} validation errors")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error validating $fileName")
                    results.add(fileName to SyllabusValidator.ValidationResult.invalid(
                        listOf(
                            SyllabusValidator.ValidationError(
                                message = "Exception during validation: ${e.message}",
                                path = "root",
                                errorType = SyllabusValidator.ValidationError.ErrorType.INVALID_DATA_FORMAT
                            )
                        )
                    ))
                }
            }

            results
        }
    }
}
