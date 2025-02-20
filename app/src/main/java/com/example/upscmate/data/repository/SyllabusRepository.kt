package com.example.upscmate.data.repository

import com.example.upscmate.data.dao.SyllabusDao
import com.example.upscmate.data.models.Chapter
import com.example.upscmate.data.models.Subject
import com.example.upscmate.data.models.Subtopic
import com.example.upscmate.data.models.SyllabusNode
import com.example.upscmate.data.models.Topic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyllabusRepository @Inject constructor(
    private val syllabusDao: SyllabusDao
) {
    // Local Database Operations
    fun getAllPapers(): Flow<List<SyllabusNode>> = syllabusDao.getAllPapers()
    
    fun getChildNodes(parentId: String): Flow<List<SyllabusNode>> = syllabusDao.getChildNodes(parentId)
    
    suspend fun markNodeComplete(nodeId: String, isCompleted: Boolean) {
        syllabusDao.updateNodeCompletion(nodeId, isCompleted)
        updateParentProgress(nodeId)
    }
    
    private suspend fun updateParentProgress(nodeId: String) {
        val node = syllabusDao.getNodeById(nodeId) ?: return
        node.parentId?.let { parentId ->
            val completedCount = syllabusDao.getCompletedChildCount(parentId)
            val totalCount = syllabusDao.getTotalChildCount(parentId)
            val progress = if (totalCount > 0) (completedCount.toFloat() / totalCount) * 100 else 0f
            syllabusDao.updateNodeProgress(parentId, progress)
            // Recursively update parent's progress
            updateParentProgress(parentId)
        }
    }
    
    // Subject Operations
    fun getSubjectsForPaper(gsPaperId: String): Flow<List<Subject>> =
        syllabusDao.getSubjectsForPaper(gsPaperId)

    suspend fun insertSubject(subject: Subject) =
        syllabusDao.insertSubject(subject)

    // Chapter Operations
    fun getChaptersForSubject(subjectId: String): Flow<List<Chapter>> =
        syllabusDao.getChaptersForSubject(subjectId)

    suspend fun insertChapter(chapter: Chapter) {
        syllabusDao.insertChapter(chapter)
        syllabusDao.updateSubjectProgress(chapter.subjectId)
    }

    // Topic Operations
    fun getTopicsForChapter(chapterId: String): Flow<List<Topic>> =
        syllabusDao.getTopicsForChapter(chapterId)

    suspend fun insertTopic(topic: Topic) {
        syllabusDao.insertTopic(topic)
        syllabusDao.updateChapterProgress(topic.chapterId)
    }

    suspend fun updateTopicCompletion(topicId: String, isCompleted: Boolean) {
        val topic = syllabusDao.getTopic(topicId).first()
        syllabusDao.updateTopic(topic.copy(isCompleted = isCompleted))
        syllabusDao.updateChapterProgress(topic.chapterId)
    }

    // Subtopic Operations
    fun getSubtopicsForTopic(topicId: String): Flow<List<Subtopic>> =
        syllabusDao.getSubtopicsForTopic(topicId)

    suspend fun insertSubtopic(subtopic: Subtopic) =
        syllabusDao.insertSubtopic(subtopic)

    suspend fun updateSubtopicCompletion(subtopicId: String, isCompleted: Boolean) {
        val subtopic = syllabusDao.getSubtopic(subtopicId).first()
        syllabusDao.updateSubtopic(subtopic.copy(isCompleted = isCompleted))
    }
}