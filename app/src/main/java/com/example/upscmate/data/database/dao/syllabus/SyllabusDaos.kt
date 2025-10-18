package com.example.upscmate.data.database.dao.syllabus

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.syllabus.MainsSectionEntity
import com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.RevisionScheduleEntity
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.MainsSubjectWithSections
import com.example.upscmate.data.database.relations.OptionalSubjectWithTopics
import com.example.upscmate.data.database.relations.PreliminarySubjectWithTopics
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY name")
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE subjectId = :subjectId 
        AND status = :status 
        ORDER BY last_studied DESC
    """)
    fun getTopicsByStatus(
        subjectId: Long,
        status: TopicStatus
    ): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE status = 'IN_PROGRESS' 
        ORDER BY last_studied DESC 
        LIMIT :limit
    """)
    fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: TopicEntity): Long

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>): List<Long>

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTopics(topics: List<TopicEntity>): List<Long>

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Transaction
    @Update
    suspend fun updateTopics(topics: List<TopicEntity>)

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("UPDATE topics SET status = :status WHERE id = :topicId")
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus)

    @Query("UPDATE topics SET last_studied = :timestamp WHERE id = :topicId")
    suspend fun updateLastStudied(topicId: Long, timestamp: Long = System.currentTimeMillis())

    @Transaction
    @Query("""
       UPDATE topics 
       SET status = :status,
       last_studied = :timestamp
       WHERE id IN (:topicIds)
   """)
    suspend fun updateTopicsStatus(
        topicIds: List<Long>,
        status: TopicStatus,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("UPDATE topics SET revision_count = revision_count + 1 WHERE id = :topicId")
    suspend fun incrementRevisionCount(topicId: Long)

    @Query("UPDATE topics SET prelims_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float): Int

    @Query("UPDATE topics SET mains_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicMainsProgressOnly(topicId: Long, progress: Float): Int

    @Query("UPDATE topics SET prelims_progress = :progress, mains_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicBothProgress(topicId: Long, progress: Float): Int

    @Transaction
    suspend fun updatePrelimsProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        val updateResult = updateTopicPrelimsProgress(topicId, progress)
        if (updateResult > 0) {
           updateLastStudied(topicId, timestamp)
           incrementRevisionCount(topicId)
           val updatedTopic = getTopicById(topicId) ?: return false
           return updatedTopic.prelimsProgress == progress
       }
       return false
    }

    @Transaction
    suspend fun updateMainsProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        updateTopicMainsProgressOnly(topicId, progress)
        updateLastStudied(topicId)
        incrementRevisionCount(topicId)
        val updatedTopic = getTopicById(topicId) ?: return false
        return updatedTopic.mainsProgress == progress
    }

    @Transaction
    suspend fun updateBothProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        updateTopicBothProgress(topicId, progress)
        updateLastStudied(topicId)
        incrementRevisionCount(topicId)
        val updatedTopic = getTopicById(topicId) ?: return false
        return updatedTopic.prelimsProgress == progress && updatedTopic.mainsProgress == progress
    }

    @Transaction
    suspend fun updateTopicProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        val updateResult = updateTopicPrelimsProgress(topicId, progress)
        if (updateResult > 0) {
            updateLastStudied(topicId, timestamp)
            incrementRevisionCount(topicId)
            // Update subject topic count if needed
            getTopicById(topicId)?.let { topic ->
                if (progress >= 1.0f) {
                    updateCompletedTopicsCount(topic.subjectId)
                }
            }
            val updatedTopic = getTopicById(topicId) ?: return false
            // Verify the update succeeded with a tolerance for floating point comparison
            val success = Math.abs(updatedTopic.prelimsProgress - progress) < 0.01f
            if (!success) {
                Timber.tag("TopicDao")
                    .w("Progress verification failed - Expected: $progress, Actual: ${updatedTopic.prelimsProgress}")
            }
            return success
        }
        return false
    }

    @Query("""
        SELECT * FROM topics 
        WHERE subjectId = :subjectId 
        AND (prelims_progress >= :minProgress OR mains_progress >= :minProgress)
        ORDER BY last_studied DESC
    """)
    fun getStudiedTopics(
        subjectId: Long,
        minProgress: Float = 0f
    ): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE last_studied_for = :preparationType ORDER BY last_studied DESC")
    fun getTopicsByPreparationType(preparationType: PreparationType): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId AND last_studied_for = :preparationType ORDER BY last_studied DESC")
    fun getTopicsByPreparationType(subjectId: Long, preparationType: PreparationType): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY name")
    suspend fun getTopicsBySubjectSync(subjectId: Long): List<TopicEntity>

    @Transaction
    suspend fun markTopicAsStudied(topicId: Long) {
        updateLastStudied(topicId)
        incrementRevisionCount(topicId)
        updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
        updateTopicBothProgress(topicId, 0.5f)  // Default to 50% for in progress
    }

    @Transaction
    suspend fun markTopicAsCompleted(topicId: Long) {
        updateLastStudied(topicId)
        updateTopicStatus(topicId, TopicStatus.COMPLETED)
        updateTopicBothProgress(topicId, 1.0f)  // 100% for completed
        getTopicById(topicId)?.subjectId?.let { subjectId ->
            updateCompletedTopicsCount(subjectId)
        }
    }

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId AND name = :name LIMIT 1")
    suspend fun getTopicBySubjectAndName(subjectId: Long, name: String): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name LIMIT 1")
    suspend fun getTopicByName(name: String): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name")
    fun getTopicsByName(name: String): Flow<List<TopicEntity>>

    @Query("""
        UPDATE subjects 
        SET completedTopics = completedTopics + 1 
        WHERE subjectId = :subjectId
    """)
    suspend fun updateCompletedTopicsCount(subjectId: Long)

    @Query("""
        SELECT COUNT(*) 
        FROM topics 
        WHERE subjectId = :subjectId 
        AND status = 'COMPLETED'
    """)
    suspend fun getCompletedTopicsCount(subjectId: Long): Int

    /**
     * Gets all chapters (level 1) for a subject
     */
    @Query("""
       SELECT * FROM topics
       WHERE subjectId = :subjectId
       AND parent_id IS NULL
       AND level = 1
       ORDER BY name
   """)
    fun getChaptersBySubject(subjectId: Long): Flow<List<TopicEntity>>

    /**
     * Gets all topics (level 2) for a chapter
     */
    @Query("""
       SELECT * FROM topics
       WHERE parent_id = :parentId
       AND level = 2
       ORDER BY name
   """)
    fun getTopicsByChapter(parentId: Long): Flow<List<TopicEntity>>

    /**
     * Gets all subtopics (level 3) for a topic
     */
    @Query("""
       SELECT * FROM topics
       WHERE parent_id = :parentId
       AND level = 3
       ORDER BY name
   """)
    fun getSubtopicsByTopic(parentId: Long): Flow<List<TopicEntity>>

    /**
     * Gets child count for a parent topic
     */
    @Query("""
       SELECT COUNT(*) FROM topics
       WHERE parent_id = :parentId
   """)
    suspend fun getChildCountForParent(parentId: Long): Int

    /**
     * Gets all direct children for a parent topic
     */
    @Query("""
       SELECT * FROM topics
       WHERE parent_id = :parentId
       ORDER BY name
   """)
    fun getChildrenForParent(parentId: Long): Flow<List<TopicEntity>>

    /**
     * Gets all direct children for a parent topic (synchronous version)
     */
    @Query(
        """
       SELECT * FROM topics
       WHERE parent_id = :parentId
       ORDER BY name
   """
    )
    suspend fun getTopicsByParentIdSync(parentId: Long): List<TopicEntity>

    @Query("DELETE FROM topics")
    suspend fun deleteAllTopics()

    @Query("SELECT COUNT(*) FROM topics WHERE status = 'COMPLETED'")
    suspend fun getTotalCompletedTopicsCount(): Int

    /**
     * Get the total count of topics
     */
    @Query("SELECT COUNT(*) FROM topics")
    suspend fun getTopicCount(): Int

    /**
     * Gets all topics to support advanced topic matching
     */
    @Query("SELECT * FROM topics")
    suspend fun getAllTopicsSync(): List<TopicEntity>

    /**
     * Gets topic by ID (synchronous version for revision system)
     */
    @Query("SELECT * FROM topics WHERE id = :topicId")
    fun getTopicByIdSync(topicId: Long): TopicEntity?

    /**
     * Gets subject name by ID (synchronous version for revision system)
     */
    @Query("SELECT name FROM subjects WHERE subjectId = :subjectId LIMIT 1")
    fun getSubjectNameByIdSync(subjectId: Long): String?
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?

    @Query("SELECT * FROM subjects WHERE name = :name LIMIT 1")
    suspend fun getSubjectByName(name: String): SubjectEntity?

    @Transaction
    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>>

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertSubject(subject: SubjectEntity): Long
    
    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertAllSubjects(subjects: List<SubjectEntity>): List<Long>

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    @Query("""
        UPDATE subjects 
        SET completedTopics = (
            SELECT COUNT(*) 
            FROM topics 
            WHERE subjectId = :subjectId 
            AND status = 'COMPLETED'
        )
        WHERE subjectId = :subjectId
    """)
    suspend fun updateCompletedTopicsCount(subjectId: Long)

    @Query("""
        UPDATE subjects 
        SET totalTopics = (
            SELECT COUNT(*) 
            FROM topics 
            WHERE subjectId = :subjectId
        )
        WHERE subjectId = :subjectId
    """)
    suspend fun updateTotalTopicsCount(subjectId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM subjects WHERE subjectId = :subjectId)")
    fun exists(subjectId: Long): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM subjects WHERE name = :name)")
    suspend fun exists(name: String): Boolean

    @Query("DELETE FROM subjects")
    suspend fun deleteAllSubjects()
}

