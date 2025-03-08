package com.example.upscmate.ui.components.syllabus

import android.util.Log
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import com.example.upscmate.util.syllabus.SyllabusIDUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Helper class for working with the SyllabusViewModel and topics
 */
object SyllabusHelper {
    /**
     * Helper method to get a topic's ID safely regardless of the model
     * @param topic Can be Topic, TopicEntity, or another model with ID
     * @return The ID if available, or null
     */
    fun getTopicId(topic: Any?): Long? {
        return when (topic) {
            is com.example.upscmate.domain.model.syllabus.Topic -> topic.id
            is com.example.upscmate.data.database.entity.syllabus.TopicEntity -> topic.id
            else -> null
        }
    }
    
    /**
     * This is a patch for the SyllabusComponents.kt - adding this property to match expected usage
     */
    val Topic.topicId: Long
        get() = this.id
    
    /**
     * Another helper property to match expected usage for a Topic
     */
    val Topic.progress: Float
        get() = this.overallProgress
    
    /**
     * Updates a topic's progress by name, with proper error handling and logging
     */
    fun updateTopicProgress(
        viewModel: SyllabusViewModel,
        topicName: String,
        progress: Float,
        scope: CoroutineScope
    ) {
        scope.launch {
            try {
                android.util.Log.d("SyllabusHelper", "Updating topic progress for '$topicName' to $progress")
                viewModel.updateTopicProgressByName(topicName, progress)
                android.util.Log.d("SyllabusHelper", "Update for '$topicName' completed")
            } catch (e: Exception) {
                android.util.Log.e("SyllabusHelper", "Error updating topic: $topicName", e)
            }
        }
    }

    /**
    * Build hierarchical sections from the flat list of topics.
    * This is the standardized implementation used across all subject screens.
    * 
    * @param topics List of topics with their progress information
    * @param subjectId The ID of the subject
    * @return List of hierarchical sections with topics and subtopics
    */
    fun buildHierarchicalSections(
        topics: List<TopicWithProgress>,
        subjectId: Long
    ): List<SectionData> {
        // Log the topics we're working with
        Log.d("SyllabusHelper", "Building sections from ${topics.size} topics for subject $subjectId")
        val allTopicIds = topics.map { it.topic.id }
        
        // Chapter IDs are typically X001, X002, X003 (subjectId * 1000 + index)
        val basePrefix = subjectId * 1000
        val chapterIds = allTopicIds.filter { 
            it >= basePrefix && it < basePrefix + 1000 && it % 1000 == 0L
        }.sorted()
        
        if (chapterIds.isEmpty()) {
            // Fallback if no chapters found with the expected pattern
            Log.d("SyllabusHelper", "No chapter IDs found with expected pattern")
            
            // Try alternative pattern: X001, X002, X003 (subjectId * 100 + index)
            val alternativeChapterIds = allTopicIds.filter { 
                it >= basePrefix && it < basePrefix + 1000 && it % 100 == 1L
            }.sorted()
            
            if (alternativeChapterIds.isNotEmpty()) {
                Log.d("SyllabusHelper", "Using alternative chapter IDs: $alternativeChapterIds")
                return alternativeChapterIds.mapNotNull { chapterId ->
                    // Find the chapter topic
                    val chapterTopic = topics.find { it.topic.id == chapterId }
                        ?: return@mapNotNull null
                    
                    // Find topics that could be related to this chapter
                    val relatedTopics = topics.filter { topic ->
                        val topicId = topic.topic.id
                        topicId != chapterId && topicId.toString().startsWith(chapterId.toString().substring(0, 2))
                    }.sortedBy { it.topic.id }
                    
                    SectionData(
                        title = chapterTopic.topic.name,
                        topics = relatedTopics.map { topicWithProgress ->
                            val topicId = topicWithProgress.topic.id
                            
                            // Get potential subtopics
                            val subtopicsForTopic = topics.filter { subtopic ->
                                val subtopicId = subtopic.topic.id
                                subtopicId != topicId && subtopicId.toString().startsWith(topicId.toString().substring(0, 3))
                            }.sortedBy { it.topic.id }
                            .map { it.topic.name }
                            
                            TopicData(
                                title = topicWithProgress.topic.name,
                                subtopics = if (subtopicsForTopic.isEmpty()) {
                                    if (topicWithProgress.topic.description?.isNotEmpty() == true) {
                                        listOf(topicWithProgress.topic.description)
                                    } else {
                                        listOf("No subtopics available")
                                    }
                                } else {
                                    subtopicsForTopic
                                },
                                topicId = topicWithProgress.topic.id
                            )
                        }
                    )
                }
            }
            
            // If still no chapters found, group by ID patterns
            Log.d("SyllabusHelper", "No standard patterns found, using ID grouping")
            
            // Group by first digit of ID
            val idGroups = topics
                .groupBy { it.topic.id.toString()[0] }
                .mapValues { (_, topics) -> topics.sortedBy { it.topic.id } }
            
            return idGroups.map { (groupKey, groupTopics) ->
                // First topic in group becomes the section title
                val firstTopic = groupTopics.firstOrNull()
                
                // Skip empty groups
                if (firstTopic == null) return@map null
                
                SectionData(
                    title = firstTopic.topic.name,
                    topics = groupTopics.drop(1).map { topicWithProgress ->
                        TopicData(
                            title = topicWithProgress.topic.name,
                            subtopics = if (topicWithProgress.topic.description?.isNotEmpty() == true) {
                                listOf(topicWithProgress.topic.description)
                            } else {
                                listOf("No subtopics available")
                            },
                            topicId = topicWithProgress.topic.id
                        )
                    }
                )
            }.filterNotNull()
        }
        
        // Map each chapter ID to a section using the standard hierarchical structure
        return chapterIds.mapNotNull { chapterId ->
            // Find the chapter topic
            val chapterTopic = topics.find { it.topic.id == chapterId }
                ?: return@mapNotNull null
            
            // Find topics within this chapter using SyllabusIDUtil for consistent ID generation
            val topicsForChapter = topics.filter { topic ->
                val topicId = topic.topic.id
                val expectedPattern = (chapterId < topicId && 
                                     topicId < SyllabusIDUtil.generateTopicId(chapterId, 100) && 
                                     topic.topic.id != chapterId)
                expectedPattern
            }.sortedBy { it.topic.id }
            
            SectionData(
                title = chapterTopic.topic.name,
                topics = topicsForChapter.map { topicWithProgress ->
                    val topicId = topicWithProgress.topic.id
                    
                    // Find subtopics using SyllabusIDUtil for consistent ID generation
                    val subtopicsForTopic = topics.filter { subtopic ->
                        val subtopicId = subtopic.topic.id
                        val expectedPattern = (subtopicId > SyllabusIDUtil.generateSubtopicId(topicId, 0) && 
                                             subtopicId < SyllabusIDUtil.generateSubtopicId(topicId, 10) && 
                                             subtopic.topic.id != topicId)
                        expectedPattern
                    }.sortedBy { it.topic.id }
                    .map { it.topic.name }
                    
                    TopicData(
                        title = topicWithProgress.topic.name,
                        subtopics = if (subtopicsForTopic.isEmpty()) {
                            if (topicWithProgress.topic.description?.isNotEmpty() == true) {
                                listOf(topicWithProgress.topic.description)
                            } else {
                                listOf("No subtopics available")
                            }
                        } else {
                            subtopicsForTopic
                        },
                        topicId = topicWithProgress.topic.id
                    )
                }
            )
        }
    }
}