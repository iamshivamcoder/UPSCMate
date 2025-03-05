package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyllabusRepository @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao
) {
    // Subject Operations
    fun getAllSubjects(): Flow<List<SubjectEntity>> =
        subjectDao.getAllSubjects()

    suspend fun getSubjectById(subjectId: Long): SubjectEntity? =
        subjectDao.getSubjectById(subjectId)

    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics> =
        subjectDao.getSubjectWithTopics(subjectId)

    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>> =
        subjectDao.getAllSubjectsWithTopics()

    suspend fun addSubject(subject: SubjectEntity): Long =
        subjectDao.insertSubject(subject)

    suspend fun updateSubject(subject: SubjectEntity) =
        subjectDao.updateSubject(subject)

    suspend fun deleteSubject(subject: SubjectEntity) =
        subjectDao.deleteSubject(subject)

    // Topic Operations
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsBySubject(subjectId)

    suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)

    fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>> =
        topicDao.getTopicsByStatus(subjectId, status)

    fun getInProgressTopics(limit: Int = 10): Flow<List<TopicEntity>> =
        topicDao.getInProgressTopics(limit)

    suspend fun addTopic(topic: TopicEntity): Long =
        topicDao.insertTopic(topic)

    suspend fun updateTopic(topic: TopicEntity) =
        topicDao.updateTopic(topic)

    suspend fun deleteTopic(topic: TopicEntity) =
        topicDao.deleteTopic(topic)

    suspend fun markTopicAsStudied(topicId: Long) =
        topicDao.markTopicAsStudied(topicId)

    suspend fun markTopicAsCompleted(topicId: Long) =
        topicDao.markTopicAsCompleted(topicId)

    /**
     * Updates topic progress with preparation type tracking
     */
    suspend fun updateTopicProgress(
        topicId: Long,
        preparationType: PreparationType,
        progress: Float
    ): Boolean {
        android.util.Log.d(
            "SyllabusRepository", 
            "Updating topic $topicId for $preparationType to $progress"
        )
        
        try {
            val topic = topicDao.getTopicById(topicId) ?: return false
            
            // Update progress based on preparation type
            when (preparationType) {
                PreparationType.PRELIMS -> 
                    topicDao.updatePrelimsProgress(topicId, progress)
                PreparationType.MAINS -> 
                    topicDao.updateMainsProgress(topicId, progress)
                PreparationType.BOTH -> 
                    topicDao.updateBothProgress(topicId, progress)
            }
            
            // Update overall status if both types are complete
            if (topic.prelimsProgress >= 1f && topic.mainsProgress >= 1f) {
                topicDao.updateTopicStatus(topicId, TopicStatus.COMPLETED)
            } else if (topic.prelimsProgress > 0f || topic.mainsProgress > 0f) {
                topicDao.updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
            }
            
            updateSubjectProgress(topic.subjectId)
            return true
            
        } catch (e: Exception) {
            android.util.Log.e(
                "SyllabusRepository",
                "Error updating topic progress: ${e.message}",
                e
            )
            return false
        }
    }

    /**
     * Updates the progress of a topic identified by name.
     */
    suspend fun updateTopicProgressByName(
        topicName: String, 
        subjectId: Long? = null, 
        progress: Float
    ): Boolean {
        android.util.Log.d("SyllabusRepository", "Looking up topic by name: '$topicName'")
        
        try {
            val topic = if (subjectId != null) {
                topicDao.getTopicBySubjectAndName(subjectId, topicName)
            } else {
                topicDao.getTopicByName(topicName)
            }
            
            return if (topic != null) {
                updateTopicProgress(topic.id, PreparationType.BOTH, progress)
            } else {
                android.util.Log.e("SyllabusRepository", "No topic found with name '$topicName'")
                false
            }
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error looking up topic by name: ${e.message}")
            return false
        }
    }

    /**
     * Get topics filtered by preparation type
     */
    fun getTopicsByPreparationType(
        subjectId: Long,
        preparationType: PreparationType
    ): Flow<List<TopicEntity>> =
        topicDao.getTopicsByPreparationType(subjectId, preparationType)

    /**
     * Get all topics that have been studied (any progress)
     */
    fun getStudiedTopics(
        subjectId: Long,
        minProgress: Float = 0f
    ): Flow<List<TopicEntity>> =
        topicDao.getStudiedTopics(subjectId, minProgress)

    private suspend fun updateSubjectProgress(subjectId: Long) {
        subjectDao.updateCompletedTopicsCount(subjectId)
        subjectDao.updateTotalTopicsCount(subjectId)
    }
    
    suspend fun populateMainsGSISyllabus() {
        try {
            // Check if subject already exists
            val existingSubject = subjectDao.getSubjectById(10L)
            if (existingSubject != null) {
                android.util.Log.d("SyllabusRepository", "Subject GS Paper I already exists")
                return
            }

            // GS Paper I Subject
            val gs1Subject = SubjectEntity(
                subjectId = 10L,
                name = "General Studies Paper I",
                description = "Indian Heritage & Culture, History and Geography",
                iconUrl = null,
                orderIndex = 1
            )
            
            val subjectId = subjectDao.insertSubject(gs1Subject)
            android.util.Log.d("SyllabusRepository", "Created GS Paper I with ID: $subjectId")

            // Official UPSC GS-I Topics
            val topics = listOf(
                TopicEntity(
                    subjectId = subjectId,
                    name = "Indian Heritage and Culture",
                    description = "Salient aspects of Art Forms, Literature and Architecture from ancient to modern times; Cultural Heritage - Visual and Performing Arts",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "Modern Indian History",
                    description = "Modern Indian history from middle of 18th century; Freedom Struggle and its various stages",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "World History",
                    description = "World Wars, Industrial Revolution, Colonialism and Decolonization",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "Physical Geography",
                    description = "Salient features of world's physical geography and distribution of resources",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "Indian Geography",
                    description = "Physical features of India, climate, resources and economic activities",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            
            insertTopicsSafely(topics)
            
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error populating GS Paper I syllabus: ${e.message}")
            throw e
        }
    }

    private suspend fun insertTopicsSafely(topics: List<TopicEntity>) {
        topics.forEach { topic ->
            try {
                val existingTopic = topicDao.getTopicBySubjectAndName(topic.subjectId, topic.name)
                if (existingTopic == null) {
                    android.util.Log.d("SyllabusRepository", "Attempting to insert topic ${topic.name}")
                    topicDao.insertTopic(topic)
                    android.util.Log.d("SyllabusRepository", "Created topic ${topic.name}")
                } else {
                    android.util.Log.d("SyllabusRepository", "Topic ${topic.name} already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusRepository", "Error creating topic ${topic.name}: ${e.message}", e)
                // Print topic details for debugging
                android.util.Log.e("SyllabusRepository", "Topic details: subjectId=${topic.subjectId}, " +
                    "name=${topic.name}, revisionCount=${topic.revisionCount}, " +
                    "prelimsProgress=${topic.prelimsProgress}, mainsProgress=${topic.mainsProgress}")
            }
        }
    }

    suspend fun updateTopicProgress(topicId: Long, progress: Float): Boolean {
        return try {
            val topic = topicDao.getTopicById(topicId)
            
            if (topic != null) {
                when {
                    progress >= 1f -> topicDao.markTopicAsCompleted(topicId)
                    progress > 0f -> {
                        topicDao.markTopicAsStudied(topicId)
                        topicDao.updateTopicBothProgress(topicId, progress)
                    }
                    else -> topicDao.updateTopicBothProgress(topicId, progress)
                }
                
                updateSubjectProgress(topic.subjectId)
                true
            } else {
                android.util.Log.e("SyllabusRepository", "Topic with ID $topicId not found")
                false
            }
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error updating topic progress: ${e.message}")
            false
        }
    }

    suspend fun populateUPSCSyllabus(): Int {
        try {
            var createdSubjectsCount = 0
            val subjects = listOf(
                SubjectEntity(
                    name = "General Studies Paper I",
                    description = "Indian Heritage & Culture, History and Geography",
                    iconUrl = null,
                    orderIndex = 1
                ),
                SubjectEntity(
                    name = "General Studies Paper II",
                    description = "Governance, Constitution & Polity",
                    iconUrl = null,
                    orderIndex = 2
                ),
                SubjectEntity(
                    name = "General Studies Paper III",
                    description = "Economy & Science",
                    iconUrl = null,
                    orderIndex = 3
                ),
                SubjectEntity(
                    name = "General Studies Paper IV",
                    description = "Ethics & Aptitude",
                    iconUrl = null,
                    orderIndex = 4
                )
            )

            val results = mutableMapOf<String, Boolean>()
            
            for (subject in subjects) {
                try {
                    val existingSubject = subjectDao.getSubjectByName(subject.name)
                    if (existingSubject == null) {
                        val id = subjectDao.insertSubject(subject)
                        android.util.Log.d("SyllabusRepository", "Created subject ${subject.name} with id $id")
                        createdSubjectsCount++
                        
                        // Add topics based on subject
                        val topicsAdded = when(subject.name) {
                            "General Studies Paper I" -> createGSIPaperTopics(id)
                            "General Studies Paper II" -> createGSIIPaperTopics(id)
                            "General Studies Paper III" -> createGSIIIPaperTopics(id)
                            "General Studies Paper IV" -> createGSIVPaperTopics(id)
                            else -> 0
                        }
                        
                        results[subject.name] = topicsAdded > 0
                        android.util.Log.d("SyllabusRepository", "Added $topicsAdded topics to ${subject.name}")
                        
                        // Update subject with topic count
                        val updatedSubject = existingSubject ?: subjectDao.getSubjectById(id)
                        if (updatedSubject != null) {
                            updateSubjectProgress(updatedSubject.subjectId)
                        }
                    } else {
                        android.util.Log.d("SyllabusRepository", "Subject ${subject.name} already exists with ID: ${existingSubject.subjectId}")
                        
                        // Check if this subject has any topics
                        val topics = try {
                            topicDao.getTopicsBySubjectSync(existingSubject.subjectId)
                        } catch (e: Exception) {
                            android.util.Log.e("SyllabusRepository", "Error getting topics for subject ${subject.name}: ${e.message}", e)
                            emptyList()
                        }
                        android.util.Log.d("SyllabusRepository", "Subject ${subject.name} has ${topics.size} topics")
                        if (topics.isEmpty()) {
                            // Subject exists but has no topics, create topics
                            android.util.Log.d("SyllabusRepository", "Subject ${subject.name} exists but has no topics. Creating topics...")
                            
                            val topicsAdded = when(subject.name) {
                                "General Studies Paper I" -> createGSIPaperTopics(existingSubject.subjectId)
                                "General Studies Paper II" -> createGSIIPaperTopics(existingSubject.subjectId)
                                "General Studies Paper III" -> createGSIIIPaperTopics(existingSubject.subjectId)
                                "General Studies Paper IV" -> createGSIVPaperTopics(existingSubject.subjectId)
                                else -> 0
                            }
                            
                            results[subject.name] = topicsAdded > 0
                            android.util.Log.d("SyllabusRepository", "Added $topicsAdded topics to existing subject ${subject.name}")
                            
                            // Update subject with topic count
                            updateSubjectProgress(existingSubject.subjectId)
                        } else {
                            android.util.Log.d("SyllabusRepository", "Subject ${subject.name} already has ${topics.size} topics")
                            results[subject.name] = true
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SyllabusRepository", "Error creating subject ${subject.name}: ${e.message}")
                    results[subject.name] = false
                }
            }
            
            // Log detailed results
            android.util.Log.d("SyllabusRepository", "Syllabus population results: $results")
            
            return createdSubjectsCount
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error populating syllabus: ${e.message}", e)
            android.util.Log.e("SyllabusRepository", "Stack trace: ${e.stackTraceToString()}")
            throw e
        }
    }

    private suspend fun createGSIPaperTopics(subjectId: Long): Int {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Art and Culture",
                description = "Art Forms, Dance, Music, Architecture, Literature",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Modern Indian History",
                description = "British Colonial Period, Reform Movements, Freedom Struggle",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "World History",
                description = "World Wars, Industrial Revolution, Colonialism",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Geography",
                description = "Physical Features, Climate, Resources, Economic Geography",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "World Geography",
                description = "Physical Geography, Climate, Resources Distribution",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        var count = 0
        // First log how many topics we're trying to insert
        android.util.Log.d("SyllabusRepository", "About to insert ${topics.size} topics for GS Paper I")
        topics.forEach { topic ->
            try {
                val existingTopic = topicDao.getTopicBySubjectAndName(topic.subjectId, topic.name)
                if (existingTopic == null) {
                    android.util.Log.d("SyllabusRepository", "Attempting to insert topic ${topic.name}")
                    topicDao.insertTopic(topic)
                    android.util.Log.d("SyllabusRepository", "Created topic ${topic.name}")
                    count++
                } else {
                    android.util.Log.d("SyllabusRepository", "Topic ${topic.name} already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusRepository", "Error creating topic ${topic.name}: ${e.message}")
            }
        }
        android.util.Log.d("SyllabusRepository", "Successfully inserted $count topics for GS Paper I")
        return count
    }

    private suspend fun createGSIIPaperTopics(subjectId: Long): Int {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Constitution",
                description = "Constitution Making, Features, Amendments",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Polity",
                description = "Executive, Legislature, Judiciary, Federal Structure",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Governance",
                description = "Administration, Policies, Welfare Schemes",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "International Relations",
                description = "Foreign Policy, International Organizations",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        var count = 0
        topics.forEach { topic ->
            try {
                val existingTopic = topicDao.getTopicBySubjectAndName(topic.subjectId, topic.name)
                if (existingTopic == null) {
                    topicDao.insertTopic(topic)
                    android.util.Log.d("SyllabusRepository", "Created topic ${topic.name}")
                    count++
                } else {
                    android.util.Log.d("SyllabusRepository", "Topic ${topic.name} already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusRepository", "Error creating topic ${topic.name}: ${e.message}")
            }
        }
        return count
    }

    private suspend fun createGSIIIPaperTopics(subjectId: Long): Int {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Economy",
                description = "Economic Development, Policies, Banking",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Agriculture",
                description = "Agricultural Issues, Food Security, Subsidies",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Science & Technology",
                description = "Developments in Science & Technology",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Environment & Ecology",
                description = "Biodiversity, Climate Change, Pollution",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Internal Security",
                description = "Security Challenges, Organizations, Cybersecurity",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        var count = 0
        topics.forEach { topic ->
            try {
                val existingTopic = topicDao.getTopicBySubjectAndName(topic.subjectId, topic.name)
                if (existingTopic == null) {
                    topicDao.insertTopic(topic)
                    android.util.Log.d("SyllabusRepository", "Created topic ${topic.name}")
                    count++
                } else {
                    android.util.Log.d("SyllabusRepository", "Topic ${topic.name} already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusRepository", "Error creating topic ${topic.name}: ${e.message}")
            }
        }
        return count
    }

    private suspend fun createGSIVPaperTopics(subjectId: Long): Int {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Ethics and Human Interface",
                description = "Essence, Determinants, Consequences",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Attitude",
                description = "Content, Structure, Function, Influence",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Emotional Intelligence",
                description = "Concepts, Utilities, Application",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Civil Service Values",
                description = "Integrity, Objectivity, Dedication to Public Service",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Case Studies",
                description = "Ethical Issues in Civil Services",
                importance = 3,
                status = TopicStatus.NOT_STARTED,
                revisionCount = 0,
                prelimsProgress = 0f,
                mainsProgress = 0f,
                prelimsRevisionCount = 0,
                mainsRevisionCount = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        var count = 0
        topics.forEach { topic ->
            try {
                val existingTopic = topicDao.getTopicBySubjectAndName(topic.subjectId, topic.name)
                if (existingTopic == null) {
                    topicDao.insertTopic(topic)
                    android.util.Log.d("SyllabusRepository", "Created topic ${topic.name}")
                    count++
                } else {
                    android.util.Log.d("SyllabusRepository", "Topic ${topic.name} already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusRepository", "Error creating topic ${topic.name}: ${e.message}")
            }
        }
        return count
    }

    suspend fun populateMainsSyllabus() {
        try {
            // Check if Mains subjects already exist
            val existingSubject = subjectDao.getSubjectByName("Mains Essay")
            if (existingSubject != null) {
                android.util.Log.d("SyllabusRepository", "Mains syllabus already exists")
                return
            }

            // Essay Paper
            val essaySubject = SubjectEntity(
                name = "Mains Essay",
                description = "Essay writing for UPSC Mains",
                iconUrl = null,
                orderIndex = 5
            )
            
            val essayId = subjectDao.insertSubject(essaySubject)
            android.util.Log.d("SyllabusRepository", "Created Essay Paper with ID: $essayId")

            // Essay Topics
            val essayTopics = listOf(
                TopicEntity(
                    subjectId = essayId,
                    name = "Philosophical Essays",
                    description = "Abstract topics related to ethics, philosophy, and human nature",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                ),
                TopicEntity(
                    subjectId = essayId,
                    name = "Contemporary Issues",
                    description = "Current affairs and modern challenges",
                    importance = 3,
                    revisionCount = 0,
                    prelimsProgress = 0f,
                    mainsProgress = 0f,
                    prelimsRevisionCount = 0,
                    mainsRevisionCount = 0,
                    status = TopicStatus.NOT_STARTED,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            
            insertTopicsSafely(essayTopics)
            
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error populating Mains syllabus: ${e.message}")
            throw e
        }
    }

    suspend fun populateOptionalSyllabus() {
        try {
            // Check if Optional subjects already exist
            val existingSubject = subjectDao.getSubjectByName("Public Administration Paper I")
            if (existingSubject != null) {
                android.util.Log.d("SyllabusRepository", "Optional syllabus already exists")
                return
            }

            // Public Administration Papers
            val optionalSubjects = listOf(
                SubjectEntity(
                    name = "Public Administration Paper I",
                    description = "Administrative Theory",
                    iconUrl = null,
                    orderIndex = 6
                ),
                SubjectEntity(
                    name = "Public Administration Paper II",
                    description = "Indian Administration",
                    iconUrl = null,
                    orderIndex = 7
                )
            )

            optionalSubjects.forEach { subject ->
                val subjectId = subjectDao.insertSubject(subject)
                android.util.Log.d("SyllabusRepository", "Created ${subject.name} with ID: $subjectId")

                val topics = when (subject.name) {
                    "Public Administration Paper I" -> listOf(
                        TopicEntity(
                            subjectId = subjectId,
                            name = "Introduction",
                            description = "Evolution of Public Administration, New Public Administration",
                            importance = 3,
                            revisionCount = 0,
                            prelimsProgress = 0f,
                            mainsProgress = 0f,
                            prelimsRevisionCount = 0,
                            mainsRevisionCount = 0,
                            status = TopicStatus.NOT_STARTED,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        ),
                        TopicEntity(
                            subjectId = subjectId,
                            name = "Administrative Thought",
                            description = "Scientific Management, Human Relations School",
                            importance = 3,
                            revisionCount = 0,
                            prelimsProgress = 0f,
                            mainsProgress = 0f,
                            prelimsRevisionCount = 0,
                            mainsRevisionCount = 0,
                            status = TopicStatus.NOT_STARTED,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    "Public Administration Paper II" -> listOf(
                        TopicEntity(
                            subjectId = subjectId,
                            name = "Evolution of Indian Administration",
                            description = "Ancient India to British Rule to Present Day",
                            importance = 3,
                            revisionCount = 0,
                            prelimsProgress = 0f,
                            mainsProgress = 0f,
                            prelimsRevisionCount = 0,
                            mainsRevisionCount = 0,
                            status = TopicStatus.NOT_STARTED,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        ),
                        TopicEntity(
                            subjectId = subjectId,
                            name = "Union Government",
                            description = "Central Administration, Union-State Relations",
                            importance = 3,
                            revisionCount = 0,
                            prelimsProgress = 0f,
                            mainsProgress = 0f,
                            prelimsRevisionCount = 0,
                            mainsRevisionCount = 0,
                            status = TopicStatus.NOT_STARTED,
                            createdAt = System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    else -> emptyList()
                }

                insertTopicsSafely(topics)
            }
            
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error populating Optional syllabus: ${e.message}")
            throw e
        }
    }
}