/**
 * DAO for accessing and manipulating Mains section data in the database
 */
@Dao
interface MainsSectionDao {
    @Query("SELECT * FROM mains_sections WHERE mainsSubjectId = :mainsSubjectId ORDER BY orderIndex")
    fun getSectionsBySubject(mainsSubjectId: Long): Flow<List<MainsSectionEntity>>

    @Query("SELECT * FROM mains_sections WHERE sectionId = :sectionId")
    fun getSectionById(sectionId: Long): Flow<MainsSectionEntity>

    @Query("""
        SELECT * FROM mains_sections 
        WHERE mainsSubjectId = :mainsSubjectId 
        AND status = :status 
        ORDER BY orderIndex
    """)
    fun getSectionsByStatus(
        mainsSubjectId: Long,
        status: TopicStatus
    ): Flow<List<MainsSectionEntity>>

    @Insert
    suspend fun insertSection(section: MainsSectionEntity): Long

    @Update
    suspend fun updateSection(section: MainsSectionEntity)

    @Delete
    suspend fun deleteSection(section: MainsSectionEntity)

    @Query("UPDATE mains_sections SET status = :status WHERE sectionId = :sectionId")
    suspend fun updateSectionStatus(sectionId: Long, status: TopicStatus)

    @Query("UPDATE mains_sections SET completionPercentage = :percentage WHERE sectionId = :sectionId")
    suspend fun updateSectionCompletion(sectionId: Long, percentage: Float)

