package com.example.upscmate.ui.components.syllabus

import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.model.SectionData
import com.example.upscmate.ui.model.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import com.example.upscmate.util.syllabus.SyllabusIDUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Helper class for working with the SyllabusViewModel and topics
 */
object SyllabusHelper {
    // Cache for processed hierarchical sections to avoid redundant processing
    private val sectionCache = mutableMapOf<Long, List<SectionData>>()
    private val sectionCacheTimestamps = mutableMapOf<Long, Long>()
    private const val SECTION_CACHE_TTL = 30000L // 30 seconds TTL for section cache
    
    // Clear all caches - useful when data is refreshed
    fun clearAllCaches() {
        sectionCache.clear()
        sectionCacheTimestamps.clear()
        Timber.d("All section caches cleared")
    }
    
    // Check if cached sections for a subject are still valid
    private fun isCacheValid(subjectId: Long): Boolean {
        val timestamp = sectionCacheTimestamps[subjectId] ?: return false
        val now = System.currentTimeMillis()
        return (now - timestamp < SECTION_CACHE_TTL)
    }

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
     * Creates a TopicData object from a TopicWithProgress and its subtopics
     * Centralizes the logic for creating TopicData to avoid duplication
     */
    private fun createTopicData(
        topicWithProgress: TopicWithProgress,
        subtopicNames: List<String> = emptyList()
    ): TopicData {
        return TopicData(
            title = topicWithProgress.topic.name,
            subtopics = if (subtopicNames.isNotEmpty()) {
                subtopicNames
            } else if (topicWithProgress.topic.description?.isNotEmpty() == true) {
                listOf(topicWithProgress.topic.description)
            } else {
                listOf("No details available")
            },
            topicId = topicWithProgress.topic.id
        )
    }
    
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
                Timber.d("🔄 Request: Updating topic progress for '$topicName' to $progress")
                
                // First, get current progress for comparison
                val topicBefore = viewModel.getTopicByName(topicName)
                val beforePrelims = topicBefore?.prelimsProgress ?: 0f
                val beforeMains = topicBefore?.mainsProgress ?: 0f
                Timber.d("📊 Before update - Topic: $topicName, ID: ${topicBefore?.id}, " +
                          "Prelims: $beforePrelims, Mains: $beforeMains")
                
                // Update progress
                viewModel.updateTopicProgressByName(topicName, progress)
                Timber.d("✅ Progress update initiated")
                
                // Verify progress was updated correctly (with longer delay)
                delay(2000) // Increased delay for database operations
                val topicAfter = viewModel.getTopicByName(topicName)
                val afterPrelims = topicAfter?.prelimsProgress ?: 0f
                val afterMains = topicAfter?.mainsProgress ?: 0f
                
