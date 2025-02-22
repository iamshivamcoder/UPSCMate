package com.example.upscmate.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.models.Chapter
import com.example.upscmate.data.models.Subject
import com.example.upscmate.data.models.Subtopic
import com.example.upscmate.data.models.SyllabusNode
import com.example.upscmate.data.models.Topic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

@Dao
interface SyllabusDao {
    @Query("SELECT * FROM nodes WHERE type = 'GS_PAPER'")
    fun getAllPapers(): Flow<List<SyllabusNode>>
    
    @Query("SELECT * FROM nodes WHERE parentId = :parentId")
    fun getChildNodes(parentId: String): Flow<List<SyllabusNode>>
    
    @Query("SELECT * FROM nodes WHERE nodeId = :nodeId")
    suspend fun getNodeById(nodeId: String): SyllabusNode?
    
    @Query("UPDATE nodes SET isCompleted = :isCompleted WHERE nodeId = :nodeId")
    suspend fun updateNodeCompletion(nodeId: String, isCompleted: Boolean)
    
    @Query("UPDATE nodes SET progress = :progress WHERE nodeId = :nodeId")
    suspend fun updateNodeProgress(nodeId: String, progress: Float)
    
    @Query("""
        SELECT COUNT(*) 
        FROM nodes 
        WHERE parentId = :parentId AND isCompleted = 1
    """)
    suspend fun getCompletedChildCount(parentId: String): Int
    
    @Query("SELECT COUNT(*) FROM nodes WHERE parentId = :parentId")
    suspend fun getTotalChildCount(parentId: String): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNode(node: SyllabusNode)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNodes(nodes: List<SyllabusNode>)
    
    @Delete
    suspend fun deleteNode(node: SyllabusNode)

    // Subject Operations
    @Query("SELECT * FROM subjects WHERE gsPaperId = :gsPaperId")
    fun getSubjectsForPaper(gsPaperId: String): Flow<List<Subject>>

    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    fun getSubject(subjectId: String): Flow<Subject>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject)

    @Update
    suspend fun updateSubject(subject: Subject)

    // Chapter Operations
    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId")
    fun getChaptersForSubject(subjectId: String): Flow<List<Chapter>>

    @Query("SELECT * FROM chapters WHERE chapterId = :chapterId")
    fun getChapter(chapterId: String): Flow<Chapter>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: Chapter)

    @Update
    suspend fun updateChapter(chapter: Chapter)

    // Topic Operations
    @Query("SELECT * FROM topics WHERE chapterId = :chapterId")
    fun getTopicsForChapter(chapterId: String): Flow<List<Topic>>

    @Query("SELECT * FROM topics WHERE topicId = :topicId")
    fun getTopic(topicId: String): Flow<Topic>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: Topic)

    @Update
    suspend fun updateTopic(topic: Topic)

    // Subtopic Operations
    @Query("SELECT * FROM subtopics WHERE topicId = :topicId")
    fun getSubtopicsForTopic(topicId: String): Flow<List<Subtopic>>

    @Query("SELECT * FROM subtopics WHERE subtopicId = :subtopicId")
    fun getSubtopic(subtopicId: String): Flow<Subtopic>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtopic(subtopic: Subtopic)

    @Update
    suspend fun updateSubtopic(subtopic: Subtopic)

    // Progress Tracking
    @Query("SELECT COUNT(*) FROM topics WHERE chapterId = :chapterId AND isCompleted = 1")
    suspend fun getCompletedTopicsCount(chapterId: String): Int

    @Query("SELECT COUNT(*) FROM topics WHERE chapterId = :chapterId")
    suspend fun getTotalTopicsCount(chapterId: String): Int

    @Query("SELECT COUNT(*) FROM subtopics WHERE topicId = :topicId AND isCompleted = 1")
    suspend fun getCompletedSubtopicsCount(topicId: String): Int

    @Query("SELECT COUNT(*) FROM subtopics WHERE topicId = :topicId")
    suspend fun getTotalSubtopicsCount(topicId: String): Int

    @Transaction
    suspend fun updateChapterProgress(chapterId: String) {
        val completedTopics = getCompletedTopicsCount(chapterId)
        val totalTopics = getTotalTopicsCount(chapterId)
        if (totalTopics > 0) {
            val progress = (completedTopics.toFloat() / totalTopics) * 100
            val chapter = getChapter(chapterId).first()
            updateChapter(chapter.copy(progress = progress))
        }
    }

    @Transaction
    suspend fun updateSubjectProgress(subjectId: String) {
        getChaptersForSubject(subjectId).first().let { chapters ->
            if (chapters.isNotEmpty()) {
                val totalProgress = chapters.sumOf { it.progress.toDouble() }
                val averageProgress = (totalProgress / chapters.size).toFloat()
                val subject = getSubject(subjectId).first()
                updateSubject(subject.copy(progress = averageProgress))
            }
        }
    }
}