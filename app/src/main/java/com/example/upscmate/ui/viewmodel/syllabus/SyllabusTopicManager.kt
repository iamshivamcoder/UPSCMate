package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import kotlinx.coroutines.CancellationException
import timber.log.Timber
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic
import com.example.upscmate.ui.viewmodel.syllabus.Topic as UiTopic

/**
 * Manager class that handles topic-related operations,
 * extracted from SyllabusViewModel to reduce complexity
 */
class SyllabusTopicManager(
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository
) {
    // Cache to avoid redundant topic lookups
    private val topicCache = ConcurrentHashMap<String, UiTopic>()
    
    private val TAG = "SyllabusTopicManager"
    
    /**
     * Get topic by name with caching
     * @param topicName The name of the topic to find
     * @return The Domain Topic if found, null otherwise
     */
    suspend fun getTopicByName(topicName: String): DomainTopic? {
        try {
            // Check cache first to avoid redundant lookups
            topicCache[topicName]?.let { 
                logDebug("🔍 Cache hit for topic: $topicName")
                return toDomainTopic(it)
            }
            
            try {
                // Try repository only once per request
                val entity = topicRepository.getTopicByName(topicName)
                if (entity != null) {
                    val topic = topicMapper.mapToDomain(entity)
                    logDebug("📂 Found topic in database: $topicName with ID ${topic.id}")
                    // Cache for future lookups
                    val mappedTopic = createTopicFromDomain(topic)
                    topicCache[topicName] = mappedTopic
                    return topic
                }
            } catch (e: CancellationException) {
                logWarning("Coroutine cancelled during topic lookup for: $topicName")
                return null
            } catch (e: Exception) {
                logError("❌ Error finding topic: ${e.message}", e)
                return null
            }

            // Not found
            logWarning("❓ Topic not found: $topicName")
            return null
        } catch (e: CancellationException) {
            logWarning("Coroutine cancelled during topic lookup for: $topicName")
            return null
        } catch (e: Exception) {
            logError("❌ Error finding topic: ${e.message}", e)
            return null
        }
    }
    
    /**
     * Finds a topic in the provided topics list based on name
     * @param topicName Name of the topic to find
     * @param topics List of topics to search in
     * @return The found Topic or null
     */
    fun findTopicInTopics(topicName: String, topics: List<TopicWithProgress>): UiTopic? {
        if (topicName.isBlank() || topics.isEmpty()) {
            logWarning("❗ Empty topic name or empty topics list")
            return null
        }
        
        try {
            logDebug("🔍 Searching for topic: '$topicName' among ${topics.size} topics")
            
            // Quick exact match first
            topics.find { it.topic.name == topicName }?.let {
                logDebug("✅ Found exact match for: $topicName")
                return it.topic
            }
            
            // Case-insensitive match
            topics.find { 
                it.topic.name.equals(topicName, ignoreCase = true) 
            }?.let {
                logDebug("✅ Found case-insensitive match for: $topicName")
                return it.topic
            }
            
            // Normalize names for better matching
            val normalizedTopicName = topicName.trim().lowercase()
            
            // Partial match as fallback
            topics.find { 
                val normalizedName = it.topic.name.trim().lowercase()
                normalizedName.contains(normalizedTopicName) || 
                normalizedTopicName.contains(normalizedName)
            }?.let {
                logDebug("✅ Found partial match: '${it.topic.name}' for query: '$topicName'")
                return it.topic
            }
            
            // Keyword matching for multi-word topics
            if (normalizedTopicName.contains(" ")) {
                val keywords = normalizedTopicName.split(" ")
                    .filter { it.length > 3 }
                    .toSet()
                    
                if (keywords.isNotEmpty()) {
                    logDebug("🔍 Trying keyword matching with: ${keywords.joinToString()}")
                    val bestMatch = topics
                        .mapNotNull { topic ->
                            val normalizedName = topic.topic.name.trim().lowercase()
                            val matchCount = keywords.count { keyword ->
                                normalizedName.contains(keyword)
                            }
                            if (matchCount > 0) Pair(topic, matchCount) else null
                        }
                        .maxByOrNull { it.second }
                    
                    bestMatch?.first?.topic?.let {
                        logDebug("✅ Found keyword match: '${it.name}' with ${bestMatch.second} keywords")
                        return it
                    }
                }
            }
            
            logDebug("❌ No matching topic found for: $topicName")
            return null
        } catch (e: CancellationException) {
            logWarning("Coroutine cancelled during topic search for: $topicName")
            return null
        } catch (e: Exception) {
            logError("❌ Error searching for topic: ${e.message}", e)
            return null
        }
    }
    
    /**
     * Convert UI topic to domain topic
     */
    fun toDomainTopic(topic: UiTopic): DomainTopic {
        return DomainTopic(
            id = topic.id,
            subjectId = topic.subjectId,
            name = topic.name,
            description = topic.description,
            importance = topic.importance,
            status = topic.status,
            prelimsProgress = topic.prelimsProgress,
            mainsProgress = topic.mainsProgress,
            lastStudiedFor = topic.lastStudiedFor,
            prelimsRevisionCount = topic.prelimsRevisionCount,
            mainsRevisionCount = topic.mainsRevisionCount,
            lastStudied = topic.lastStudied,
            createdAt = topic.createdAt,
            updatedAt = topic.updatedAt
        )
    }
    
    /**
     * Helper function to create a Topic from a domainTopic with optional topicEntity
     */
    fun createTopicFromDomain(
        domainTopic: DomainTopic,
        topicEntity: TopicEntity? = null
    ): UiTopic {
        return topicEntity?.let { entity ->
            // Convert TopicEntity to DomainTopic first using mapper
            val mappedDomain = topicMapper.mapToDomain(entity)
            
            // Then manually convert DomainTopic to UiTopic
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
                updatedAt = mappedDomain.updatedAt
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
            updatedAt = Date()
        )
    }

    /**
     * Helper function to create TopicWithProgress from a domain topic
     */
    suspend fun createTopicWithProgress(domainTopic: DomainTopic): TopicWithProgress {
        try {
            val topicEntity = topicRepository.getTopicById(domainTopic.id)
            val syllabusTopicData = createTopicFromDomain(domainTopic, topicEntity)

            return TopicWithProgress(
                topic = syllabusTopicData,
                prelimsProgress = domainTopic.prelimsProgress,
                mainsProgress = domainTopic.mainsProgress,
                lastStudiedFor = domainTopic.lastStudiedFor,
                revisionsDue = false
            )
        } catch (e: CancellationException) {
            logWarning("Coroutine cancelled while creating topic with progress")
            throw e
        } catch (e: Exception) {
            logError("Error creating topic with progress: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Clear the topic cache
     */
    fun clearCache() {
        topicCache.clear()
        logDebug("🧹 Topic cache cleared")
    }
    
    /**
     * Remove a specific topic from the cache
     */
    fun removeFromCache(topicId: Long) {
        topicCache.entries.removeIf { it.value.id == topicId }
    }
    
    /**
     * Remove a specific topic from the cache by name
     */
    fun removeFromCache(topicName: String) {
        topicCache.remove(topicName)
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