    @Transaction
    suspend fun updateSectionProgress(sectionId: Long, percentage: Float, status: TopicStatus? = null) {
        updateSectionCompletion(sectionId, percentage)
        status?.let { updateSectionStatus(sectionId, it) }
        
        // Update parent subject completion count
        val section = getSectionByIdSync(sectionId)
        section?.let {
            val mainsSubjectId = it.mainsSubjectId
            val completedCount = getCompletedSectionsCount(mainsSubjectId)
            updateMainsSubjectCompletionCount(mainsSubjectId, completedCount)
        }
    }

    @Query("SELECT * FROM mains_sections WHERE sectionId = :sectionId")
    suspend fun getSectionByIdSync(sectionId: Long): MainsSectionEntity?

    @Query("""
        SELECT COUNT(*) 
        FROM mains_sections 
        WHERE mainsSubjectId = :mainsSubjectId 
        AND status = 'COMPLETED'
    """)
    suspend fun getCompletedSectionsCount(mainsSubjectId: Long): Int

    @Query("""
        UPDATE mains_subjects 
        SET completedSections = :completedCount 
        WHERE mainsSubjectId = :mainsSubjectId
    """)
    suspend fun updateMainsSubjectCompletionCount(mainsSubjectId: Long, completedCount: Int)

    @Query("DELETE FROM mains_sections WHERE mainsSubjectId = :mainsSubjectId")
    suspend fun deleteSectionsBySubject(mainsSubjectId: Long)
}

/**
 * DAO for accessing and manipulating Mains subject data in the database
 */
@Dao
interface MainsSubjectDao {
    @Query("SELECT * FROM mains_subjects ORDER BY orderIndex")
    fun getAllMainsSubjects(): Flow<List<MainsSubjectEntity>>

    @Query("SELECT * FROM mains_subjects WHERE mainsSubjectId = :mainsSubjectId")
    fun getMainsSubjectById(mainsSubjectId: Long): Flow<MainsSubjectEntity>

