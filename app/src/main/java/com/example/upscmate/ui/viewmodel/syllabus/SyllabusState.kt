package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.util.Date
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic

/**
 * UI model for Topic
 */
@Immutable
data class Topic(
    val id: Long,
    val subjectId: Long,
    val name: String,
    val description: String?,
    val importance: Int,
    val status: com.example.upscmate.data.database.entity.syllabus.TopicStatus,
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudiedFor: PreparationType?,
    val prelimsRevisionCount: Int,
    val mainsRevisionCount: Int,
    val lastStudied: Date?,
    val createdAt: Date,
    val updatedAt: Date,
    val parentId: Long? = null,
    val level: Int = 1,
    val subSubtopics: List<com.example.upscmate.domain.model.syllabus.SubSubTopic>? = null,
    val content: String? = null,
    val contentJson: String? = null,
    val resourcesJson: String? = null
)

/**
 * Represents the UI state for the syllabus screen
 */
@Stable
data class SyllabusUiState(
    val subjectId: Long? = null,
    val selectedType: PreparationType = PreparationType.PRELIMS,
    val topics: List<TopicWithProgress> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val subject: SubjectEntity? = null,
    // Hierarchical navigation state
    val currentLevel: Int = 0, // 0=Subject, 1=Chapter, 2=Topic, 3=Subtopic
    val currentChapterId: Long? = null,
    val currentTopicId: Long? = null,
    // Display state
    val showSubtopics: Boolean = false,
    val expandedTopicIds: Set<Long> = emptySet()
)

/**
 * Represents a topic with its progress information
 */
data class TopicWithProgress(
    val topic: Topic,
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudiedFor: PreparationType?,
    val revisionsDue: Boolean
) {
    companion object {
        /**
         * Factory method to create a TopicWithProgress from a domain model Topic
         */
        fun fromDomainTopic(domainTopic: DomainTopic): TopicWithProgress {
            val syllabusTopicData = Topic(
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
            
            return TopicWithProgress(
                topic = syllabusTopicData,
                prelimsProgress = domainTopic.prelimsProgress,
                mainsProgress = domainTopic.mainsProgress,
                lastStudiedFor = domainTopic.lastStudiedFor,
                revisionsDue = domainTopic.needsRevision
            )
        }
    }
}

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
            val entity = topicRepository.getTopicByName(topicName)
            if (entity != null) {
                val domainTopic = topicMapper.mapToDomain(entity)
                logDebug("Found topic in database: $topicName with ID ${domainTopic.id}")
                topicCache["${domainTopic.subjectId}:$topicName"] = domainTopic
                return domainTopic
            }
            logWarning("Topic not found in repository: $topicName")
            return null
        } catch (e: CancellationException) {
            logWarning("Coroutine cancelled during topic lookup for: $topicName")
            throw e
        } catch (e: Exception) {
            logError("Error finding topic by name '$topicName': ${e.message}", e)
            return null
        }
    }

    fun findTopicInTopics(topicName: String, topics: List<TopicWithProgress>): Topic? {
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
    fun toDomainTopic(uiTopic: Topic): DomainTopic {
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
            content = uiTopic.content, // Assuming UiTopic has 'content'
            contentJson = uiTopic.contentJson,
            resourcesJson = uiTopic.resourcesJson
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
        Timber.Forest.tag(TAG).d(message)
    }

    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.Forest.tag(TAG).e(error, message)
        } else {
            Timber.Forest.tag(TAG).e(message)
        }
    }

    private fun logWarning(message: String) {
        Timber.Forest.tag(TAG).w(message)
    }
}

/**
 * Manages UI state updates for the Syllabus screen.
 * Scoped per ViewModel (not @Singleton) so navigating between overview and subject screens never stomps state.
 */
class SyllabusUiStateManager @Inject constructor() {
    private val TAG = "SyllabusUiStateManager"

    private val _uiState = MutableStateFlow(SyllabusUiState())
    val uiState: StateFlow<SyllabusUiState> = _uiState.asStateFlow()

