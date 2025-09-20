package com.example.upscmate.data.repository.syllabus

import android.content.Context
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import javax.inject.Inject

class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao, // Keep if needed for other subject-related ops
    private val context: Context // Keep if needed for JSON loading
) : SubjectRepository {
    override fun getAllSubjects(): Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()

    override suspend fun getSubjectById(subjectId: Long): SubjectEntity? =
        subjectDao.getSubjectById(subjectId)

    override suspend fun getSubjectByName(name: String): SubjectEntity? =
        subjectDao.getSubjectByName(name)

    override suspend fun insertSubject(subject: SubjectEntity): Long =
        subjectDao.insertSubject(subject)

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
        return loadSyllabusFromJson("syllabus/upsc_syllabus_schema.json")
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
            // TODO: Parse jsonString and insert data into database
            // For now, returning the length of the string or a placeholder
            jsonString.length // Placeholder, replace with actual count of items loaded or a status code
        } catch (e: IOException) {
            e.printStackTrace()
            // Handle error, e.g., log it or throw a custom exception
            0 // Return 0 or an error indicator
        }
    }

    override suspend fun updateSyllabusFromJson(fileName: String): Int {
        // Delegate or stub
        return 0
    }
}

class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao,
    private val subjectDao: SubjectDao // Keep if needed for some topic operations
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
        topicDao.updateTopicStatus(topicId, status)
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

    override fun getTopicsByPreparationType(subjectId: Long, preparationType: PreparationType): Flow<List<TopicEntity>> {
        return topicDao.getTopicsByPreparationType(subjectId, preparationType)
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
