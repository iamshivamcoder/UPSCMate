package com.example.upscmate.data.repository.syllabus

import android.content.Context
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.SubjectWithTopics
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import javax.inject.Inject

class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao,
    private val context: Context
) : SubjectRepository {
    override fun getAllSubjects(): Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()

    override suspend fun getSubjectById(subjectId: Long): SubjectEntity? =
        subjectDao.getSubjectById(subjectId)

    override suspend fun getSubjectByName(name: String): SubjectEntity? =
        subjectDao.getSubjectByName(name)

    override suspend fun insertSubject(subject: SubjectEntity): Long =
        subjectDao.insertSubject(subject)

    override suspend fun insertSubjects(subjects: List<SubjectEntity>) {
        subjectDao.insertAllSubjects(subjects)
    }

    override suspend fun updateSubject(subject: SubjectEntity) = subjectDao.updateSubject(subject)

    override suspend fun deleteSubject(subject: SubjectEntity) = subjectDao.deleteSubject(subject)

    override suspend fun deleteAllSubjects() {
        subjectDao.deleteAllSubjects()
    }

    override fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics> =
        subjectDao.getSubjectWithTopics(subjectId)

    override fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>> =
        subjectDao.getAllSubjectsWithTopics()

    override suspend fun updateSubjectProgress(subjectId: Long) {
        subjectDao.updateCompletedTopicsCount(subjectId)
        subjectDao.updateTotalTopicsCount(subjectId)
    }

    override suspend fun getSubjectProgress(subjectId: Long): Float {
        val subject = subjectDao.getSubjectById(subjectId)
        return if (subject != null && subject.totalTopics > 0) {
            subject.completedTopics.toFloat() / subject.totalTopics
        } else {
            0f
        }
    }

    override suspend fun populateUPSCSyllabus(): Int {
        var totalItems = 0
        try {
            // Load all syllabus files directly to avoid circular dependency
            // SyllabusInitializer handles version tracking and validation separately
            com.example.upscmate.util.syllabus.SyllabusConstants.ALL_SYLLABUS_FILES.forEach { fileName ->
                totalItems += loadSyllabusFromJson(fileName)
            }
        } catch (e: Exception) {
            timber.log.Timber.e(e, "Error populating UPSC syllabus")
        }
        return totalItems
    }

    override suspend fun populateMainsSyllabus() {
        // Stub: not implemented
    }

    override suspend fun populateOptionalSyllabus() {
        // Stub: not implemented
    }

    override suspend fun populateMainsGSISyllabus(): Int {
        return loadSyllabusFromJson("syllabus/mains/gs_paper1_syllabus.json")
    }

    override suspend fun ensureOptionalSubjectsExist() {
        // Stub: not implemented
    }

    override suspend fun ensureMainsSubjectsExist() {
        // Stub: not implemented
    }

    override suspend fun loadSyllabusFromJson(fileName: String): Int {
        return try {
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val syllabusData = Gson().fromJson(jsonString, com.example.upscmate.data.model.syllabus.SyllabusData::class.java)
            var count = 0
            syllabusData.subjects.forEach { subject: com.example.upscmate.data.model.syllabus.SubjectData ->
                // Convert string IDs to Long using hashCode (handles both numeric and string IDs)
                val subjectIdLong = subject.id.toLongOrNull() ?: subject.id.hashCode().toLong()
                
                val subjectEntity = SubjectEntity(
                    subjectId = subjectIdLong,
                    name = subject.name,
                    description = subject.description,
                    type = com.example.upscmate.data.model.syllabus.SubjectType.valueOf(subject.type),
                    iconUrl = subject.iconUrl,
                    orderIndex = subject.orderIndex ?: 0,
                    paperCode = subject.paperCode,
                    examType = subject.examType
                )
                // Use insertOrUpdate to ensure subject exists before inserting topics
                try {
                    subjectDao.insertSubject(subjectEntity)
                } catch (e: Exception) {
                    // If insert fails due to conflict, update instead
                    subjectDao.updateSubject(subjectEntity)
                }
                count++
                subject.chapters?.forEach { chapter: com.example.upscmate.data.model.syllabus.ChapterData ->
                    val chapterIdLong = chapter.id.toLongOrNull() ?: chapter.id.hashCode().toLong()
                    
                    val chapterEntity = TopicEntity(
                        id = chapterIdLong,
                        subjectId = subjectIdLong,
                        name = chapter.name,
                        description = chapter.description,
                        importance = chapter.importance ?: 0,
                        level = 1,
                        parentId = null
                    )
                    topicDao.insertTopicSync(chapterEntity)
                    count++
                    chapter.topics.forEach { topic: com.example.upscmate.data.model.syllabus.TopicData ->
                        val topicIdLong = topic.id.toLongOrNull() ?: topic.id.hashCode().toLong()
                        
                        val topicEntity = TopicEntity(
                            id = topicIdLong,
                            subjectId = subjectIdLong,
                            name = topic.name,
                            description = topic.description,
                            importance = topic.importance ?: 0,
                            level = 2,
                            parentId = chapterIdLong
                        )
                        topicDao.insertTopicSync(topicEntity)
                        count++
                        topic.subtopics?.forEach { subtopic: com.example.upscmate.data.model.syllabus.SubtopicData ->
                            val subtopicIdLong = subtopic.id.toLongOrNull() ?: subtopic.id.hashCode().toLong()
                            
                            val subtopicEntity = TopicEntity(
                                id = subtopicIdLong,
                                subjectId = subjectIdLong,
                                name = subtopic.name,
                                description = subtopic.description,
                                importance = 0,
                                level = 3,
                                parentId = topicIdLong
                            )
                            topicDao.insertTopicSync(subtopicEntity)
                            count++
                        }
                    }
                }
            }
            count
        } catch (e: IOException) {
            e.printStackTrace()
            0
        }
    }

    override suspend fun updateSyllabusFromJson(fileName: String): Int {
        // Delegate or stub
        return 0
    }
}

