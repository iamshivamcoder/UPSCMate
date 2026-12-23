package com.example.upscmate.ui.components.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.model.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap

/**
 * Helper class for working with the SyllabusViewModel and building exact parentId-based topic hierarchies.
 */
object SyllabusHelper {
    private data class CacheEntry(
        val signature: Int,
        val timestamp: Long,
        val sections: List<SectionData>
    )

    private val sectionCache = ConcurrentHashMap<Long, CacheEntry>()
    private const val SECTION_CACHE_TTL = 10_000L

    fun clearAllCaches() {
        sectionCache.clear()
        Timber.d("All section caches cleared")
    }

    fun getTopicId(topic: Any?): Long? {
        return when (topic) {
            is com.example.upscmate.domain.model.syllabus.Topic -> topic.id
            is com.example.upscmate.data.database.entity.syllabus.TopicEntity -> topic.id
            else -> null
        }
    }

    val Topic.topicId: Long
        get() = this.id

    val Topic.progress: Float
        get() = this.overallProgress

    private fun progressFor(item: TopicWithProgress, subjectId: Long): Float {
        return when (subjectId) {
            in 1L..10L -> item.prelimsProgress
            in 11L..20L -> item.mainsProgress
            else -> (item.prelimsProgress + item.mainsProgress) / 2f
        }.coerceIn(0f, 1f)
    }

    fun updateTopicProgress(
        viewModel: SyllabusViewModel,
        topicName: String,
        progress: Float,
        scope: CoroutineScope
    ) {
        scope.launch {
            try {
                viewModel.updateTopicProgressByName(topicName, progress.coerceIn(0f, 1f))
            } catch (e: Exception) {
                Timber.tag("SyllabusHelper").e(e, "Error updating topic: $topicName")
            }
        }
    }

    /**
     * Build hierarchical sections from the flat list of topics using real parentId links and levels.
     * Supports both 3-level (chapter -> topic -> subtopic) and 4-level (subSubject -> chapter -> topic -> subtopic) trees.
     */
    fun buildHierarchicalSections(
        topics: List<TopicWithProgress>,
        subjectId: Long
    ): List<SectionData> {
        if (topics.isEmpty()) return emptyList()

        // Signature includes IDs, statuses, and progress so cached results are never stale after marking complete
        val signature = topics.fold(17) { acc, item ->
            var h = acc * 31 + item.topic.id.hashCode()
            h = h * 31 + item.topic.status.ordinal
            h = h * 31 + (progressFor(item, subjectId) * 100).toInt()
            h
        }
        val now = System.currentTimeMillis()
        sectionCache[subjectId]?.let { cached ->
            if (cached.signature == signature && now - cached.timestamp < SECTION_CACHE_TTL) {
                return cached.sections
            }
        }

        val byParent = topics.groupBy { it.topic.parentId }
        val roots = topics.filter { it.topic.parentId == null }.sortedBy { it.topic.name }
        val maxLevel = topics.maxOfOrNull { it.topic.level } ?: 1

        val sections = if (maxLevel >= 4) {
            // 4-level tree (e.g., History, Geography): level 1 = subSubject, level 2 = chapter, level 3 = topic, level 4 = subtopic
            roots.flatMap { subSubject ->
                val chapters = byParent[subSubject.topic.id].orEmpty().sortedBy { it.topic.name }
                if (chapters.isEmpty()) {
                    listOf(
                        SectionData(
                            title = subSubject.topic.name,
                            topics = listOf(toTopicData(subSubject, emptyList(), subjectId))
                        )
                    )
                } else {
                    chapters.map { chapter ->
                        val chapterTopics = byParent[chapter.topic.id].orEmpty().sortedBy { it.topic.name }
                        val topicDatas = if (chapterTopics.isEmpty()) {
                            listOf(toTopicData(chapter, emptyList(), subjectId))
                        } else {
                            chapterTopics.map { topic ->
                                val subtopics = byParent[topic.topic.id].orEmpty().sortedBy { it.topic.name }
                                toTopicData(topic, subtopics, subjectId)
                            }
                        }
                        SectionData(
                            title = "${subSubject.topic.name} • ${chapter.topic.name}",
                            topics = topicDatas
                        )
                    }
                }
            }
        } else {
            // 3-level tree (Prelims, Mains GS, Essay, Governance, Optionals): level 1 = chapter, level 2 = topic, level 3 = subtopic
            roots.map { chapter ->
                val chapterTopics = byParent[chapter.topic.id].orEmpty().sortedBy { it.topic.name }
                val topicDatas = if (chapterTopics.isEmpty()) {
                    listOf(toTopicData(chapter, emptyList(), subjectId))
                } else {
                    chapterTopics.map { topic ->
                        val subtopics = byParent[topic.topic.id].orEmpty().sortedBy { it.topic.name }
                        toTopicData(topic, subtopics, subjectId)
                    }
                }
                SectionData(
                    title = chapter.topic.name,
                    topics = topicDatas
                )
            }
        }

        // Preserve any orphan topics whose parentId is missing from the current list
        val placedIds = sections.flatMap { s ->
            s.topics.flatMap { t -> listOf(t.topicId) + t.subtopicIds }
        }.toSet()
        val orphans = topics.filter { it.topic.parentId != null && it.topic.id !in placedIds && (it.topic.level >= 3 || byParent[it.topic.id].isNullOrEmpty()) }
        val finalSections = if (roots.isEmpty() || (sections.isEmpty() && topics.isNotEmpty())) {
            listOf(
                SectionData(
                    title = "Topics",
                    topics = topics.sortedBy { it.topic.name }.map { toTopicData(it, emptyList(), subjectId) }
                )
            )
        } else if (orphans.isNotEmpty() && sections.none { it.title == "Other Topics" }) {
            // Only surface orphans that aren't structural level-1/2 headers already represented
            val leafOrphans = orphans.filter { orphan ->
                topics.none { it.topic.id == orphan.topic.parentId }
            }
            if (leafOrphans.isNotEmpty()) {
                sections + SectionData(
                    title = "Additional Topics",
                    topics = leafOrphans.sortedBy { it.topic.name }.map { toTopicData(it, emptyList(), subjectId) }
                )
            } else {
                sections
            }
        } else {
            sections
        }

        sectionCache[subjectId] = CacheEntry(signature, now, finalSections)
        return finalSections
    }

    private fun toTopicData(
        topic: TopicWithProgress,
        subtopics: List<TopicWithProgress>,
        subjectId: Long
    ): TopicData {
        val displayProgress = if (subtopics.isNotEmpty()) {
            subtopics.map { progressFor(it, subjectId) }.average().toFloat().coerceIn(0f, 1f)
        } else {
            progressFor(topic, subjectId)
        }
        val isCompleted = if (subtopics.isNotEmpty()) {
            subtopics.all { it.topic.status == TopicStatus.COMPLETED }
        } else {
            topic.topic.status == TopicStatus.COMPLETED
        }
        return TopicData(
            title = topic.topic.name,
            subtopics = subtopics.map { it.topic.name },
            topicId = topic.topic.id,
            progress = displayProgress,
            isCompleted = isCompleted,
            subtopicIds = subtopics.map { it.topic.id },
            subtopicCompleted = subtopics.map { it.topic.status == TopicStatus.COMPLETED }
        )
    }
}