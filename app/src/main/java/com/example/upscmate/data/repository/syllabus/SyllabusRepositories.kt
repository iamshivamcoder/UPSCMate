package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow

interface TopicRepository {
    // Basic CRUD Operations
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>>
    suspend fun getTopicsBySubjectSync(subjectId: Long): List<TopicEntity>
    suspend fun getTopicById(topicId: Long): TopicEntity?
    suspend fun getTopicByName(name: String): TopicEntity?
    suspend fun getTopicBySubjectAndName(subjectId: Long, name: String): TopicEntity?
    suspend fun insertTopic(topic: TopicEntity): Long
    suspend fun insertTopics(topics: List<TopicEntity>)
    suspend fun insertTopicsSafely(topics: List<TopicEntity>)
    suspend fun updateTopic(topic: TopicEntity)
    suspend fun deleteTopic(topic: TopicEntity)
    suspend fun deleteAllTopics()

    // Subject integrity
    suspend fun ensureSubjectsInMainTable(missingSubjectId: Long)

    // Status and Progress
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus)
    suspend fun updateLastStudied(topicId: Long, timestamp: Long = System.currentTimeMillis())
    suspend fun incrementRevisionCount(topicId: Long)
    
    // Progress tracking methods
    suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float): Boolean
    suspend fun updateTopicMainsProgress(topicId: Long, progress: Float): Boolean
    suspend fun updateTopicBothProgress(topicId: Long, progress: Float): Boolean
    suspend fun updatePrelimsProgress(topicId: Long, progress: Float, timestamp: Long = System.currentTimeMillis()): Boolean
    suspend fun updateMainsProgress(topicId: Long, progress: Float, timestamp: Long = System.currentTimeMillis()): Boolean
    suspend fun updateBothProgress(topicId: Long, progress: Float, timestamp: Long = System.currentTimeMillis()): Boolean

    // Comprehensive progress updates
    suspend fun updateTopicProgress(
        topicId: Long,
        preparationType: PreparationType,
        progress: Float
    ): Boolean

    suspend fun updateTopicProgressByName(
        topicName: String,
        subjectId: Long? = null,
        progress: Float
    ): Boolean

    // Topic queries
    fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>>
    fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>>
    fun getStudiedTopics(subjectId: Long, minProgress: Float = 0f): Flow<List<TopicEntity>>
    
    // Legacy methods - only return topics that have been studied
    fun getStudiedTopicsByPreparationType(subjectId: Long, preparationType: PreparationType): Flow<List<TopicEntity>>
    fun getStudiedTopicsByPreparationType(preparationType: PreparationType): Flow<List<TopicEntity>>
    
    // NEW: Get ALL topics by preparation type (not filtered by study status)
    fun getPrelimsTopics(): Flow<List<TopicEntity>>
    fun getMainsTopics(): Flow<List<TopicEntity>>
    fun getOptionalTopics(): Flow<List<TopicEntity>>

    // Topic status changes
    suspend fun markTopicAsStudied(topicId: Long)
    suspend fun markTopicAsCompleted(topicId: Long)
    suspend fun setTopicCompleted(topicId: Long, completed: Boolean)
    suspend fun updateTopicFlag(topicId: Long, isFlagged: Boolean)

    // Statistics
    suspend fun getCompletedTopicsCount(subjectId: Long): Int

    // Hierarchical structure
    fun getChaptersBySubject(subjectId: Long): Flow<List<TopicEntity>>
    fun getTopicsByChapter(chapterId: Long): Flow<List<TopicEntity>>
    fun getSubtopicsByTopic(topicId: Long): Flow<List<TopicEntity>>
    fun getChildrenForParent(parentId: Long): Flow<List<TopicEntity>>
    suspend fun getChildCountForParent(parentId: Long): Int

    // Methods for paginated topic loading
    suspend fun getTopLevelTopicsBySubjectSync(subjectId: Long): List<TopicEntity>
    suspend fun getChildTopicsByParentIdSync(parentId: Long): List<TopicEntity>
    suspend fun getTopLevelTopicCountBySubject(subjectId: Long): Int

    // New method to ensure subjects exist in the main table
    suspend fun ensureSubjectsInMainTable()

    suspend fun getTotalTopicsCount(): Int
    suspend fun getTotalCompletedTopicsCount(): Int
}


interface SubjectRepository {
    // Basic CRUD Operations
    fun getAllSubjects(): Flow<List<SubjectEntity>>
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?
    suspend fun getSubjectByName(name: String): SubjectEntity?
    suspend fun insertSubject(subject: SubjectEntity): Long
    suspend fun insertSubjects(subjects: List<SubjectEntity>)
    suspend fun updateSubject(subject: SubjectEntity)
    suspend fun deleteSubject(subject: SubjectEntity)
    suspend fun deleteAllSubjects()
    
    // Relationship Queries
    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics>
    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>>
    
    // Progress Tracking
    suspend fun updateSubjectProgress(subjectId: Long)
    suspend fun getSubjectProgress(subjectId: Long): Float
    
    // Syllabus Management
    suspend fun populateUPSCSyllabus(): Int
    suspend fun populateMainsSyllabus()
    suspend fun populateOptionalSyllabus()
    suspend fun populateMainsGSISyllabus(): Int // Changed from Unit to Int
    /**
    * Ensures that all required optional subjects exist in the database
    * This is a safeguard method to prevent NullPointerExceptions
    */
    suspend fun ensureOptionalSubjectsExist()
    
    /**
    * Ensures that all required mains subjects exist in the database
    * This is a safeguard method to prevent NullPointerExceptions
    */
    suspend fun ensureMainsSubjectsExist()
    
    /**
    * Loads syllabus content from JSON files and stores it in the database
    * @param fileName Name of the JSON file to load
    * @return Number of subjects loaded
    */
    suspend fun loadSyllabusFromJson(fileName: String): Int
    
    /**
    * Updates existing syllabus with content from JSON
    * @param fileName Name of the JSON file to update from
    * @return Number of entities updated
    */
    suspend fun updateSyllabusFromJson(fileName: String): Int
}
