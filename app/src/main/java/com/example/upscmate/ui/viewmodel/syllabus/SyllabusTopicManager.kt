package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.data.repository.syllabus.TopicRepository // Updated import
import kotlinx.coroutines.CancellationException
import timber.log.Timber
import java.util.Date // Added for default date
import java.util.concurrent.ConcurrentHashMap
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic
import com.example.upscmate.ui.viewmodel.syllabus.Topic as UiTopic // Assuming this is com.example.upscmate.ui.viewmodel.syllabus.Topic
import com.example.upscmate.data.database.entity.syllabus.PreparationType // For DomainTopic.lastStudiedFor
import com.example.upscmate.data.database.entity.syllabus.TopicStatus // For DomainTopic.status
import com.example.upscmate.domain.model.syllabus.SubSubTopic // For DomainTopic.subSubtopics
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager class that handles topic-related operations,
 * focusing on fetching domain topics by name with caching,
 * and searching within existing UI topic lists.
 */
@Singleton // Added Singleton annotation
class SyllabusTopicManager @Inject constructor( // Added @Inject
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository
) {
    private val topicCache = ConcurrentHashMap<String, DomainTopic>()
    private val TAG = "SyllabusTopicManager"

    suspend fun getTopicByName(topicName: String): DomainTopic? {
        try {
            topicCache[topicName]?.let {
                logDebug("🔍 Cache hit for topic: $topicName")
                return it
            }
            val entity = topicRepository.getTopicByName(topicName)
            if (entity != null) {
                val domainTopic = topicMapper.mapToDomain(entity)
                logDebug("📂 Found topic in database: $topicName with ID ${domainTopic.id}")
                topicCache[topicName] = domainTopic
                return domainTopic
            }
            logWarning("❓ Topic not found in repository: $topicName")
            return null
        } catch (e: CancellationException) {
            logWarning("Coroutine cancelled during topic lookup for: $topicName")
            throw e
        } catch (e: Exception) {
            logError("❌ Error finding topic by name '$topicName': ${e.message}", e)
            return null
        }
    }

    fun findTopicInTopics(topicName: String, topics: List<TopicWithProgress>): UiTopic? {
        if (topicName.isBlank() || topics.isEmpty()) {
            logWarning("❗ Empty topic name or empty topics list for findTopicInTopics")
            return null
        }
        try {
            logDebug("🔍 Searching for UiTopic: '$topicName' among ${topics.size} topics")
            topics.find { it.topic.name == topicName }?.let {
                logDebug("✅ Found exact match for: $topicName")
                return it.topic
            }
            topics.find { 
                it.topic.name.equals(topicName, ignoreCase = true) 
            }?.let {
                logDebug("✅ Found case-insensitive match for: $topicName")
                return it.topic
            }
            val normalizedTopicName = topicName.trim().lowercase()
            topics.find { 
                val normalizedName = it.topic.name.trim().lowercase()
                normalizedName.contains(normalizedTopicName) || 
                normalizedTopicName.contains(normalizedName)
            }?.let {
                logDebug("✅ Found partial match: '${it.topic.name}' for query: '$topicName'")
                return it.topic
            }
            if (normalizedTopicName.contains(" ")) {
                val keywords = normalizedTopicName.split(" ")
                    .filter { it.length > 2 }
                    .toSet()
                if (keywords.isNotEmpty()) {
                    logDebug("🔍 Trying keyword matching with: ${keywords.joinToString()}")
                    val bestMatch = topics
                        .mapNotNull { topicWithProgress ->
                            val normalizedName = topicWithProgress.topic.name.trim().lowercase()
                            val matchCount = keywords.count { keyword ->
                                normalizedName.contains(keyword)
                            }
                            if (matchCount > 0) Pair(topicWithProgress.topic, matchCount) else null
                        }
                        .maxByOrNull { it.second }
                    bestMatch?.first?.let {
                        logDebug("✅ Found keyword match: '${it.name}' with ${bestMatch.second} keywords")
                        return it
                    }
                }
            }
            logDebug("❌ No matching UiTopic found for: $topicName in the provided list")
            return null
        } catch (e: Exception) {
            logError("❌ Error searching for topic '$topicName' in list: ${e.message}", e)
            return null
        }
    }

    /**
     * Converts a UiTopic (assumed to be com.example.upscmate.ui.viewmodel.syllabus.Topic)
     * to a DomainTopic. Aligned with DomainTopic structure and SyllabusViewModel's conversion.
     */
    fun toDomainTopic(uiTopic: UiTopic): DomainTopic {
        logDebug("🔄 Converting UiTopic '${uiTopic.name}' (ID: ${uiTopic.id}) to DomainTopic")
        // Assuming UiTopic has fields similar to those used in SyllabusViewModel's convertUiTopicToDomainTopic
        return DomainTopic(
            id = uiTopic.id, // Assuming UiTopic has 'id'
            subjectId = uiTopic.subjectId, // Assuming UiTopic has 'subjectId'
            name = uiTopic.name, // Assuming UiTopic has 'name'
            description = uiTopic.description, // Assuming UiTopic has 'description'
            importance = uiTopic.importance, // Assuming UiTopic has 'importance'
            status = uiTopic.status, // Assuming UiTopic has 'status' of type TopicStatus
            prelimsProgress = uiTopic.prelimsProgress, // Assuming UiTopic has 'prelimsProgress'
            mainsProgress = uiTopic.mainsProgress, // Assuming UiTopic has 'mainsProgress'
            lastStudiedFor = uiTopic.lastStudiedFor, // Assuming UiTopic has 'lastStudiedFor' of type PreparationType?
            prelimsRevisionCount = uiTopic.prelimsRevisionCount, // Assuming UiTopic has 'prelimsRevisionCount'
            mainsRevisionCount = uiTopic.mainsRevisionCount, // Assuming UiTopic has 'mainsRevisionCount'
            lastStudied = uiTopic.lastStudied, // Assuming UiTopic has 'lastStudied' of type Date?
            createdAt = uiTopic.createdAt, // Assuming UiTopic has 'createdAt' of type Date
            updatedAt = uiTopic.updatedAt, // Assuming UiTopic has 'updatedAt' of type Date
            parentId = uiTopic.parentId, // Assuming UiTopic has 'parentId'
            level = uiTopic.level, // Assuming UiTopic has 'level'
            subSubtopics = uiTopic.subSubtopics, // Assuming UiTopic has 'subSubtopics' of type List<SubSubTopic>?
            content = uiTopic.content // Assuming UiTopic has 'content'
        )
    }
    
    fun clearCache() {
        topicCache.clear()
        logDebug("🧹 Topic cache cleared")
    }
    
    fun removeFromCache(topicId: Long) {
        var removedKey: String? = null
        for ((key, value) in topicCache) {
            if (value.id == topicId) {
                removedKey = key
                break
            }
        }
        removedKey?.let {
            topicCache.remove(it)
            logDebug("🗑️ Removed topic with ID $topicId (name: $it) from cache")
        }
    }
    
    fun removeFromCache(topicName: String) {
        topicCache.remove(topicName)
        logDebug("🗑️ Removed topic '$topicName' from cache")
    }
    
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
