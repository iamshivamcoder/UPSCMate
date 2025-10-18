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
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.MainsSubjectWithSections
import com.example.upscmate.data.database.relations.OptionalSubjectWithTopics
import com.example.upscmate.data.database.relations.PreliminarySubjectWithTopics
import kotlinx.coroutines.flow.Flow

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

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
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

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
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