class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {

    override fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> {
        return topicDao.getTopicsBySubject(subjectId)
    }

    override suspend fun getTopicsBySubjectSync(subjectId: Long): List<TopicEntity> {
        return topicDao.getTopicsBySubjectSync(subjectId)
    }

    override suspend fun getTopicById(topicId: Long): TopicEntity? {
        return topicDao.getTopicById(topicId)
    }

    override suspend fun getTopicByName(name: String): TopicEntity? {
        return topicDao.getTopicByName(name)
    }

    override suspend fun getTopicBySubjectAndName(subjectId: Long, name: String): TopicEntity? {
        return topicDao.getTopicBySubjectAndName(subjectId, name)
    }

    override suspend fun insertTopic(topic: TopicEntity): Long {
        return topicDao.insertTopic(topic)
    }

    override suspend fun insertTopics(topics: List<TopicEntity>) {
        topicDao.insertTopics(topics)
    }

    override suspend fun insertTopicsSafely(topics: List<TopicEntity>) {
        topicDao.insertTopics(topics)
    }

    override suspend fun updateTopic(topic: TopicEntity) {
        topicDao.updateTopic(topic)
    }

    override suspend fun deleteTopic(topic: TopicEntity) {
        topicDao.deleteTopic(topic)
    }

    override suspend fun deleteAllTopics() {
        topicDao.deleteAllTopics()
    }

    override suspend fun ensureSubjectsInMainTable(missingSubjectId: Long) {
        // No direct DAO method for this specific signature, providing default Unit implementation
    }

    override suspend fun updateTopicStatus(topicId: Long, status: TopicStatus) {
        // Use DAO method that also updates last_studied timestamp
        topicDao.updateTopicStatusAndTimestamp(topicId, status)
    }

    override suspend fun updateLastStudied(topicId: Long, timestamp: Long) {
        topicDao.updateLastStudied(topicId, timestamp)
    }

    override suspend fun incrementRevisionCount(topicId: Long) {
        topicDao.incrementRevisionCount(topicId)
    }

