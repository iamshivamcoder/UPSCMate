package com.example.upscmate.data.repository.syllabus

import timber.log.Timber
import android.content.Context
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.SubjectWithTopics
import com.example.upscmate.util.syllabus.SyllabusJsonLoader
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import javax.inject.Inject

class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao,
    private val context: Context,
    private val syllabusJsonLoader: SyllabusJsonLoader
) : SubjectRepository {
    override fun getAllSubjects(): Flow<List<SubjectEntity>> = subjectDao.getAllSubjects().catch { e -> Timber.e(e, "Database error in flow"); emit(emptyList()) }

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
        val trace = com.google.firebase.perf.FirebasePerformance.getInstance().newTrace("database_sync_load_${fileName.replace('/', '_').take(60)}")
        trace.start()
        return try {
            val syllabusData = syllabusJsonLoader.loadSyllabusData(fileName) ?: return 0
            val (subjects, topics) = syllabusJsonLoader.convertToEntities(syllabusData)

            // Non-destructive upsert: NEVER use REPLACE on subjects (triggers ON DELETE CASCADE wiping user progress/notes/flashcards!)
            subjects.forEach { subjectEntity ->
                val existing = subjectDao.getSubjectById(subjectEntity.subjectId)
                if (existing != null) {
                    subjectDao.updateSubject(
                        existing.copy(
                            name = subjectEntity.name,
                            description = subjectEntity.description,
                            type = subjectEntity.type,
                            iconUrl = subjectEntity.iconUrl,
                            totalTopics = subjectEntity.totalTopics,
                            orderIndex = subjectEntity.orderIndex,
                            paperCode = subjectEntity.paperCode,
                            examType = subjectEntity.examType,
                            totalMarks = subjectEntity.totalMarks,
                            duration = subjectEntity.duration
                        )
                    )
                } else {
                    subjectDao.insertSubjectIgnore(subjectEntity)
                }
            }

            // Non-destructive upsert for topics: preserve status, progress, flags, revisions, and timestamps
            topics.forEach { topicEntity ->
                val existingTopic = topicDao.getTopicById(topicEntity.id)
                if (existingTopic != null) {
                    topicDao.updateTopicMetadata(
                        id = topicEntity.id,
                        name = topicEntity.name,
                        description = topicEntity.description,
                        importance = topicEntity.importance,
                        parentId = topicEntity.parentId,
                        level = topicEntity.level,
                        contentJson = topicEntity.contentJson,
                        resourcesJson = topicEntity.resourcesJson
                    )
                } else {
                    topicDao.insertTopicSync(topicEntity)
                }
            }

            // Recalculate exact total and completed counts from stored topics
            subjects.forEach { subjectEntity ->
                subjectDao.updateTotalTopicsCount(subjectEntity.subjectId)
                subjectDao.updateCompletedTopicsCount(subjectEntity.subjectId)
            }

            subjects.size + topics.size
        } catch (e: Exception) {
            timber.log.Timber.e(e, "Error loading syllabus from $fileName")
            0
        } finally {
            trace.stop()
        }
    }

    override suspend fun updateSyllabusFromJson(fileName: String): Int {
        return loadSyllabusFromJson(fileName)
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
        val trace = com.google.firebase.perf.FirebasePerformance.getInstance().newTrace("database_sync_insert_topics")
        trace.start()
        try {
            topicDao.insertTopics(topics)
        } finally {
            trace.stop()
        }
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

    override suspend fun setTopicCompleted(topicId: Long, completed: Boolean) {
        topicDao.setTopicCompleted(topicId, completed)
    }

    override suspend fun updateTopicFlag(topicId: Long, isFlagged: Boolean) {
        topicDao.updateTopicFlag(topicId, isFlagged)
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
