package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.model.syllabus.SubjectType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing preliminary subjects
 */
@Singleton
class PreliminarySubjectRepository @Inject constructor(
    private val preliminarySubjectDao: PreliminarySubjectDao
) {
    /**
     * Convert preliminary entities to subject entities
     */
    suspend fun getAllPreliminarySubjects(): List<SubjectEntity> {
        return preliminarySubjectDao.getAllPreliminarySubjects().first().map { prelim ->
            SubjectEntity(
                subjectId = prelim.preliminarySubjectId,
                name = prelim.name,
                description = prelim.description,
                type = SubjectType.PRELIMINARY,
                iconUrl = prelim.iconUrl,
                totalTopics = prelim.totalTopics,
                completedTopics = prelim.completedTopics,
                orderIndex = prelim.orderIndex,
                paperCode = prelim.paperCode,
                examType = prelim.examType,
                syllabus = prelim.syllabus
            )
        }
    }
    
    /**
     * Get a preliminary subject by ID
     */
    suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
        return try {
            val prelimSubject = preliminarySubjectDao.getPreliminarySubjectById(subjectId).first()
            if (prelimSubject != null) {
                SubjectEntity(
                    subjectId = prelimSubject.preliminarySubjectId,
                    name = prelimSubject.name,
                    description = prelimSubject.description,
                    type = SubjectType.PRELIMINARY,
                    iconUrl = prelimSubject.iconUrl,
                    totalTopics = prelimSubject.totalTopics,
                    completedTopics = prelimSubject.completedTopics,
                    orderIndex = prelimSubject.orderIndex,
                    paperCode = prelimSubject.paperCode,
                    examType = prelimSubject.examType,
                    syllabus = prelimSubject.syllabus
                )
            } else {
                // Create fallback subject
                createFallbackPreliminarySubject(subjectId)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting preliminary subject $subjectId: ${e.message}")
            // Return null or fallback
            createFallbackPreliminarySubject(subjectId)
        }
    }
    
    /**
     * Insert a preliminary subject
     */
    suspend fun insertSubject(subject: PreliminarySubjectEntity): Long {
        return try {
            preliminarySubjectDao.insertPreliminarySubject(subject)
            subject.preliminarySubjectId
        } catch (e: Exception) {
            Timber.e(e, "Error inserting preliminary subject: ${e.message}")
            -1
        }
    }
    
    /**
     * Update a preliminary subject
     */
    suspend fun updateSubject(subject: PreliminarySubjectEntity): Boolean {
        return try {
            preliminarySubjectDao.updatePreliminarySubject(subject)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating preliminary subject: ${e.message}")
            false
        }
    }
    
    /**
     * Delete all preliminary subjects
     */
    suspend fun deleteAllSubjects() {
        try {
            preliminarySubjectDao.deleteAllPreliminarySubjects()
        } catch (e: Exception) {
            Timber.e(e, "Error deleting all preliminary subjects: ${e.message}")
            throw e
        }
    }
    
    /**
     * Checks if a preliminary subject exists
     */
    suspend fun subjectExists(subjectId: Long): Boolean {
        return try {
            val subject = preliminarySubjectDao.getPreliminarySubjectById(subjectId).first()
            subject != null
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get preliminary subjects flow for combining
     */
    fun getPreliminarySubjectsFlow(): Flow<List<PreliminarySubjectEntity>> {
        return preliminarySubjectDao.getAllPreliminarySubjects()
    }
    
    /**
     * Create a fallback preliminary subject when one is not found
     */
    private fun createFallbackPreliminarySubject(subjectId: Long): SubjectEntity {
        val subjectName = when (subjectId) {
            1L -> "History"
            2L -> "Geography"
            3L -> "Polity"
            4L -> "Economy"
            5L -> "Environment"
            6L -> "Science & Technology"
            else -> "Preliminary Subject $subjectId"
        }
        
        val description = when (subjectId) {
            1L -> "Indian History and Culture"
            2L -> "Indian and World Geography"
            3L -> "Indian Polity and Governance"
            4L -> "Indian Economy and Development"
            5L -> "Environment and Ecology"
            6L -> "Science and Technology"
            else -> "Preliminary Subject"
        }
        
        return SubjectEntity(
            subjectId = subjectId,
            name = subjectName,
            description = description,
            type = SubjectType.PRELIMINARY,
            iconUrl = null,
            totalTopics = 0,
            completedTopics = 0,
            orderIndex = subjectId.toInt(),
            paperCode = "GS-P1-${subjectName.take(3).uppercase()}",
            examType = "GS"
        )
    }
    
    /**
     * Populate the default preliminary subjects in the database
     */
    suspend fun populatePreliminarySubjects(): Int {
        var createdCount = 0
        val subjects = listOf(
            PreliminarySubjectEntity(
                preliminarySubjectId = 1L,
                name = "History",
                description = "Indian History and Culture",
                paperCode = "GS-P1-HIS",
                examType = "GS",
                syllabus = null,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 1
            ),
            PreliminarySubjectEntity(
                preliminarySubjectId = 2L,
                name = "Geography",
                description = "Indian and World Geography",
                paperCode = "GS-P1-GEO",
                examType = "GS",
                syllabus = null,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 2
            ),
            PreliminarySubjectEntity(
                preliminarySubjectId = 3L,
                name = "Polity",
                description = "Indian Polity and Governance",
                paperCode = "GS-P1-POL",
                examType = "GS",
                syllabus = null,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 3
            ),
            PreliminarySubjectEntity(
                preliminarySubjectId = 4L,
                name = "Economy",
                description = "Indian Economy and Development",
                paperCode = "GS-P1-ECO",
                examType = "GS",
                syllabus = null,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 4
            ),
            PreliminarySubjectEntity(
                preliminarySubjectId = 5L,
                name = "Environment",
                description = "Environment and Ecology",
                paperCode = "GS-P1-ENV",
                examType = "GS",
                syllabus = null,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 5
            ),
            PreliminarySubjectEntity(
                preliminarySubjectId = 6L,
                name = "Science & Technology",
                description = "Science and Technology",
                paperCode = "GS-P1-SCI",
                examType = "GS",
                syllabus = null,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 6
            )
        )

        try {
            // Get existing preliminary subjects to avoid duplicates
            val existingSubjects = preliminarySubjectDao.getAllPreliminarySubjects().first()
            val existingIds = existingSubjects.map { it.preliminarySubjectId }

            subjects.forEach { subject ->
                if (subject.preliminarySubjectId !in existingIds) {
                    try {
                        preliminarySubjectDao.insertPreliminarySubject(subject)
                        createdCount++
                        Timber.d("Created preliminary subject: ${subject.name}")
                    } catch (e: Exception) {
                        Timber.e(e, "Error creating preliminary subject ${subject.name}: ${e.message}")
                    }
                } else {
                    Timber.d("Preliminary subject already exists: ${subject.name}")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error populating preliminary syllabus: ${e.message}")
        }
        return createdCount
    }
}