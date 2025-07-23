package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.MainsSectionEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow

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