    @Query("SELECT * FROM mains_subjects WHERE paperType = :paperType ORDER BY orderIndex")
    fun getMainsSubjectsByType(paperType: String): Flow<List<MainsSubjectEntity>>

    @Query("SELECT * FROM mains_subjects WHERE paperCode = :paperCode")
    fun getMainsSubjectByPaperCode(paperCode: String): Flow<MainsSubjectEntity?>

    @Transaction
    @Query("SELECT * FROM mains_subjects WHERE mainsSubjectId = :mainsSubjectId")
    fun getMainsSubjectWithSections(mainsSubjectId: Long): Flow<MainsSubjectWithSections>

    @Transaction
    @Query("SELECT * FROM mains_subjects ORDER BY orderIndex")
    fun getAllMainsSubjectsWithSections(): Flow<List<MainsSubjectWithSections>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMainsSubject(mainsSubject: MainsSubjectEntity): Long

    @Update
    suspend fun updateMainsSubject(mainsSubject: MainsSubjectEntity)

    @Delete
    suspend fun deleteMainsSubject(mainsSubject: MainsSubjectEntity)

    @Query("""
        UPDATE mains_subjects 
        SET completedSections = :completedCount
        WHERE mainsSubjectId = :mainsSubjectId
    """)
    suspend fun updateCompletedSectionsCount(mainsSubjectId: Long, completedCount: Int)

    @Query("""
        UPDATE mains_subjects 
        SET totalSections = :totalSections
        WHERE mainsSubjectId = :mainsSubjectId
    """)
    suspend fun updateTotalSectionsCount(mainsSubjectId: Long, totalSections: Int)

    @Query("DELETE FROM mains_subjects")
    suspend fun deleteAllMainsSubjects()

    /**
     * Get the count of mains subjects
     */
    @Query("SELECT COUNT(*) FROM mains_subjects")
    suspend fun getMainsSubjectCount(): Int
}

/**
 * DAO for accessing and manipulating Optional Subject data in the database
 */
@Dao
interface OptionalSubjectDao {
    @Query("SELECT * FROM optional_subjects ORDER BY orderIndex")
    fun getAllOptionalSubjects(): Flow<List<OptionalSubjectEntity>>

    @Query("SELECT * FROM optional_subjects WHERE optionalSubjectId = :optionalSubjectId")
    fun getOptionalSubjectById(optionalSubjectId: Long): Flow<OptionalSubjectEntity>

    @Query("SELECT * FROM optional_subjects WHERE code = :code")
    fun getOptionalSubjectByCode(code: String): Flow<OptionalSubjectEntity?>

    @Query("SELECT * FROM optional_subjects ORDER BY popularity DESC")
    fun getOptionalSubjectsByPopularity(): Flow<List<OptionalSubjectEntity>>

    @Query("SELECT * FROM optional_subjects ORDER BY difficulty")
    fun getOptionalSubjectsByDifficulty(): Flow<List<OptionalSubjectEntity>>

    @Transaction
    @Query("SELECT * FROM optional_subjects WHERE optionalSubjectId = :optionalSubjectId")
    fun getOptionalSubjectWithTopics(optionalSubjectId: Long): Flow<OptionalSubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM optional_subjects ORDER BY orderIndex")
    fun getAllOptionalSubjectsWithTopics(): Flow<List<OptionalSubjectWithTopics>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOptionalSubject(optionalSubject: OptionalSubjectEntity): Long

    @Update
    suspend fun updateOptionalSubject(optionalSubject: OptionalSubjectEntity)

    @Delete
    suspend fun deleteOptionalSubject(optionalSubject: OptionalSubjectEntity)

    @Query("""
        UPDATE optional_subjects 
        SET completedTopics = :completedCount
        WHERE optionalSubjectId = :optionalSubjectId
    """)
    suspend fun updateCompletedTopicsCount(optionalSubjectId: Long, completedCount: Int)

    @Query("""
        UPDATE optional_subjects 
        SET totalTopics = :totalTopics
        WHERE optionalSubjectId = :optionalSubjectId
    """)
    suspend fun updateTotalTopicsCount(optionalSubjectId: Long, totalTopics: Int)

    @Query("""
        UPDATE optional_subjects 
        SET popularity = popularity + 1
        WHERE optionalSubjectId = :optionalSubjectId
    """)
    suspend fun incrementPopularity(optionalSubjectId: Long)

    @Query("DELETE FROM optional_subjects")
    suspend fun deleteAllOptionalSubjects()