                if (afterPrelims == progress || afterMains == progress) {
                    Timber.d("✅ Verification success - Topic: $topicName, " +
                             "New Progress - Prelims: $afterPrelims, Mains: $afterMains")
                } else {
                    Timber.e("❌ Verification failed - Topic: $topicName, " +
                              "Expected: $progress, Actual - Prelims: $afterPrelims, Mains: $afterMains. " +
                              "Will retry update...")
                    
                    // Retry once after a longer delay
                    delay(3000)
                    val retryTopicAfter = viewModel.getTopicByName(topicName)
                    if (retryTopicAfter?.prelimsProgress == progress || retryTopicAfter?.mainsProgress == progress) {
                        Timber.d("✅ Retry verification success - Topic: $topicName")
                    } else {
                        Timber.e("❌ Retry verification also failed - Topic: $topicName")
                    }
                }
            } catch (e: Exception) {
                Timber.e("❌ Error updating topic: $topicName", e)
            }
        }
    }

    /**
    * Build hierarchical sections from the flat list of topics.
    * This is the standardized implementation used across all subject screens.
    * This version handles both standard hierarchy and the new subSubjects hierarchy.
    * 
    * @param topics List of topics with their progress information
    * @param subjectId The ID of the subject
    * @return List of hierarchical sections with topics and subtopics
    */
    fun buildHierarchicalSections(
        topics: List<TopicWithProgress>,
        subjectId: Long
    ): List<SectionData> {
        // Check cache first for better performance
        if (isCacheValid(subjectId) && sectionCache.containsKey(subjectId)) {
            val cachedSections = sectionCache[subjectId]
            if (cachedSections != null && cachedSections.isNotEmpty()) {
                Timber.d("Using cached hierarchical sections for subject $subjectId")
                return cachedSections
            }
        }
    
        // Log the topics we're working with
        Timber.d("Building sections from ${topics.size} topics for subject $subjectId")
        val allTopicIds = topics.map { it.topic.id }

        // Special handling for specific subjects
        if (subjectId == 1L) {
            // History subject has special handling
            Timber.d("Using special handling for History subject")
            val sections = buildHistorySections(topics, subjectId)
            // Cache the result
            sectionCache[subjectId] = sections
            sectionCacheTimestamps[subjectId] = System.currentTimeMillis()
            return sections
        } else if (subjectId == 21L || subjectId == 22L) {
            // Psychology Papers have special handling for chapter organization
            Timber.d("Using special handling for Psychology Paper ${subjectId - 20}")
            val sections = buildPsychologyTopics(topics, subjectId)
            // Cache the result
            sectionCache[subjectId] = sections
            sectionCacheTimestamps[subjectId] = System.currentTimeMillis()
            return sections
        } else if (subjectId in 11L..15L) {
            // GS Papers also need special handling
            Timber.d("Using special handling for GS Paper ${subjectId - 10}")
            val sections = buildGSPaperTopics(topics, subjectId)
            // Cache the result
            sectionCache[subjectId] = sections
            sectionCacheTimestamps[subjectId] = System.currentTimeMillis()
            return sections
        }
        
        // Standard processing for other subjects
        // Chapter IDs are typically X001, X002, X003 (subjectId * 1000 + index)
        val basePrefix = subjectId * 1000
        val chapterIds = allTopicIds.filter { 
            it >= basePrefix && it < basePrefix + 1000 && it % 1000 == 0L
        }.sorted()
        
        if (chapterIds.isEmpty()) {
            // Fallback if no chapters found with the expected pattern
            Timber.d("No chapter IDs found with expected pattern")
            
            // Try alternative pattern: X001, X002, X003 (subjectId * 100 + index)
            val alternativeChapterIds = allTopicIds.filter { 
                it >= basePrefix && it < basePrefix + 1000 && it % 100 == 1L
            }.sorted()
            
            if (alternativeChapterIds.isNotEmpty()) {
                Timber.d("Using alternative chapter IDs: $alternativeChapterIds")
                val result = alternativeChapterIds.mapNotNull { chapterId ->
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
                // Cache the result before returning
                sectionCache[subjectId] = result
                sectionCacheTimestamps[subjectId] = System.currentTimeMillis()
                return result
            }
            
            // If still no chapters found, group by ID patterns
            Timber.d("No standard patterns found, using ID grouping")
            
            // Group by first digit of ID
            val idGroups = topics
                .groupBy { it.topic.id.toString()[0] }
                .mapValues { (_, topics) -> topics.sortedBy { it.topic.id } }
            
            val result = idGroups.map { (groupKey, groupTopics) ->
                // First topic in group becomes the section title
                val firstTopic = groupTopics.firstOrNull()
                
                // Skip empty groups
                if (firstTopic == null) return@map null
                
                SectionData(
                    title = firstTopic.topic.name,
                    topics = groupTopics.drop(1).map { topicWithProgress ->
                        createTopicData(topicWithProgress)
                    }
                )
            }.filterNotNull()
            // Cache the result before returning
            sectionCache[subjectId] = result
            sectionCacheTimestamps[subjectId] = System.currentTimeMillis()
            return result
        }
        
        // Map each chapter ID to a section using the standard hierarchical structure
        val result = chapterIds.mapNotNull { chapterId ->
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
                    val chapterId = chapterId
                    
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
                        subtopics = subtopicsForTopic,
                        topicId = topicWithProgress.topic.id
                    )
                }
            )
        }
        // Cache the result before returning
        sectionCache[subjectId] = result
        sectionCacheTimestamps[subjectId] = System.currentTimeMillis()
        return result
    }

    /**
    * Special handling for History subject
    * This method recognizes the subSubjects structure in the History subject
    */
    private fun buildHistorySections(
        topics: List<TopicWithProgress>,
        subjectId: Long
    ): List<SectionData> {
        Timber.d("Building special sections for History subject")

        // Find all top-level subSubject topics (level 1)
        val subSubjectTopics = topics.filter { 
            it.topic.id % 100 == 0L && 
            it.topic.id >= subjectId * 100 && 
            it.topic.id < (subjectId + 1) * 100
        }.sortedBy { it.topic.id }
        
        Timber.d("Found ${subSubjectTopics.size} subSubject topics: ${subSubjectTopics.map { it.topic.name }}")
        
        // If no subSubject topics found, fallback to standard chapter structure
        if (subSubjectTopics.isEmpty()) {
            Timber.d("No subSubject topics found, falling back to standard chapter structure")
            
            // Check if we have topics based on historical periods - this is specific to History subject
            val periods = sortTopicsByHistoricalPeriod(topics)
            if (periods.isNotEmpty()) {
                Timber.d("Organized topics by ${periods.size} historical periods")
                return periods
            }
            
            // Find chapters directly (level 1 topics)
            val chapterIds = topics.filter { 
                it.topic.id >= subjectId * 1000 && 
                it.topic.id < (subjectId + 1) * 1000 && 
                it.topic.id % 1000 == 0L
            }.map { it.topic.id }.sorted()
            
            if (chapterIds.isEmpty()) {
                Timber.d("No standard chapters found either, using alternative approach")
                
                // Try alternative pattern for chapter IDs
                val alternativeChapterIds = topics.filter {
                    it.topic.id >= subjectId * 100 && 
                    it.topic.id < (subjectId + 1) * 1000 && 
                    it.topic.id % 100 == 1L
                }.map { it.topic.id }.sorted()
                
                if (alternativeChapterIds.isEmpty()) {
                    Timber.d("No chapters found with any pattern, grouping by topic name")
                    
                    // Group by topic name patterns as last resort
                    val groups = topics.groupBy { topic ->
                        when {
                            topic.topic.name.contains("Ancient", ignoreCase = true) -> "Ancient History"
                            topic.topic.name.contains("Medieval", ignoreCase = true) -> "Medieval History"
                            topic.topic.name.contains("Modern", ignoreCase = true) -> "Modern History"
                            topic.topic.name.contains("World", ignoreCase = true) -> "World History"
                            topic.topic.name.contains("Art", ignoreCase = true) -> "Art & Culture"
                            else -> "General History"
                        }
                    }
                    
                    return groups.map { (groupName, groupTopics) ->
                        SectionData(
                            title = groupName,
                            topics = groupTopics.map { topicWithProgress ->
                                createTopicData(topicWithProgress)
                            }
                        )
                    }
                }
                
                // Use alternative chapter IDs
                return alternativeChapterIds.mapNotNull { chapterId ->
                    val chapterTopic = topics.find { it.topic.id == chapterId } ?: return@mapNotNull null
                    
                    SectionData(
                        title = chapterTopic.topic.name,
                        topics = topics.filter {
                            it.topic.id != chapterId && it.topic.id.toString().startsWith(chapterId.toString().substring(0, 3))
                        }.sortedBy { it.topic.id }.map { topicWithProgress ->
                            createTopicData(topicWithProgress)
                        }
                    )
                }
            }
            
            // Use standard chapter IDs
            return chapterIds.mapNotNull { chapterId ->
                val chapterTopic = topics.find { it.topic.id == chapterId } ?: return@mapNotNull null
                
                SectionData(
                    title = chapterTopic.topic.name,
                    topics = topics.filter {
                        it.topic.id > chapterId && it.topic.id < chapterId + 100 && it.topic.id != chapterId
                    }.sortedBy { it.topic.id }.map { topicWithProgress ->
                        createTopicData(topicWithProgress)
                    }
                )
            }
        }

        // For each subSubject, create a section
        return subSubjectTopics.map { subSubjectTopic ->
            val subSubjectId = subSubjectTopic.topic.id
            
            // Find all chapters (level 2) for this subSubject
            val chaptersForSubSubject = topics.filter { topic ->
                val id = topic.topic.id
                id > subSubjectId && 
                id < subSubjectId + 1000 &&
                topic.topic.id != subSubjectId &&
                // This ensures we only get direct children (chapters)
                id % 1000 == 0L
            }.sortedBy { it.topic.id }
            
            Timber.d("Found ${chaptersForSubSubject.size} chapters for ${subSubjectTopic.topic.name}")

            // Create section data for this subSubject
            SectionData(
                title = subSubjectTopic.topic.name,
                topics = chaptersForSubSubject.map { chapterTopic ->
                    val chapterId = chapterTopic.topic.id
                    
                    // Find all topics (level 3) for this chapter
                    val topicsForChapter = topics.filter { topic ->
                        val id = topic.topic.id
                        id > chapterId && 
                        id < chapterId + 100 &&
                        topic.topic.id != chapterId
                    }.sortedBy { it.topic.id }
                    
                    // Map topics to TopicData objects using createTopicData function where applicable
                    topicsForChapter.map { topicWithProgress ->
                        val topicId = topicWithProgress.topic.id
                        val subtopicsForTopic = topics.filter { subtopic ->
                            val subtopicId = subtopic.topic.id
                            val expectedPattern = (subtopicId > SyllabusIDUtil.generateSubtopicId(topicId, 0) && 
                                                 subtopicId < SyllabusIDUtil.generateSubtopicId(topicId, 10) && 
                                                 subtopic.topic.id != topicId)
                            expectedPattern
                        }.sortedBy { it.topic.id }
                        .map { it.topic.name }
                        
                        createTopicData(
                            topicWithProgress,
                            subtopicsForTopic
                        )
                    }.let { topicDatas ->
                        if (topicDatas.isEmpty()) {
                            TopicData(
                                title = chapterTopic.topic.name,
                                subtopics = emptyList(),
                                topicId = chapterId
                            )
                        } else {
                            topicDatas[0]
                        }
                    }
                }
            )
        }
    }
    
    /**
    * Helper method to organize history topics by historical periods
    * This is specific to History subject and handles topics without proper hierarchical IDs
    */
    private fun sortTopicsByHistoricalPeriod(topics: List<TopicWithProgress>): List<SectionData> {
        // Define historical periods with their keywords for matching
        val periods = listOf(
            "Ancient History" to listOf("ancient", "indus", "vedic", "maurya", "gupta", "harappa", "bronze age", "iron age", "chalcolithic"),
            "Medieval History" to listOf("medieval", "sultanate", "delhi", "mughal", "vijayanagara", "maratha", "chola", "pallava"),
            "Modern History" to listOf("modern", "british", "colonial", "freedom", "struggle", "independence", "nationalist", "1857"),
            "World History" to listOf("world", "war", "revolution", "industrial", "europe", "america", "asia"),
            "Art & Culture" to listOf("art", "culture", "architecture", "painting", "sculpture", "music", "dance", "heritage")
        )
        
        // Sections we'll build
        val sections = mutableListOf<SectionData>()
        
        // Keep track of topics we've assigned to sections
        val assignedTopicIds = mutableSetOf<Long>()
        
        // For each period, find matching topics
        for ((periodName, keywords) in periods) {
            // Filter topics containing any of the period's keywords
            val topicsForPeriod = topics.filter { topic ->
                if (topic.topic.id in assignedTopicIds) return@filter false
                
                val name = topic.topic.name.lowercase()
                val description = topic.topic.description?.lowercase() ?: ""
                
                keywords.any { keyword ->
                    name.contains(keyword) || description.contains(keyword)
                }
            }
            
            if (topicsForPeriod.isNotEmpty()) {
                // Add these topics to the assigned set
                assignedTopicIds.addAll(topicsForPeriod.map { it.topic.id })
                
                // Create a section for this period
                sections.add(
                    SectionData(
                        title = periodName,
                        topics = topicsForPeriod.map { topicWithProgress ->
                            createTopicData(topicWithProgress)
                        }
                    )
                )
            }
        }
        
        // Check for unassigned topics
        val unassignedTopics = topics.filter { it.topic.id !in assignedTopicIds }
        if (unassignedTopics.isNotEmpty()) {
            sections.add(
                SectionData(
                    title = "Other Topics",
                    topics = unassignedTopics.map { topicWithProgress ->
                        createTopicData(topicWithProgress)
                    }
                )
            )
        }
        
        return sections
    }

    private fun buildPsychologyTopics(
        topics: List<TopicWithProgress>,
        subjectId: Long
    ): List<SectionData> {
        Timber.d("Building Psychology Paper sections with ${topics.size} topics")

        // Common Psychology chapter names to identify top-level chapters
        val chapterNames = setOf(
            "introduction", "methods", "research", "development", "sensation",
            "attention", "perception", "learning", "memory", "thinking",
            "cognition", "intelligence", "personality", "attitude", "applications"
        )

        // Find all chapter-level topics based on name or level
        val chapterTopics = topics.filter { topic ->
            // Use multiple approaches to identify chapters
            (topic.topic.level == 2 && topic.topic.parentId == subjectId) || // Direct chapter by level
                    chapterNames.any { name -> topic.topic.name.lowercase().contains(name) }
        }.distinctBy { it.topic.id }.sortedBy { it.topic.id }

        Timber.d("Found ${chapterTopics.size} chapter topics: ${chapterTopics.map { it.topic.name }}")

        // For each chapter, create a section
        return chapterTopics.map { chapterTopic ->
            val chapterId = chapterTopic.topic.id

            // Find topics that belong to this chapter
            val topicsForChapter = topics.filter { topic ->
                topic.topic.id != chapterId && (
                        topic.topic.parentId == chapterId ||
                                (topic.topic.id > chapterId && topic.topic.id < chapterId + 100)
                        )
            }.distinctBy { it.topic.id }.sortedBy { it.topic.id }

            Timber.d("Found ${topicsForChapter.size} topics for chapter '${chapterTopic.topic.name}'")

            SectionData(
                title = chapterTopic.topic.name,
                topics = topicsForChapter.map { topicWithProgress ->
                    // For each topic, find its subtopics
                    val subtopics = topics.filter { subtopic ->
                        subtopic.topic.parentId == topicWithProgress.topic.id ||
                                (subtopic.topic.id > topicWithProgress.topic.id &&
                                        subtopic.topic.id < topicWithProgress.topic.id + 10)
                    }.map { it.topic.name }

                    createTopicData(topicWithProgress, subtopics)
                }
            )
        }
    }

    /**
     * Special handling for GS Papers (Paper I-IV and Essay)
     * This solves the issue of showing chapters inside chapters
     */
    private fun buildGSPaperTopics(
        topics: List<TopicWithProgress>,
        subjectId: Long
    ): List<SectionData> {
        Timber.d("Building GS Paper sections with ${topics.size} topics for subject $subjectId")

        // CRITICAL FIX: First filter the topics to include only those for the selected subject ID
        val subjectTopics = topics.filter { it.topic.subjectId == subjectId }
        Timber.d("Filtered to ${subjectTopics.size} topics for subject ID $subjectId")

        // Find all top-level chapters for this specific subject
        val chapterTopics = subjectTopics.filter { topic ->
            // Look for level 1 topics with no parent ID
            topic.topic.level == 1 && topic.topic.parentId == null
        }.distinctBy { it.topic.id }.sortedBy { it.topic.id }

        Timber.d("Found ${chapterTopics.size} chapter topics for GS Paper")

        if (chapterTopics.isEmpty()) {
            // Fallback if no chapters found: group by topic name patterns
            Timber.d("No chapters found with standard patterns, using name-based grouping")

            // Group topics by common theme words in their names
            val commonThemes = mapOf(
                "Indian Culture" to listOf("culture", "art", "heritage", "literature"),
                "Indian History" to listOf("history", "historical", "freedom", "colonial"),
                "Geography" to listOf("geography", "physical", "climate", "ocean"),
                "Society" to listOf("society", "social", "community", "population"),
                "Governance" to listOf("governance", "constitution", "rights", "policy"),
                "Economy" to listOf("economy", "economic", "finance", "market"),
                "Technology" to listOf("technology", "tech", "science", "scientific"),
                "Environment" to listOf("environment", "ecology", "biodiversity", "conservation"),
                "Security" to listOf("security", "defense", "terrorism", "conflict"),
                "Ethics" to listOf("ethics", "moral", "values", "integrity")
            )

            val groupedTopics = mutableMapOf<String, MutableList<TopicWithProgress>>()
            val assignedTopics = mutableSetOf<Long>()

            // First pass: assign topics to theme groups
            subjectTopics.forEach { topic ->
                if (topic.topic.id in assignedTopics) return@forEach

                val name = topic.topic.name.lowercase()
                for ((theme, keywords) in commonThemes) {
                    if (keywords.any { name.contains(it) }) {
                        groupedTopics.getOrPut(theme) { mutableListOf() }.add(topic)
                        assignedTopics.add(topic.topic.id)
                        break
                    }
                }
            }

            // Second pass: assign remaining topics to "Other Topics"
            val unassignedTopics = subjectTopics.filter { it.topic.id !in assignedTopics }
            if (unassignedTopics.isNotEmpty()) {
                groupedTopics["Other Topics"] = unassignedTopics.toMutableList()
            }

            // Create sections from the grouped topics
            return groupedTopics.map { (theme, themeTopics) ->
                SectionData(
                    title = theme,
                    topics = themeTopics.map { topicWithProgress ->
                        createTopicData(topicWithProgress)
                    }
                )
            }
        }

        // For each identified chapter, create a section
        return chapterTopics.map { chapterTopic ->
            val chapterId = chapterTopic.topic.id

            // Find topics that belong to this chapter - use parentId relationship primarily
            val topicsForChapter = subjectTopics.filter { topic ->
                topic.topic.id != chapterId &&
                        topic.topic.parentId == chapterId
            }.distinctBy { it.topic.id }.sortedBy { it.topic.id }

            Timber.d("Found ${topicsForChapter.size} topics for chapter '${chapterTopic.topic.name}'")

            SectionData(
                title = chapterTopic.topic.name,
                topics = topicsForChapter.map { topicWithProgress ->
                    // For each topic, find its subtopics - use parentId relationship to ensure correct hierarchy
                    val subtopics = subjectTopics.filter { subtopic ->
                        subtopic.topic.id != topicWithProgress.topic.id &&
                                subtopic.topic.parentId == topicWithProgress.topic.id
                    }.map { it.topic.name }

                    // Log what we're doing for debugging
                    if (subtopics.isNotEmpty()) {
                        Timber.d("Topic ${topicWithProgress.topic.name} has ${subtopics.size} subtopics: ${subtopics.joinToString()}")
                    } else {
                        Timber.d("Topic ${topicWithProgress.topic.name} has no specific subtopics")
                    }

                    // Create topic data with proper subtopics
                    createTopicData(
                        topicWithProgress = topicWithProgress,
                        subtopicNames = if (subtopics.isNotEmpty()) {
                            subtopics
                        } else if (topicWithProgress.topic.description?.isNotEmpty() == true) {
                            listOf(topicWithProgress.topic.description)
                        } else {
                            listOf("No additional details available")
                        }
                    )
                }
            )
        }
    }
}