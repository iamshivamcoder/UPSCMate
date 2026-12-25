package com.example.upscmate.ui.viewmodel.syllabus

// import com.example.upscmate.data.repository.syllabus.SyllabusJsonManager // Removed
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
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
    private val tag = "SyllabusDataManager"

    // Logging helper functions to ensure consistent logging
    private fun logDebug(message: String) {
        Timber.tag(tag).d(message)
    }

    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.tag(tag).e(error, message)
        } else {
            Timber.tag(tag).e(message)
        }
    }

    private fun logWarning(message: String) {
        Timber.tag(tag).w(message)
    }

    // Thread-safe caches for subject data to avoid repeated collections
    private val subjectCache = java.util.concurrent.ConcurrentHashMap<Long, SubjectEntity>()
    @Volatile private var allSubjectsCache: List<SubjectEntity>? = null
    @Volatile private var lastCacheRefreshTime = 0L

    // Check if cache needs refresh
    private fun shouldRefreshCache(): Boolean {
        val now = System.currentTimeMillis()
        return allSubjectsCache == null || (now - lastCacheRefreshTime > 300000L)
    }

    // Clear cache when data might be outdated
    fun invalidateCache() {
        subjectCache.clear()
        allSubjectsCache = null
        lastCacheRefreshTime = 0L
        logDebug("Subject cache invalidated")
    }

    /**
     * Helper function to create TopicWithProgress from a domain topic without N+1 DB queries
     * when the entity is already available.
     */
    suspend fun createTopicWithProgress(
        domainTopic: DomainTopic,
        prefetchedEntity: com.example.upscmate.data.database.entity.syllabus.TopicEntity? = null
    ): TopicWithProgress {
        val topicEntity = prefetchedEntity ?: topicRepository.getTopicById(domainTopic.id)
        val syllabusTopicData = createUiTopicFromDomain(domainTopic, topicEntity)

        return TopicWithProgress(
            topic = syllabusTopicData,
            prelimsProgress = domainTopic.prelimsProgress,
            mainsProgress = domainTopic.mainsProgress,
            lastStudiedFor = domainTopic.lastStudiedFor,
            revisionsDue = domainTopic.needsRevision
        )
    }

    /**
     * Fast in-memory mapper for batch loads (zero per-row SQLite queries).
     */
    fun createTopicWithProgressFromEntity(
        topicEntity: com.example.upscmate.data.database.entity.syllabus.TopicEntity
    ): TopicWithProgress {
        val domainTopic = topicMapper.mapToDomain(topicEntity)
        val syllabusTopicData = createUiTopicFromDomain(domainTopic, topicEntity)
        return TopicWithProgress(
            topic = syllabusTopicData,
            prelimsProgress = domainTopic.prelimsProgress,
            mainsProgress = domainTopic.mainsProgress,
            lastStudiedFor = domainTopic.lastStudiedFor,
            revisionsDue = domainTopic.needsRevision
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
                content = mappedDomain.content,
                contentJson = mappedDomain.contentJson,
                resourcesJson = mappedDomain.resourcesJson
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
            lastStudied = domainTopic.lastStudied,
            createdAt = domainTopic.createdAt,
            updatedAt = domainTopic.updatedAt,
            parentId = domainTopic.parentId,
            level = domainTopic.level,
            subSubtopics = domainTopic.subSubtopics,
            content = domainTopic.content,
            contentJson = domainTopic.contentJson,
            resourcesJson = domainTopic.resourcesJson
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
                
                if (existingSubjects.isEmpty()) {
                    // Delegate to SubjectRepository which now uses SyllabusInitializer
                    // This will properly initialize the syllabus with version tracking
                    totalUpdated = subjectRepository.populateUPSCSyllabus()
                    invalidateCache() // Ensure cache is refreshed
                } else if (forceRefresh) {
                    // Force refresh requested - reload everything
                    totalUpdated = subjectRepository.populateUPSCSyllabus()
                    invalidateCache()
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
                totalUpdated = subjectRepository.populateUPSCSyllabus()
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
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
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
        
        // NOTE: Removed subject validation check. 
        // Subjects are stored in preliminary_subjects/mains_subjects/optional_subjects tables,
        // not in the subjects table. Topics exist in topics table with valid subjectId.
        // load topics directly without requiring SubjectEntity to exist.
        
        // Load topics directly for this specific subject
        val topicsForSubject = getTopicsBySubjectUseCase(subjectId)
            .flowOn(dispatcher)
            .catch { e ->
                logError("Error getting topics: ${e.message}", e)
                throw e
            }
            .first()

        logDebug("Fetched ${topicsForSubject.size} topics for subject $subjectId")

        // Process topics without N+1 DB queries
        return withContext(dispatcher) {
            topicsForSubject
                .map { domainTopic ->
                    TopicWithProgress.fromDomainTopic(domainTopic)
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

        // Use new queries that return ALL topics based on subject ID range
        val topicsFlow = when (preparationType) {
            PreparationType.PRELIMS -> topicRepository.getPrelimsTopics()
            PreparationType.MAINS -> topicRepository.getMainsTopics()
            PreparationType.BOTH -> topicRepository.getOptionalTopics() // BOTH used for optional subjects
        }
        
        val topics = topicsFlow
            .flowOn(dispatcher)
            .catch { e ->
                logError("Error getting topics by preparation type: ${e.message}", e)
                throw e
            }
            .first()

        logDebug("Fetched ${topics.size} topics for preparation type $preparationType")

        return withContext(dispatcher) {
            topics.map { topicEntity ->
                createTopicWithProgressFromEntity(topicEntity)
            }
        }
    }

    /**
     * Load ALL topics across Prelims, Mains, and Optional subjects simultaneously
     */
    suspend fun loadAllTopics(): List<TopicWithProgress> {
        return withContext(Dispatchers.IO) {
            val prelims = topicRepository.getPrelimsTopics().first()
            val mains = topicRepository.getMainsTopics().first()
            val optionals = topicRepository.getOptionalTopics().first()
            (prelims + mains + optionals)
                .distinctBy { it.id }
                .map { topicEntity ->
                    createTopicWithProgressFromEntity(topicEntity)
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

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            logError("Error loading topics for subject $subjectId: ${e.message}", e)
            return emptyList()
        }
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
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            logError("Error loading subject: ${e.message}", e)
            return null
        }
    }
}
