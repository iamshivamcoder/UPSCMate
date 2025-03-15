package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Date
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic

/**
 * Manager class that handles syllabus data operations,
 * extracted from SyllabusViewModel to reduce complexity
 */
class SyllabusDataManager(
    private val subjectRepository: SubjectRepository,
    private val topicRepository: TopicRepository,
    private val topicMapper: TopicMapper,
    private val getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase,
    private val topicManager: SyllabusTopicManager
) {
    private val TAG = "SyllabusDataManager"
    
    // List of syllabus JSON files to load/update
    private val fileNames = listOf(
        "preliminary/history_syllabus.json",
        "preliminary/geography_syllabus.json",
        "preliminary/polity_syllabus.json",
        "preliminary/economy_syllabus.json",
        "preliminary/environment_syllabus.json",
        "preliminary/science_tech_syllabus.json",
        "mains/gs_paper1_syllabus.json",
        "mains/gs_paper2_syllabus.json",
        "mains/gs_paper3_syllabus.json",
        "mains/gs_paper4_syllabus.json",
        "mains/essay_syllabus.json",
        "governance_syllabus.json", // Added governance syllabus
        "optionals/optional_subjects_syllabus.json",
        "optionals/psychology_paper1_syllabus.json",
        "optionals/psychology_paper2_syllabus.json",
        "preliminary/csat_syllabus.json",
        "preliminary/prelims_gs_syllabus.json"
    )

    /**
     * Helper function to create TopicWithProgress from a domain topic
     */
    suspend fun createTopicWithProgress(domainTopic: DomainTopic): TopicWithProgress {
        val topicEntity = topicRepository.getTopicById(domainTopic.id)
        val syllabusTopicData = createTopicFromDomain(domainTopic, topicEntity)

        return TopicWithProgress(
            topic = syllabusTopicData,
            prelimsProgress = domainTopic.prelimsProgress,
            mainsProgress = domainTopic.mainsProgress,
            lastStudiedFor = domainTopic.lastStudiedFor,
            revisionsDue = false
        )
    }
    
    /**
     * Helper function to create a Topic from a domainTopic with optional topicEntity
     */
    fun createTopicFromDomain(
        domainTopic: DomainTopic,
        topicEntity: com.example.upscmate.data.database.entity.syllabus.TopicEntity? = null
    ): Topic {
        return topicEntity?.let {
            topicMapper.mapToDomain(it)
        } ?: Topic(
            id = domainTopic.id,
            subjectId = domainTopic.subjectId,
            name = domainTopic.name,
            description = domainTopic.description,
            importance = domainTopic.importance,
            status = domainTopic.status,
            prelimsProgress = domainTopic.prelimsProgress,
            mainsProgress = domainTopic.mainsProgress,
            lastStudiedFor = domainTopic.lastStudiedFor,
            prelimsRevisionCount = domainTopic.prelimsRevisionCount,
            mainsRevisionCount = domainTopic.mainsRevisionCount,
            lastStudied = null,
            createdAt = Date(),
            updatedAt = Date()
        )
    }

    /**
     * Force updates syllabus data from JSON files
     * This will load new topics that have been added to the JSON files
     * @return Pair<Int, Long> containing the number of updates and execution time
     */
    suspend fun updateSyllabusFromJson(): Pair<Int, Long> {
        logDebug("⭐ Starting syllabus update from JSON")
        val startTime = System.currentTimeMillis()
        
        // Use the repository's update method
        var totalUpdated = 0
        
        // Make sure to update the psychology_paper1_syllabus.json file first
        try {
            logDebug("📖 Updating from optionals/psychology_paper1_syllabus.json")
            val psychCount = subjectRepository.updateSyllabusFromJson("optionals/psychology_paper1_syllabus.json")
            logDebug("✅ Updated $psychCount entries from psychology_paper1_syllabus.json")
            totalUpdated += psychCount
        } catch (e: Exception) {
            logError("❌ Error updating from psychology_paper1_syllabus.json: ${e.message}")
        }
        
        // Process the rest of the files
        for (fileName in fileNames) {
            // Skip psychology file since we've already processed it
            if (fileName == "optionals/psychology_paper1_syllabus.json") continue
            
            try {
                logDebug("📖 Updating from $fileName")
                val count = subjectRepository.updateSyllabusFromJson(fileName)
                logDebug("✅ Updated $count entries from $fileName")
                totalUpdated += count
            } catch (e: Exception) {
                logError("❌ Error updating from $fileName: ${e.message}")
            }
        }
        
        val endTime = System.currentTimeMillis()
        val elapsedTime = endTime - startTime
        logDebug("⚡ Syllabus update completed with $totalUpdated changes in ${elapsedTime}ms")
        
        return Pair(totalUpdated, elapsedTime)
    }
    
    /**
     * Updates syllabus data specifically for a given subject ID
     * @param subjectId The ID of the subject to update
     * @return The number of entries updated
     */
    suspend fun updateSyllabusFromJsonForSubject(subjectId: Long): Int {
        logDebug("⭐ Starting targeted syllabus update for subject ID: $subjectId")
        
        // Special handling for Psychology Paper 1 (ID 21)
        if (subjectId == 21L) {
            // Make sure we're updating from the right file
            logDebug("📋 Updating Psychology Paper 1 syllabus from JSON")
            val count = subjectRepository.updateSyllabusFromJson("optionals/psychology_paper1_syllabus.json")
            logDebug("✅ Updated $count entries for Psychology Paper 1")
            return count
        } else if (subjectId == 22L) {
            // Make sure we're updating from the right file
            logDebug("📋 Updating Psychology Paper 2 syllabus from JSON")
            val count = subjectRepository.updateSyllabusFromJson("optionals/psychology_paper2_syllabus.json")
            logDebug("✅ Updated $count entries for Psychology Paper 2")
            return count
        } else {
            // For other subjects, determine the file based on the ID
            val fileName = when (subjectId) {
                1L -> "preliminary/history_syllabus.json"
                2L -> "preliminary/geography_syllabus.json"
                3L -> "preliminary/polity_syllabus.json"
                4L -> "preliminary/economy_syllabus.json"
                5L -> "preliminary/environment_syllabus.json"
                6L -> "preliminary/science_tech_syllabus.json"
                11L -> "mains/gs_paper1_syllabus.json"
                12L -> "mains/gs_paper2_syllabus.json"
                13L -> "mains/gs_paper3_syllabus.json"
                14L -> "mains/gs_paper4_syllabus.json"
                15L -> "mains/essay_syllabus.json"
                else -> null
            }
            
            return if (fileName != null) {
                logDebug("📋 Updating subject $subjectId from JSON file: $fileName")
                val count = subjectRepository.updateSyllabusFromJson(fileName)
                logDebug("✅ Updated $count entries from $fileName for subject $subjectId")
                count
            } else {
                logError("❌ No matching file found for subject ID: $subjectId")
                0
            }
        }
    }
    
    /**
     * Initialize syllabus by loading data either from database or JSON files
     * @return Boolean indicating success or failure
     */
    suspend fun initializeSyllabus(): Boolean {
        logDebug("⭐ Starting syllabus initialization")
        val startTime = System.currentTimeMillis()
        
        try {
            topicRepository.ensureSubjectsInMainTable()
            logDebug("✅ Ensured main subjects table is initialized")
        } catch (e: Exception) {
            logError("❌ Error ensuring subjects in main table: ${e.message}")
        }
        
        val existingSubjects = subjectRepository.getAllSubjects().first()
        
        if (existingSubjects.isNotEmpty()) {
            logDebug("✅ Found ${existingSubjects.size} existing subjects in database")
            
            val optionalExists = existingSubjects.any { it.subjectId == 21L || it.subjectId == 22L }
            if (!optionalExists) {
                logDebug("⚠️ Optional subjects missing, attempting to create them")
                topicRepository.ensureSubjectsInMainTable()
            }
            
            return true
        }
        
        logDebug("📚 Loading from local JSON files")
        var totalLoaded = 0

        // Load files one by one
        for (fileName in fileNames) {
            try {
                logDebug("📖 Loading $fileName")
                val count = subjectRepository.loadSyllabusFromJson(fileName)
                logDebug("✅ Loaded $count subjects from $fileName")
                totalLoaded += count
            } catch (e: Exception) {
                logError("❌ Error loading $fileName: ${e.message}")
            }
        }
        logDebug("✅ Loaded $totalLoaded subjects from JSON files")
        
        val loadedSubjects = subjectRepository.getAllSubjects().first()
        
        if (loadedSubjects.isEmpty()) {
            logDebug("⚠️ JSON loading failed, using basic fallback method")
            val populated = subjectRepository.populateUPSCSyllabus()
            logDebug("📊 Populated $populated basic subjects")
            
            val fallbackSubjects = subjectRepository.getAllSubjects().first()
            if (fallbackSubjects.isEmpty()) {
                logError("❌ Failed to load any subjects after all attempts")
                return false
            }
        }
        
        val endTime = System.currentTimeMillis()
        logDebug("⚡ Initialization completed in ${endTime - startTime}ms")
        return true
    }
    
    /**
     * Get all subjects from the repository
     * @return List of subject entities
     */
    suspend fun getAllSubjects(): List<SubjectEntity> {
        return subjectRepository.getAllSubjects().first()
    }
    
    /**
     * Load topics for a specific subject
     * @param subjectId The subject ID to load topics for
     * @return List of processed TopicWithProgress objects
     */
    suspend fun loadTopicsForSubject(subjectId: Long, isHistory: Boolean = false): List<TopicWithProgress> {
        logDebug("Loading topics for subject with ID: $subjectId")
        
        // Performance optimization - use different dispatchers based on subject size
        val dispatcher = if (isHistory) {
            // Use a more optimized dispatcher configuration for History
            Dispatchers.IO.limitedParallelism(1)
        } else {
            Dispatchers.IO
        }
        
        // Load topics directly for this specific subject
        val topicsForSubject = getTopicsBySubjectUseCase(subjectId)
            .flowOn(dispatcher)
            .catch { e ->
                logError("Error getting topics: ${e.message}", e)
                throw e
            }
            .first()

        logDebug("Fetched ${topicsForSubject.size} topics for subject $subjectId")

        // Process topics and return
        return withContext(dispatcher) {
            topicsForSubject
                .filter { it.subjectId == subjectId } // Double-check filter
                .map { domainTopic ->
                    createTopicWithProgress(domainTopic)
                }
        }
    }
    
    /**
     * Helper function to load all topics for a list of subjects
     * @param subjects List of subjects to load topics for
     * @return Triple containing the list of topics, a message, and an error if any
     */
    suspend fun loadTopicsForExistingSubjects(subjects: List<SubjectEntity>): Triple<List<TopicWithProgress>, String?, String?> {
        var allTopics = mutableListOf<TopicWithProgress>()
        var hasErrors = false
        
        for (subject in subjects) {
            logDebug("Loading subject with ID: ${subject.subjectId}")
            val subjectEntity = subjectRepository.getSubjectById(subject.subjectId)

            if (subjectEntity != null) {
                try {
                    // Load topics for this specific subject
                    val topicCount = topicRepository.getTopicsBySubjectSync(subject.subjectId).size
                    
                    // Update subject with correct topic count if needed
                    if (subjectEntity.totalTopics != topicCount) {
                        val updatedSubject = subjectEntity.copy(totalTopics = topicCount)
                        subjectRepository.updateSubject(updatedSubject)
                        logDebug("Updated topic count for ${updatedSubject.name}: $topicCount")
                    }
                    
                    logDebug("Subject loaded: ${subjectEntity.name} with $topicCount topics")
                    
                    // Add topics for this subject to the collection
                    val processedTopics = loadTopicsForSubject(subject.subjectId, subject.subjectId == 1L)
                    allTopics.addAll(processedTopics)
                    
                } catch (e: Exception) {
                    logError("Error processing subject ${subject.subjectId}: ${e.message}")
                    hasErrors = true
                }
            } else {
                logError("Subject with ID ${subject.subjectId} not found")
                hasErrors = true
            }
        }
        
        val message = if (hasErrors) "Some data may be incomplete" else "Syllabus loaded successfully"
        val error = if (hasErrors) "Some subjects failed to load completely" else null
        
        logDebug("Loaded ${allTopics.size} topics across ${subjects.size} subjects")
        return Triple(allTopics, message, error)
    }

    /**
     * Get a specific subject by ID and update its topic count
     * @param subjectId The ID of the subject to get
     * @return The updated SubjectEntity or null if not found
     */
    suspend fun getSubjectWithTopicCount(subjectId: Long): SubjectEntity? {
        try {
            logDebug("Loading subject with ID: $subjectId")
            val subject = subjectRepository.getSubjectById(subjectId)
            if (subject != null) {
                val topicCount = topicRepository.getTopicsBySubjectSync(subjectId).size
                
                // Update subject with correct topic count if needed
                if (subject.totalTopics != topicCount) {
                    val updatedSubject = subject.copy(totalTopics = topicCount)
                    subjectRepository.updateSubject(updatedSubject)
                    logDebug("Subject loaded: ${updatedSubject.name} with $topicCount topics")
                    return updatedSubject
                }
                
                logDebug("Subject loaded: ${subject.name} with ${subject.totalTopics} topics")
                return subject
            }
            logError("Subject with ID $subjectId not found")
            return null
        } catch (e: Exception) {
            logError("Error loading subject: ${e.message}", e)
            return null
        }
    }
    
    // Logging helper functions to ensure consistent logging
    private fun logDebug(message: String) {
        Timber.tag(TAG).d(message)
    }
    
    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.tag(TAG).e(error, message)
        } else {
            Timber.tag(TAG).e(message)
        }
    }
    
    private fun logWarning(message: String) {
        Timber.tag(TAG).w(message)
    }
}