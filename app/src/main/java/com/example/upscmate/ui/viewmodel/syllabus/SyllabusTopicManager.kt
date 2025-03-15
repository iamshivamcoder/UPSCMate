package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import timber.log.Timber
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic

/**
 * Manager class that handles topic-related operations,
 * extracted from SyllabusViewModel to reduce complexity
 */
class SyllabusTopicManager(
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository
) {
    // Cache to avoid redundant topic lookups
    private val topicCache = ConcurrentHashMap<String, Topic>()
    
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

            // Not found
            logWarning("❓ Topic not found: $topicName")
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
    fun findTopicInTopics(topicName: String, topics: List<TopicWithProgress>): Topic? {
        // Quick exact match first
        topics.find { it.topic.name == topicName }?.let {
            return it.topic
        }
        
        // Case-insensitive match
        topics.find { 
            it.topic.name.equals(topicName, ignoreCase = true) 
        }?.let {
            return it.topic
        }
        
        // Partial match as fallback
        topics.find { 
            it.topic.name.contains(topicName, ignoreCase = true) || 
            topicName.contains(it.topic.name, ignoreCase = true) 
        }?.let {
            return it.topic
        }
        
        // Keyword matching for multi-word topics
        if (topicName.contains(" ")) {
            val keywords = topicName.split(" ")
                .filter { it.length > 3 }
                .toSet()
                
            if (keywords.isNotEmpty()) {
                val bestMatch = topics
                    .mapNotNull { topic ->
                        val matchCount = keywords.count { keyword ->
                            topic.topic.name.contains(keyword, ignoreCase = true)
                        }
                        if (matchCount > 0) Pair(topic, matchCount) else null
                    }
                    .maxByOrNull { it.second }
                
                return bestMatch?.first?.topic
            }
        }
        
        return null
    }
    
    /**
     * Convert UI topic to domain topic
     */
    fun toDomainTopic(topic: Topic): DomainTopic {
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