package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository // Added import
// import com.example.upscmate.data.repository.syllabus.SyllabusJsonManager // Removed
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.util.syllabus.SyllabusConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic
import com.example.upscmate.ui.viewmodel.syllabus.Topic as UiTopic
import com.example.upscmate.data.database.entity.syllabus.PreparationType

/**
 * Manager class that handles syllabus data operations,
 * extracted from SyllabusViewModel to reduce complexity
 */
@Singleton
class SyllabusDataManager @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val topicRepository: TopicRepository,
    private val topicMapper: TopicMapper,
    private val getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase
    // private val syllabusJsonManager: SyllabusJsonManager // Removed
) {
    private val TAG = "SyllabusDataManager"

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

    // Cache for subject data to avoid repeated collections
    private val subjectCache = mutableMapOf<Long, SubjectEntity>()
    private var allSubjectsCache: List<SubjectEntity>? = null
    private var lastCacheRefreshTime = 0L

    // Check if cache needs refresh
    private fun shouldRefreshCache(): Boolean {
        val now = System.currentTimeMillis()
        return allSubjectsCache == null || (now - lastCacheRefreshTime > 300000L) // Increased cache time to 5 minutes
    }

    // Clear cache when data might be outdated
    private fun invalidateCache() {
        subjectCache.clear()
        allSubjectsCache = null
        lastCacheRefreshTime = 0L
        logDebug("Subject cache invalidated")
    }

    /**
     * Helper function to create TopicWithProgress from a domain topic
     */
    suspend fun createTopicWithProgress(domainTopic: DomainTopic): TopicWithProgress {
        val topicEntity = topicRepository.getTopicById(domainTopic.id)
        val syllabusTopicData = createUiTopicFromDomain(domainTopic, topicEntity)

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
    fun createUiTopicFromDomain(
        domainTopic: DomainTopic,
        topicEntity: com.example.upscmate.data.database.entity.syllabus.TopicEntity? = null
    ): UiTopic {
        return topicEntity?.let {
            // Convert entity to domain model
            val mappedDomain = topicMapper.mapToDomain(it)
            // Then convert domain to UI model
            UiTopic(
                id = mappedDomain.id,
                subjectId = mappedDomain.subjectId,
                name = mappedDomain.name,
                description = mappedDomain.description,
                importance = mappedDomain.importance,
                status = mappedDomain.status,
                prelimsProgress = mappedDomain.prelimsProgress,
                mainsProgress = mappedDomain.mainsProgress,
                lastStudiedFor = mappedDomain.lastStudiedFor,
                prelimsRevisionCount = mappedDomain.prelimsRevisionCount,
                mainsRevisionCount = mappedDomain.mainsRevisionCount,
                lastStudied = mappedDomain.lastStudied,
                createdAt = mappedDomain.createdAt,
                updatedAt = mappedDomain.updatedAt,
                parentId = mappedDomain.parentId,
                level = mappedDomain.level,
                subSubtopics = mappedDomain.subSubtopics,
                content = mappedDomain.content
            )
        } ?: UiTopic(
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
            updatedAt = Date(),
            parentId = domainTopic.parentId,
            level = domainTopic.level,
            subSubtopics = domainTopic.subSubtopics,
            content = domainTopic.content
        )
    }

    /**
     * Unified approach to syllabus data management that consolidates all refresh mechanisms.
     * Can handle both initial loading and subsequent updates.
     *
     * @param forceRefresh Whether to force a full refresh regardless of cache state
     * @param subjectId Optional subject ID to limit the update to a specific subject
     * @param isInitialLoad Whether this is the first load when app starts
     * @return Triple(updatedCount, elapsedTime, message) containing results
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun manageSyllabusData(
        forceRefresh: Boolean = false,
        subjectId: Long? = null,
        isInitialLoad: Boolean = false
    ): Triple<Int, Long, String?> {
        val startTime = System.currentTimeMillis()
        logDebug("⭐ Starting syllabus data operation: forceRefresh=$forceRefresh, subjectId=$subjectId, isInitialLoad=$isInitialLoad")
        
        try {
            // Always ensure subjects exist in main table
            topicRepository.ensureSubjectsInMainTable()
            
            // Check if we need to proceed with loading/updating
            if (!forceRefresh && !isInitialLoad && !shouldRefreshCache() && subjectId == null) {
                logDebug("✅ Using cached syllabus data")
                val elapsedTime = System.currentTimeMillis() - startTime
                return Triple(0, elapsedTime, "Using cached data")
            }
            
            var totalUpdated = 0
            
            if (subjectId != null) {
                // Handle single subject update by delegating to SubjectRepository
                val fileName = getFileNameForSubject(subjectId)
                if (fileName != null) {
                    totalUpdated = subjectRepository.updateSyllabusFromJson(fileName)
                } else {
                    logWarning("No JSON file found for subject ID: $subjectId")
                }
                invalidateCache() // Force cache refresh
            } else if (isInitialLoad) {
                // Initial load - check if subjects exist first
                val existingSubjects = subjectRepository.getAllSubjects().first()
                
                if (existingSubjects.isEmpty() || forceRefresh) {
                    // Delegate to SubjectRepository for full initialization
                    totalUpdated = subjectRepository.populateUPSCSyllabus() // Assumes this handles all necessary files
                    invalidateCache() // Ensure cache is refreshed
                } else {
                    logDebug("📊 Found ${existingSubjects.size} existing subjects, skipping initial load")
                    // Cache the subjects we just loaded
                    allSubjectsCache = existingSubjects
                    lastCacheRefreshTime = System.currentTimeMillis()
                    existingSubjects.forEach { subject ->
                        subjectCache[subject.subjectId] = subject
                    }
                }
            } else {
                // Full refresh/update - delegate to SubjectRepository
                totalUpdated = subjectRepository.populateUPSCSyllabus() // Assumes this handles all necessary files
                invalidateCache() // Ensure cache is refreshed
            }
            
            val endTime = System.currentTimeMillis()
            val elapsedTime = endTime - startTime
            val message = if (subjectId != null) {
                "Updated subject $subjectId with $totalUpdated changes in ${elapsedTime}ms"
            } else if (isInitialLoad) {
                "Initialized syllabus with $totalUpdated entries in ${elapsedTime}ms"
            } else {
                "Updated syllabus with $totalUpdated changes in ${elapsedTime}ms"
            }
            
            logDebug("⚡ $message")
            return Triple(totalUpdated, elapsedTime, message)
        } catch (e: Exception) {
            val elapsedTime = System.currentTimeMillis() - startTime
            logError("❌ Error managing syllabus data: ${e.message}", e)
            return Triple(0, elapsedTime, "Error: ${e.message}")
        }
    }
    
    /**
     * Map subject ID to corresponding JSON file name
     */
    private fun getFileNameForSubject(subjectId: Long): String? {
        // Special case for GS Paper III (ID 13)
        if (subjectId == 13L) {
            // Direct path reference to ensure proper loading
            return "syllabus/mains/gs_paper3_syllabus.json"
        }
        
        // Use the centralized map instead of duplicating the mapping logic
        return SyllabusConstants.SUBJECT_FILE_MAP[subjectId]
    }

    /**
     * Force updates syllabus data from JSON files - LEGACY METHOD
     * This will load new topics that have been added to the JSON files
     * @return Pair<Int, Long> containing the number of updates and execution time
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun updateSyllabusFromJson(): Pair<Int, Long> {
        val (updatedCount, elapsedTime, _) = manageSyllabusData(forceRefresh = true)
        return Pair(updatedCount, elapsedTime)
    }
    
    /**
     * Updates syllabus data specifically for a given subject ID - LEGACY METHOD
     * @param subjectId The ID of the subject to update
     * @return The number of entries updated
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun updateSyllabusFromJsonForSubject(subjectId: Long): Int {
        manageSyllabusData(forceRefresh = true, subjectId = subjectId)
        return 0
    }
    
    /**
     * Initialize syllabus by loading data either from database or JSON files - LEGACY METHOD
     * @return Boolean indicating success or failure
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun initializeSyllabus(): Boolean {
        val (updatedCount, _, errorMessage) = manageSyllabusData(isInitialLoad = true)
        // Don't treat "0 entries" as an error condition - it's a valid state when
        // the syllabus is already populated
        return errorMessage?.contains("Error:") != true
    }

    /**
     * Get all subjects from the repository with caching
     * @return List of subject entities
     */
    suspend fun getAllSubjects(): List<SubjectEntity> {
        if (shouldRefreshCache()) {
            try {
                allSubjectsCache = subjectRepository.getAllSubjects().first()
                lastCacheRefreshTime = System.currentTimeMillis()
                
                // Update individual subject cache entries
                allSubjectsCache?.forEach { subject ->
                    subjectCache[subject.subjectId] = subject
                }
                
                logDebug("Refreshed subject cache with ${allSubjectsCache?.size ?: 0} subjects")
            } catch (e: Exception) {
                logError("Error refreshing subject cache: ${e.message}", e)
            }
        }
        
        return allSubjectsCache ?: emptyList()
    }
    
    /**
     * Load topics for a specific subject
     * @param subjectId The subject ID to load topics for
     * @return List of processed TopicWithProgress objects
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun loadTopicsForSubject(subjectId: Long, isHistory: Boolean = false): List<TopicWithProgress> {
        logDebug("Loading topics for subject with ID: $subjectId")
        
        // Performance optimization - use different dispatchers based on subject size
        val dispatcher = if (isHistory) {
            // Use a more optimized dispatcher configuration for History
            Dispatchers.IO.limitedParallelism(1)
        } else {
            Dispatchers.IO
        }
        
        // Get subject from cache if available
        val subject = subjectCache[subjectId] ?: getSubjectWithTopicCount(subjectId)
        
        if (subject == null) {
            logError("Subject with ID $subjectId not found in database or cache")
            return emptyList()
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
                .map { domainTopic ->
                    createTopicWithProgress(domainTopic)
                }
        }
    }

    /**
     * Load topics for a specific preparation type
     * @param preparationType The preparation type to load topics for
     * @return List of processed TopicWithProgress objects
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun loadTopicsForPreparationType(preparationType: PreparationType): List<TopicWithProgress> {
        logDebug("Loading topics for preparation type: $preparationType")

        val dispatcher = Dispatchers.IO

        val topics = topicRepository.getTopicsByPreparationType(preparationType)
            .flowOn(dispatcher)
            .catch { e ->
                logError("Error getting topics by preparation type: ${e.message}", e)
                throw e
            }
            .first()

        logDebug("Fetched ${topics.size} topics for preparation type $preparationType")

        return withContext(dispatcher) {
            topics.map { topicEntity ->
                createTopicWithProgress(topicMapper.mapToDomain(topicEntity))
            }
        }
    }


    /**
     * Load topics for a specific subject with pagination
     * @param subjectId The subject ID to load topics for
     * @param pageSize The number of topics to load per page
     * @param page The page number to load (0-based)
     * @return List of processed TopicWithProgress objects for the requested page
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun loadTopicsForSubjectPaginated(
        subjectId: Long,
        pageSize: Int = 20,
        page: Int = 0
    ): List<TopicWithProgress> {
        logDebug("Loading paginated topics for subject ID: $subjectId, page: $page, pageSize: $pageSize")

        // Get subject from cache if available
        val subject = subjectCache[subjectId] ?: getSubjectWithTopicCount(subjectId)

        if (subject == null) {
            logError("Subject with ID $subjectId not found in database or cache")
            return emptyList()
        }

        try {
            // Calculate start and end indices for pagination
            val startIndex = page * pageSize

            // First load all top-level topics (chapters) for this subject
            // These are always needed regardless of pagination to maintain hierarchy
            val allChapters = withContext(Dispatchers.IO) {
                topicRepository.getTopLevelTopicsBySubjectSync(subjectId)
                    .map { topicMapper.mapToDomain(it) }
            }

            if (allChapters.isEmpty()) {
                logDebug("No chapters found for subject $subjectId")
                return emptyList()
            }

            // Select chapters for this page
            val paginatedChapters = if (pageSize >= allChapters.size) {
                // If pageSize is larger than all chapters, return all chapters
                allChapters
            } else {
                // Otherwise, return only the requested page of chapters
                val endIndex = minOf(startIndex + pageSize, allChapters.size)
                if (startIndex >= allChapters.size) {
                    logDebug("Requested page $page exceeds available chapters")
                    emptyList()
                } else {
                    allChapters.subList(startIndex, endIndex)
                }
            }

            logDebug("Selected ${paginatedChapters.size} chapters for page $page")

            // For each chapter in this page, load its topics and subtopics
            val result = mutableListOf<TopicWithProgress>()

            // First add all chapters as top-level items
            result.addAll(paginatedChapters.map { createTopicWithProgress(it) })

            // Then for each chapter, load its direct children
            for (chapter in paginatedChapters) {
                val chapterTopics = withContext(Dispatchers.IO) {
                    topicRepository.getChildTopicsByParentIdSync(chapter.id)
                        .map { topicMapper.mapToDomain(it) }
                }

                // Add these topics to the result
                result.addAll(chapterTopics.map { createTopicWithProgress(it) })

                // For GS Papers, Psychology and potentially large subjects, we'll lazy load subtopics
                // For smaller subjects, we can load the entire hierarchy at once
                val isLargeSubject =
                    subjectId in 11L..15L || subjectId == 1L || subjectId in 21L..22L

                if (!isLargeSubject) {
                    // For each topic, load its subtopics
                    for (topic in chapterTopics) {
                        val subtopics = withContext(Dispatchers.IO) {
                            topicRepository.getChildTopicsByParentIdSync(topic.id)
                                .map { topicMapper.mapToDomain(it) }
                        }
                        result.addAll(subtopics.map { createTopicWithProgress(it) })
                    }
                }
            }

            logDebug("Loaded total of ${result.size} topics for subject $subjectId page $page")
            return result

        } catch (e: Exception) {
            logError("Error loading topics for subject $subjectId: ${e.message}", e)
            return emptyList()
        }
    }

    /**
     * Fetch additional topics for a specific parent topic
     * This is used for lazy loading subtopics when expanding a topic
     * @param parentTopicId The ID of the parent topic to load children for
     * @return List of child topics with progress information
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun fetchChildTopics(parentTopicId: Long): List<TopicWithProgress> {
        logDebug("Fetching child topics for parent ID: $parentTopicId")

        try {
            val childTopics = withContext(Dispatchers.IO) {
                topicRepository.getChildTopicsByParentIdSync(parentTopicId)
                    .map { topicMapper.mapToDomain(it) }
            }

            if (childTopics.isEmpty()) {
                logDebug("No child topics found for parent $parentTopicId")
                return emptyList()
            }

            logDebug("Found ${childTopics.size} child topics for parent $parentTopicId")

            return childTopics.map { createTopicWithProgress(it) }

        } catch (e: Exception) {
            logError("Error fetching child topics for parent $parentTopicId: ${e.message}", e)
            return emptyList()
        }
    }

    /**
     * Get the total number of pages for a subject with a given page size
     * @param subjectId The subject ID
     * @param pageSize The number of items per page
     * @return The total number of pages
     */
    suspend fun getTopicPageCount(subjectId: Long, pageSize: Int = 20): Int {
        try {
            // Get subject from cache if available
            val subject = subjectCache[subjectId] ?: getSubjectWithTopicCount(subjectId)

            if (subject == null) {
                logError("Subject with ID $subjectId not found in database or cache")
                return 0
            }

            // Count top-level topics (chapters) for this subject
            val chapterCount = withContext(Dispatchers.IO) {
                topicRepository.getTopLevelTopicCountBySubject(subjectId)
            }

            // Calculate total pages based on chapter count
            return (chapterCount + pageSize - 1) / pageSize  // Ceiling division

        } catch (e: Exception) {
            logError("Error getting topic page count: ${e.message}", e)
            return 0
        }
    }

    /**
     * Helper function to load all topics for a list of subjects
     * @param subjects List of subjects to load topics for
     * @return Triple containing the list of topics, a message, and an error if any
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun loadTopicsForExistingSubjects(subjects: List<SubjectEntity>): Triple<List<TopicWithProgress>, String?, String?> {
        var allTopics = mutableListOf<TopicWithProgress>()
        var hasErrors = false
        
        for (subject in subjects) {
            logDebug("Loading subject with ID: ${subject.subjectId}")
            val subjectEntity = getSubjectWithTopicCount(subject.subjectId)

            if (subjectEntity != null) {
                try {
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
     * Uses caching to minimize database queries
     * @param subjectId The ID of the subject to get
     * @return The updated SubjectEntity or null if not found
     */
    suspend fun getSubjectWithTopicCount(subjectId: Long): SubjectEntity? {
        try {
            // Check cache first to avoid repeated queries
            val cachedSubject = subjectCache[subjectId]
            if (cachedSubject != null) {
                logDebug("Using cached subject: ${cachedSubject.name}")
                return cachedSubject
            }
            
            logDebug("Loading subject with ID: $subjectId")
            val subject = subjectRepository.getSubjectById(subjectId)
            if (subject != null) {
                // Only get topic count if needed
                if (subject.totalTopics <= 0) {
                    val topicCount = topicRepository.getTopicsBySubjectSync(subjectId).size
                    
                    // Update subject with correct topic count if needed
                    if (subject.totalTopics != topicCount && topicCount > 0) {
                        val updatedSubject = subject.copy(totalTopics = topicCount)
                        subjectRepository.updateSubject(updatedSubject)
                        logDebug("Updated topic count for ${updatedSubject.name}: $topicCount")
                        
                        // Update cache with new information
                        subjectCache[subjectId] = updatedSubject
                        return updatedSubject
                    }
                }
                
                logDebug("Subject loaded: ${subject.name} with ${subject.totalTopics} topics")
                // Add to cache
                subjectCache[subjectId] = subject
                return subject
            }
            logError("Subject with ID $subjectId not found")
            return null
        } catch (e: Exception) {
            logError("Error loading subject: ${e.message}", e)
            return null
        }
    }
}
