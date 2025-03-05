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
                    importance = 3
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "Modern Indian History",
                    description = "Modern Indian history from middle of 18th century; Freedom Struggle and its various stages",
                    importance = 3
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "World History",
                    description = "World Wars, Industrial Revolution, Colonialism and Decolonization",
                    importance = 3
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "Physical Geography",
                    description = "Salient features of world's physical geography and distribution of resources",
                    importance = 3
                ),
                TopicEntity(
                    subjectId = subjectId,
                    name = "Indian Geography",
                    description = "Physical features of India, climate, resources and economic activities",
                    importance = 3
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
                    topicDao.insertTopic(topic)
                    android.util.Log.d("SyllabusRepository", "Created topic ${topic.name}")
                } else {
                    android.util.Log.d("SyllabusRepository", "Topic ${topic.name} already exists")
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusRepository", "Error creating topic ${topic.name}: ${e.message}")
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

    suspend fun populateUPSCSyllabus() {
        try {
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

            subjects.forEach { subject ->
                try {
                    val existingSubject = subjectDao.getSubjectByName(subject.name)
                    if (existingSubject == null) {
                        val id = subjectDao.insertSubject(subject)
                        android.util.Log.d("SyllabusRepository", "Created subject ${subject.name} with id $id")
                        
                        // Add topics based on subject
                        when(subject.name) {
                            "General Studies Paper I" -> createGSIPaperTopics(id)
                            "General Studies Paper II" -> createGSIIPaperTopics(id)
                            "General Studies Paper III" -> createGSIIIPaperTopics(id)
                            "General Studies Paper IV" -> createGSIVPaperTopics(id)
                        }
                    } else {
                        android.util.Log.d("SyllabusRepository", "Subject ${subject.name} already exists")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SyllabusRepository", "Error creating subject ${subject.name}: ${e.message}")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error populating syllabus: ${e.message}")
            throw e
        }
    }

    private suspend fun createGSIPaperTopics(subjectId: Long) {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Art and Culture",
                description = "Art Forms, Dance, Music, Architecture, Literature",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Modern Indian History",
                description = "British Colonial Period, Reform Movements, Freedom Struggle",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "World History",
                description = "World Wars, Industrial Revolution, Colonialism",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Geography",
                description = "Physical Features, Climate, Resources, Economic Geography",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "World Geography",
                description = "Physical Geography, Climate, Resources Distribution",
                importance = 3
            )
        )
        insertTopicsSafely(topics)
    }

    private suspend fun createGSIIPaperTopics(subjectId: Long) {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Constitution",
                description = "Constitution Making, Features, Amendments",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Polity",
                description = "Executive, Legislature, Judiciary, Federal Structure",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Governance",
                description = "Administration, Policies, Welfare Schemes",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "International Relations",
                description = "Foreign Policy, International Organizations",
                importance = 3
            )
        )
        insertTopicsSafely(topics)
    }

    private suspend fun createGSIIIPaperTopics(subjectId: Long) {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Indian Economy",
                description = "Economic Development, Policies, Banking",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Agriculture",
                description = "Agricultural Issues, Food Security, Subsidies",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Science & Technology",
                description = "Developments in Science & Technology",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Environment & Ecology",
                description = "Biodiversity, Climate Change, Pollution",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Internal Security",
                description = "Security Challenges, Organizations, Cybersecurity",
                importance = 3
            )
        )
        insertTopicsSafely(topics)
    }

    private suspend fun createGSIVPaperTopics(subjectId: Long) {
        val topics = listOf(
            TopicEntity(
                subjectId = subjectId,
                name = "Ethics and Human Interface",
                description = "Essence, Determinants, Consequences",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Attitude",
                description = "Content, Structure, Function, Influence",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Emotional Intelligence",
                description = "Concepts, Utilities, Application",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Civil Service Values",
                description = "Integrity, Objectivity, Dedication to Public Service",
                importance = 3
            ),
            TopicEntity(
                subjectId = subjectId,
                name = "Case Studies",
                description = "Ethical Issues in Civil Services",
                importance = 3
            )
        )
        insertTopicsSafely(topics)
    }
}