    /**
     * Get the count of optional subjects
     */
    @Query("SELECT COUNT(*) FROM optional_subjects")
    suspend fun getOptionalSubjectCount(): Int
}

@Dao
interface RevisionScheduleDao {
    @Query("SELECT * FROM revision_schedules WHERE topic_id = :topicId AND preparationType = :type")
    fun getRevisionSchedule(topicId: Long, type: PreparationType): Flow<RevisionScheduleEntity?>

    @Query("""
        SELECT * FROM revision_schedules 
        WHERE nextRevision <= :currentTime 
        ORDER BY nextRevision ASC
    """)
    fun getDueRevisions(currentTime: Long = System.currentTimeMillis()): Flow<List<RevisionScheduleEntity>>

    @Query("""
        SELECT * FROM revision_schedules 
        WHERE nextRevision <= :currentTime 
        AND preparationType = :type
        ORDER BY nextRevision ASC
    """)
    fun getDueRevisionsByType(
        type: PreparationType,
        currentTime: Long = System.currentTimeMillis()
    ): Flow<List<RevisionScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevisionSchedule(schedule: RevisionScheduleEntity)

    @Update
    suspend fun updateRevisionSchedule(schedule: RevisionScheduleEntity)

    @Delete
    suspend fun deleteRevisionSchedule(schedule: RevisionScheduleEntity)

    @Query("""
        UPDATE revision_schedules 
        SET confidence = :confidence,
            updatedAt = :timestamp
        WHERE id = :scheduleId
    """)
    suspend fun updateConfidence(
        scheduleId: Long,
        confidence: Float,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("""
        SELECT COUNT(*) 
        FROM revision_schedules 
        WHERE topic_id = :topicId 
        AND preparationType = :type
        AND revisionNumber >= 5
    """)
    suspend fun getCompletedRevisionsCount(topicId: Long, type: PreparationType): Int
}

/**
 * DAO for accessing and manipulating Preliminary subject data in the database
 */
@Dao
interface PreliminarySubjectDao {
    @Query("SELECT * FROM preliminary_subjects ORDER BY orderIndex")
    fun getAllPreliminarySubjects(): Flow<List<PreliminarySubjectEntity>>

    @Query("SELECT * FROM preliminary_subjects WHERE preliminarySubjectId = :preliminarySubjectId")
    fun getPreliminarySubjectById(preliminarySubjectId: Long): Flow<PreliminarySubjectEntity>

    @Query("SELECT * FROM preliminary_subjects WHERE examType = :examType ORDER BY orderIndex")
    fun getPreliminarySubjectsByType(examType: String): Flow<List<PreliminarySubjectEntity>>

    @Query("SELECT * FROM preliminary_subjects WHERE paperCode = :paperCode")
    fun getPreliminarySubjectByPaperCode(paperCode: String): Flow<PreliminarySubjectEntity?>

    @Transaction
    @Query("SELECT * FROM preliminary_subjects WHERE preliminarySubjectId = :preliminarySubjectId")
    fun getPreliminarySubjectWithTopics(preliminarySubjectId: Long): Flow<PreliminarySubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM preliminary_subjects ORDER BY orderIndex")
    fun getAllPreliminarySubjectsWithTopics(): Flow<List<PreliminarySubjectWithTopics>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreliminarySubject(preliminarySubject: PreliminarySubjectEntity): Long

    @Update
    suspend fun updatePreliminarySubject(preliminarySubject: PreliminarySubjectEntity)

    @Delete
    suspend fun deletePreliminarySubject(preliminarySubject: PreliminarySubjectEntity)

    @Query("""
        UPDATE preliminary_subjects 
        SET completedTopics = :completedCount
        WHERE preliminarySubjectId = :preliminarySubjectId
    """)
    suspend fun updateCompletedTopicsCount(preliminarySubjectId: Long, completedCount: Int)

    @Query("""
        UPDATE preliminary_subjects 
        SET totalTopics = :totalTopics
        WHERE preliminarySubjectId = :preliminarySubjectId
    """)
    suspend fun updateTotalTopicsCount(preliminarySubjectId: Long, totalTopics: Int)

    @Query("DELETE FROM preliminary_subjects")
    suspend fun deleteAllPreliminarySubjects()

    /**
     * Get the count of preliminary subjects
     */
    @Query("SELECT COUNT(*) FROM preliminary_subjects")
    suspend fun getPreliminarySubjectCount(): Int
}
