package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.model.syllabus.SubjectType
import com.example.upscmate.util.syllabus.SyllabusConstants
import com.example.upscmate.util.syllabus.SyllabusJsonLoader
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository class for handling syllabus JSON operations
 */
@Singleton
class SyllabusJsonManager @Inject constructor(
    private val syllabusJsonLoader: SyllabusJsonLoader,
    private val topicRepository: TopicRepository,
    private val subjectDao: com.example.upscmate.data.database.dao.syllabus.SubjectDao
) {
    companion object {
        // Use constants from SyllabusConstants
        private val SUBJECT_FILE_MAP = SyllabusConstants.SUBJECT_FILE_MAP
    }

    // List of syllabus JSON files to load/update
    private val fileNames = SyllabusConstants.ALL_SYLLABUS_FILES

    /**
     * Updates existing syllabus with content from JSON
     * @param fileName Name of the JSON file to update from
     * @return Number of entities updated
     */
    suspend fun updateSyllabusFromJson(fileName: String): Int {
        try {
            Timber.d("🔄 Updating syllabus from JSON: $fileName")

            // Load the syllabus data from JSON
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
            if (syllabusData == null) {
                Timber.e("❌ Failed to load syllabus data from $fileName - file missing or invalid format")
                return 0
            }

            // Convert to database entities and handle null results
            val convertResult = syllabusJsonLoader.convertToEntities(syllabusData)
            val subjects = convertResult.first
            val topics = convertResult.second

            Timber.d("📊 Parsed ${subjects.size} subjects and ${topics.size} topics from $fileName")

            if (subjects.isEmpty()) {
                Timber.w("⚠️ No subjects found in $fileName")
                return 0
            }
            
            // First ensure all required subjects exist in the database to prevent foreign key errors
            // topicRepository.ensureSubjectsInMainTable() // Removed as per refactoring goals

            var updatedCount = 0

            // Update existing subjects
            subjects.forEach { subject ->
                try {
                    // Subject doesn't exist, insert it as new
                    Timber.d("Subject '${subject.name}' (ID: ${subject.subjectId}) not found. Inserting as new.")
                    subjectDao.insertSubject(subject)
                    updatedCount++
                } catch (e: Exception) {
                    Timber.e(e, "Error updating subject ${subject.name}: ${e.message}")
                }
            }

            // Update existing topics or insert new ones
            topics.forEach { topic ->
                try {
                    val existingTopic = topicRepository.getTopicById(topic.id)
                    if (existingTopic != null) {
                        // Topic already exists, preserve its details.
                        Timber.d("Topic '${topic.name}' (ID: ${topic.id}) already exists. Preserving user modifications.")
                        // No update call is made to the repository for existing topics.
                        // updatedCount is not incremented as no update is performed.
                    } else {
                        // Insert new topic
                        Timber.d("Topic '${topic.name}' (ID: ${topic.id}) not found. Inserting as new.")
                        topicRepository.insertTopic(topic)
                        updatedCount++ // Increment count only for new insertions
                        Timber.d("Inserted new topic: ${topic.name} (ID: ${topic.id})")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error updating topic ${topic.name}: ${e.message}")
                }
            }

            return updatedCount
        } catch (e: Exception) {
            Timber.e(e, "Error updating syllabus from JSON: ${e.message}")
            throw e
        }
    }

    /**
     * Loads syllabus data from JSON file and stores it in the database
     * @param fileName Name of the JSON file to load
     * @return Number of entities loaded
     */
    suspend fun loadSyllabusFromJson(fileName: String): Int {
        try {
            Timber.d("🚀 Loading syllabus from JSON: $fileName")

            // Load the syllabus data from JSON
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName)
            if (syllabusData == null) {
                Timber.e("❌ Failed to load syllabus data from $fileName - file missing or invalid format")
                return 0
            }

            // Convert to database entities and handle null results
            val convertResult = syllabusJsonLoader.convertToEntities(syllabusData)
            val subjects = convertResult.first
            val topics = convertResult.second

            Timber.d("📊 Parsed ${subjects.size} subjects and ${topics.size} topics from $fileName")

            if (subjects.isEmpty()) {
                Timber.w("⚠️ No subjects found in $fileName")
                return 0
            }
            
            // First ensure all required subjects exist in the database to prevent foreign key errors
            // topicRepository.ensureSubjectsInMainTable() // Removed as per refactoring goals

            var loadedCount = 0

            // Insert subjects
            subjects.forEach { subject ->
                try {
                    // Insert new subject
                    subjectDao.insertSubject(subject)
                    loadedCount++
                    Timber.d("Inserted new subject: ${subject.name} with ID ${subject.subjectId}")
                } catch (e: Exception) {
                    Timber.e(e, "Error loading subject ${subject.name}: ${e.message}")
                }
            }

            // Insert topics
            topics.forEach { topic ->
                try {
                    // Insert new topic only if it doesn't exist
                    val existingTopic = topicRepository.getTopicById(topic.id)
                    if (existingTopic == null) {
                        topicRepository.insertTopic(topic)
                        loadedCount++
                        Timber.d("Inserted new topic: ${topic.name} (ID: ${topic.id})")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error loading topic ${topic.name}: ${e.message}")
                }
            }

            return loadedCount
        } catch (e: Exception) {
            Timber.e(e, "Error loading syllabus from JSON: ${e.message}")
            throw e
        }
    }

    /**
     * Updates syllabus for a specific subject ID
     * @param subjectId The ID of the subject to update
     * @return Number of entities updated
     */
    suspend fun updateSyllabusFromJsonForSubject(subjectId: Long): Int {
        try {
            // Look up the file path for this subject ID
            val filePath = SUBJECT_FILE_MAP[subjectId]

            if (filePath != null) {
                Timber.d("📋 Updating syllabus for subject ID $subjectId from $filePath")
                val count = updateSyllabusFromJson(filePath)
                Timber.d("✅ Updated $count entries for subject ID $subjectId")
                return count
            } else {
                // Fallback to a default file path if the subject ID is not found
                val fallbackFilePath = SUBJECT_FILE_MAP.values.firstOrNull()
                if (fallbackFilePath != null) {
                    Timber.d("📋 Updating syllabus for subject ID $subjectId from fallback file $fallbackFilePath")
                    val count = updateSyllabusFromJson(fallbackFilePath)
                    Timber.d("✅ Updated $count entries for subject ID $subjectId")
                    return count
                } else {
                    Timber.w("❓ No file path mapping found for subject ID $subjectId and no fallback file available")
                    return 0
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "❌ Error updating syllabus for subject ID $subjectId: ${e.message}")
            return 0
        }
    }

    /**
     * Force updates GS Paper III syllabus data from JSON
     * @return Number of entities updated
     */
    suspend fun forceUpdateGsPaper3Syllabus(): Int {
        // Simply use the dedicated method with the known subject ID
        return updateGsPaper3SyllabusDirectly()
    }

    /**
     * Update syllabus specific to the GS Paper III from a direct file reference,
     * bypassing any path resolution issues
     * @return Number of entities updated
     */
    suspend fun updateGsPaper3SyllabusDirectly(): Int {
        // Direct reference to gs_paper3_syllabus.json with explicit path
        val directPath = "syllabus/mains/gs_paper3_syllabus.json"
        try {
            Timber.d("📋 Directly updating GS Paper III from $directPath")
            val count = updateSyllabusFromJson(directPath)
            Timber.d("✅ Direct update of GS Paper III completed with $count changes")
            return count
        } catch (e: Exception) {
            Timber.e(e, "❌ Error during direct update of GS Paper III: ${e.message}")
            return 0
        }
    }

    /**
     * Force updates syllabus data from JSON files
     * This will load new topics that have been added to the JSON files
     * @return Pair<Int, Long> containing the number of updates and execution time
     */
    suspend fun updateSyllabusFromJson(): Pair<Int, Long> {
        Timber.d("⭐ Starting syllabus update from JSON")
        val startTime = System.currentTimeMillis()

        var totalUpdated = 0
        var successfulFiles = 0
        var failedFiles = 0

        // First update GS Paper III directly using the direct file path method
        try {
            val gsPaper3Count = updateGsPaper3SyllabusDirectly()
            if (gsPaper3Count > 0) {
                Timber.d("✅ Updated $gsPaper3Count entries for GS Paper III using direct path")
                totalUpdated += gsPaper3Count
                successfulFiles++
            } else {
                Timber.d("ℹ️ No updates needed for GS Paper III")
                successfulFiles++ // Still count as successful even if no updates needed
            }
        } catch (e: Exception) {
            Timber.e(e, "❌ Error updating GS Paper III: ${e.message}")
            failedFiles++
        }

        // Update remaining files with explicit paths
        val explicitFiles = listOf(
            "syllabus/mains/gs_paper1_syllabus.json",
            "syllabus/mains/gs_paper2_syllabus.json",
            "syllabus/mains/gs_paper4_syllabus.json",
            "syllabus/mains/essay_syllabus.json"
        )

        for (filePath in explicitFiles) {
            try {
                Timber.d("📖 Updating from $filePath")
                val count = updateSyllabusFromJson(filePath)
                if (count > 0) {
                    Timber.d("✅ Updated $count entries from $filePath")
                    totalUpdated += count
                } else {
                    Timber.d("ℹ️ No updates needed from $filePath")
                }
                successfulFiles++
            } catch (e: Exception) {
                Timber.e(e, "❌ Error updating from $filePath: ${e.message}")
                failedFiles++
            }
        }

        val endTime = System.currentTimeMillis()
        val elapsedTime = endTime - startTime

        val message = if (failedFiles > 0) {
            "⚠️ Syllabus update completed with $totalUpdated changes. $successfulFiles files processed successfully, $failedFiles files failed."
        } else {
            "⚡ Syllabus update completed with $totalUpdated changes across $successfulFiles files."
        }

        Timber.d("$message (${elapsedTime}ms)")
        return Pair(totalUpdated, elapsedTime)
    }

    
}