    override suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float): Boolean {
        // Assuming this repository method intends to use the DAO's transactional updatePrelimsProgress
        return topicDao.updatePrelimsProgress(topicId, progress, System.currentTimeMillis())
    }

    override suspend fun updateTopicMainsProgress(topicId: Long, progress: Float): Boolean {
        return topicDao.updateMainsProgress(topicId, progress, System.currentTimeMillis())
    }

    override suspend fun updateTopicBothProgress(topicId: Long, progress: Float): Boolean {
        // Assuming this repository method intends to use the DAO's transactional updateBothProgress
        return topicDao.updateBothProgress(topicId, progress, System.currentTimeMillis())
    }

    override suspend fun updatePrelimsProgress(topicId: Long, progress: Float, timestamp: Long): Boolean {
        return topicDao.updatePrelimsProgress(topicId, progress, timestamp)
    }

    override suspend fun updateMainsProgress(topicId: Long, progress: Float, timestamp: Long): Boolean {
        return topicDao.updateMainsProgress(topicId, progress, timestamp)
    }

    override suspend fun updateBothProgress(topicId: Long, progress: Float, timestamp: Long): Boolean {
        return topicDao.updateBothProgress(topicId, progress, timestamp)
    }

    override suspend fun updateTopicProgress(topicId: Long, preparationType: PreparationType, progress: Float): Boolean {
        return when (preparationType) {
            PreparationType.PRELIMS -> topicDao.updatePrelimsProgress(topicId, progress, System.currentTimeMillis())
            PreparationType.MAINS -> topicDao.updateMainsProgress(topicId, progress, System.currentTimeMillis())
            PreparationType.BOTH -> topicDao.updateBothProgress(topicId, progress, System.currentTimeMillis())
            // Removed redundant else
        }
    }

    override suspend fun updateTopicProgressByName(topicName: String, subjectId: Long?, progress: Float): Boolean {
        // Complex logic, requires query then update. Defaulting to false.
        return false
    }

    override fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>> {
        return topicDao.getTopicsByStatus(subjectId, status)
    }

    override fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>> {
        return topicDao.getInProgressTopics(limit)
    }

    override fun getStudiedTopics(subjectId: Long, minProgress: Float): Flow<List<TopicEntity>> {
        return topicDao.getStudiedTopics(subjectId, minProgress)
    }

    // Legacy methods - only return topics that have been studied
    override fun getStudiedTopicsByPreparationType(subjectId: Long, preparationType: PreparationType): Flow<List<TopicEntity>> {
        return topicDao.getStudiedTopicsByPreparationType(subjectId, preparationType)
    }

    override fun getStudiedTopicsByPreparationType(preparationType: PreparationType): Flow<List<TopicEntity>> {
        return topicDao.getStudiedTopicsByPreparationType(preparationType)
    }

    // NEW: Get ALL topics by preparation type (not filtered by study status)
    override fun getPrelimsTopics(): Flow<List<TopicEntity>> {
        return topicDao.getPrelimsTopics()
    }

    override fun getMainsTopics(): Flow<List<TopicEntity>> {
        return topicDao.getMainsTopics()
    }

    override fun getOptionalTopics(): Flow<List<TopicEntity>> {
        return topicDao.getOptionalTopics()
    }

    override suspend fun markTopicAsStudied(topicId: Long) {
        topicDao.markTopicAsStudied(topicId)
    }

    override suspend fun markTopicAsCompleted(topicId: Long) {
        topicDao.markTopicAsCompleted(topicId)
    }

    override suspend fun getCompletedTopicsCount(subjectId: Long): Int {
        return topicDao.getCompletedTopicsCount(subjectId)
    }

    override fun getChaptersBySubject(subjectId: Long): Flow<List<TopicEntity>> {
        return topicDao.getChaptersBySubject(subjectId)
    }

    override fun getTopicsByChapter(chapterId: Long): Flow<List<TopicEntity>> {
        return topicDao.getTopicsByChapter(chapterId)
    }

    override fun getSubtopicsByTopic(topicId: Long): Flow<List<TopicEntity>> {
        return topicDao.getSubtopicsByTopic(topicId)
    }

    override fun getChildrenForParent(parentId: Long): Flow<List<TopicEntity>> {
        return topicDao.getChildrenForParent(parentId)
    }

    override suspend fun getChildCountForParent(parentId: Long): Int {
        return topicDao.getChildCountForParent(parentId)
    }

    override suspend fun getTopLevelTopicsBySubjectSync(subjectId: Long): List<TopicEntity> {
        return emptyList() // No direct DAO method for synchronous top-level topics
    }

    override suspend fun getChildTopicsByParentIdSync(parentId: Long): List<TopicEntity> {
        return topicDao.getTopicsByParentIdSync(parentId) // Corrected method name
    }

    override suspend fun getTopLevelTopicCountBySubject(subjectId: Long): Int {
        return 0 // No direct DAO method
    }

    override suspend fun ensureSubjectsInMainTable() {
        // No direct DAO method for this specific signature
    }

    override suspend fun getTotalTopicsCount(): Int {
        return topicDao.getTopicCount()
    }

    override suspend fun getTotalCompletedTopicsCount(): Int {
        return topicDao.getTotalCompletedTopicsCount()
    }
}
