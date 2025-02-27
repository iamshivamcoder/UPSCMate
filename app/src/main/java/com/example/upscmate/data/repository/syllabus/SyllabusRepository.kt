package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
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

    fun getSubjectById(subjectId: Long): Flow<SubjectEntity> =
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

    suspend fun updateSubjectProgress(subjectId: Long) {
        subjectDao.updateCompletedTopicsCount(subjectId)
        subjectDao.updateTotalTopicsCount(subjectId)
    }
}