    /**
     * Set loading state
     */
    fun setLoading(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading) }
        logDebug("Set loading state to $isLoading")
    }

    /**
     * Set loading state with a message
     */
    fun setLoading(isLoading: Boolean, message: String?) {
        _uiState.update {
            it.copy(
                isLoading = isLoading,
                message = message
            )
        }
        logDebug("Set loading state to $isLoading with message: $message")
    }

    /**
     * Set error message
     */
    fun setError(error: String?) {
        _uiState.update { it.copy(error = error) }
        if (error != null) {
            logError("Error set: $error")
        }
    }

    /**
     * Set informational message
     */
    fun setMessage(message: String?) {
        _uiState.update { it.copy(message = message) }
        logDebug("Message set: $message")
    }

    /**
     * Update topics list with new topics
     */
    fun setTopics(topics: List<TopicWithProgress>) {
        _uiState.update {
            it.copy(
                topics = topics,
                isLoading = false
            )
        }
        logDebug("Updated topics list with ${topics.size} items")
    }

    /**
     * Set current subject
     */
    fun setSubject(subject: SubjectEntity?) {
        _uiState.update { it.copy(subject = subject) }
        logDebug("Set current subject to ${subject?.name}")
    }

    /**
     * Set current subject ID
     */
    fun setSubjectId(subjectId: Long?) {
        _uiState.update { it.copy(subjectId = subjectId) }
        logDebug("Set subject ID to $subjectId")
    }

    /**
     * Navigate to a subject view, updating the current level and subject ID.
     */
    fun navigateToSubject(subjectId: Long) {
        _uiState.update {
            it.copy(
                subjectId = subjectId, // Corrected from currentSubjectId
                currentLevel = 1, // 1 typically represents the subject level
                currentTopicId = null // Clear any specific topic selection
            )
        }
        logDebug("Navigated to subject with ID: $subjectId")
    }

    /**
     * Navigate to a topic view (level 2)
     */
    fun navigateToTopic(topicId: Long) {
        _uiState.update {
            it.copy(
                currentTopicId = topicId,
                currentLevel = 2
            )
        }
        logDebug("Navigated to topic with ID: $topicId")
    }

    /**
     * Clear transient UI message after showing toast/snackbar
     */
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    /**
     * Update navigation level and current topic ID
     */
    fun navigateToSubtopic(topicId: Long) {
        _uiState.update {
            it.copy(
                currentTopicId = topicId,
                currentLevel = 3
            )
        }
        logDebug("Navigated to subtopic with ID: $topicId")
    }

    /**
     * Navigate back to a specific level
     */
    fun navigateBack(targetLevel: Int? = null) {
        _uiState.update {
            it.copy(
                currentLevel = targetLevel ?: (it.currentLevel - 1).coerceAtLeast(0),
                currentTopicId = if (targetLevel == 3) it.currentTopicId else null
            )
        }
        logDebug("Navigated back to level: ${targetLevel ?: (_uiState.value.currentLevel - 1).coerceAtLeast(0)}")
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
        logDebug("Cleared error message")
    }

    /**
     * Reset all state when selecting a new subject
     */
    fun clearTopicsForNewSubject(subjectId: Long) {
        _uiState.update {
            it.copy(
                subjectId = subjectId,
                isLoading = true,
                topics = emptyList()
            )
        }
        logDebug("Cleared topics for new subject ID: $subjectId")
    }

    /**
     * Update topic progress in the UI state
     */
    fun updateTopicProgress(
        topicId: Long,
        progress: Float,
        preparationType: PreparationType
    ) {
        _uiState.update { state ->
            val updatedTopics = state.topics.map { topicWithProgress ->
                if (topicWithProgress.topic.id == topicId) {
                    when (preparationType) {
                        PreparationType.PRELIMS -> topicWithProgress.copy(
                            prelimsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                prelimsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                        PreparationType.MAINS -> topicWithProgress.copy(
                            mainsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                mainsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                        PreparationType.BOTH -> topicWithProgress.copy(
                            prelimsProgress = progress,
                            mainsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                prelimsProgress = progress,
                                mainsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                    }
                } else topicWithProgress
            }

            state.copy(topics = updatedTopics)
        }
        logDebug("Updated progress for topic $topicId to $progress")
    }

    /**
     * Set preparation type
     */
    fun setPreparationType(type: PreparationType) {
        _uiState.update { it.copy(selectedType = type) }
        logDebug("Set preparation type to $type")
    }

    /**
     * Update complete UI state
     */
    fun updateState(update: (SyllabusUiState) -> SyllabusUiState) {
        _uiState.update { update(it) }
        logDebug("Updated UI state with custom update function")
    }

    // Logging helper functions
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

}