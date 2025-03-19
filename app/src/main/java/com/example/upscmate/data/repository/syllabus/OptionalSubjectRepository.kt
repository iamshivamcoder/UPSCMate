package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.model.syllabus.SubjectType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing optional subjects
 */
@Singleton
class OptionalSubjectRepository @Inject constructor(
    private val optionalSubjectDao: OptionalSubjectDao
) {
    /**
     * Convert optional entities to subject entities
     */
    suspend fun getAllOptionalSubjects(): List<SubjectEntity> {
        return optionalSubjectDao.getAllOptionalSubjects().first().map { opt ->
            SubjectEntity(
                subjectId = opt.optionalSubjectId,
                name = opt.name,
                description = opt.description,
                type = SubjectType.OPTIONAL,
                iconUrl = opt.iconUrl,
                totalTopics = opt.totalTopics,
                completedTopics = opt.completedTopics,
                orderIndex = opt.orderIndex,
                paperCode = opt.code,
                difficulty = opt.difficulty,
                popularity = opt.popularity,
                paperOneSyllabus = opt.paperOneSyllabus,
                paperTwoSyllabus = opt.paperTwoSyllabus
            )
        }
    }
    
    /**
     * Get an optional subject by ID
     */
    suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
        return try {
            // Try to get optional subject from the database
            val optionalSubject = optionalSubjectDao.getOptionalSubjectById(subjectId).first()
            
            if (optionalSubject != null) {
                SubjectEntity(
                    subjectId = optionalSubject.optionalSubjectId,
                    name = optionalSubject.name,
                    description = optionalSubject.description,
                    type = SubjectType.OPTIONAL,
                    iconUrl = optionalSubject.iconUrl,
                    totalTopics = optionalSubject.totalTopics,
                    completedTopics = optionalSubject.completedTopics,
                    orderIndex = optionalSubject.orderIndex,
                    paperCode = optionalSubject.code,
                    difficulty = optionalSubject.difficulty,
                    popularity = optionalSubject.popularity,
                    paperOneSyllabus = optionalSubject.paperOneSyllabus,
                    paperTwoSyllabus = optionalSubject.paperTwoSyllabus
                )
            } else {
                // Create a fallback subject if the optional subject is missing
                Timber.w("Optional subject with ID $subjectId not found. Creating fallback.")
                
                // Try to auto-repair by creating the missing optional subject
                createMissingOptionalSubject(subjectId)
                
                // Return fallback
                createFallbackOptionalSubject(subjectId)
            }
        } catch (e: Exception) {
            // Handle any exceptions when accessing optional subjects
            Timber.e(e, "Error retrieving optional subject $subjectId. Creating fallback.")
            
            // Try to auto-repair by creating the missing optional subject
            createMissingOptionalSubject(subjectId)
            
            // Return fallback
            createFallbackOptionalSubject(subjectId)
        }
    }
    
    /**
     * Insert an optional subject
     */
    suspend fun insertSubject(subject: OptionalSubjectEntity): Long {
        return try {
            optionalSubjectDao.insertOptionalSubject(subject)
            subject.optionalSubjectId
        } catch (e: Exception) {
            Timber.e(e, "Error inserting optional subject: ${e.message}")
            -1
        }
    }
    
    /**
     * Update an optional subject
     */
    suspend fun updateSubject(subject: OptionalSubjectEntity): Boolean {
        return try {
            optionalSubjectDao.updateOptionalSubject(subject)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating optional subject: ${e.message}")
            false
        }
    }
    
    /**
     * Delete all optional subjects
     */
    suspend fun deleteAllSubjects() {
        try {
            optionalSubjectDao.deleteAllOptionalSubjects()
        } catch (e: Exception) {
            Timber.e(e, "Error deleting all optional subjects: ${e.message}")
            throw e
        }
    }
    
    /**
     * Checks if an optional subject exists
     */
    suspend fun subjectExists(subjectId: Long): Boolean {
        return try {
            val subject = optionalSubjectDao.getOptionalSubjectById(subjectId).first()
            subject != null
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get optional subjects flow for combining
     */
    fun getOptionalSubjectsFlow(): Flow<List<OptionalSubjectEntity>> {
        return optionalSubjectDao.getAllOptionalSubjects()
    }
    
    /**
     * Creates a missing optional subject in the database to repair data integrity issues
     * @param subjectId The ID of the missing optional subject
     * @return Boolean indicating success
     */
    suspend fun createMissingOptionalSubject(subjectId: Long): Boolean {
        try {
            Timber.w("Attempting to create missing optional subject with ID $subjectId")
            
            // Create subject entity based on ID
            val optionalSubject = when (subjectId) {
                21L -> {
                    OptionalSubjectEntity(
                        optionalSubjectId = 21L,
                        name = "Psychology Paper I",
                        description = "Foundations of Psychology",
                        code = "PSY-1",
                        difficulty = 3,
                        popularity = 0,
                        paperOneSyllabus = null, 
                        paperTwoSyllabus = null,
                        iconUrl = null,
                        totalTopics = 0,
                        completedTopics = 0,
                        orderIndex = 1
                    )
                }
                22L -> {
                    OptionalSubjectEntity(
                        optionalSubjectId = 22L,
                        name = "Psychology Paper II",
                        description = "Psychology: Applications and Issues",
                        code = "PSY-2",
                        difficulty = 3,
                        popularity = 0,
                        paperOneSyllabus = null,
                        paperTwoSyllabus = null,
                        iconUrl = null,
                        totalTopics = 0,
                        completedTopics = 0,
                        orderIndex = 2
                    )
                }
                else -> {
                    OptionalSubjectEntity(
                        optionalSubjectId = subjectId,
                        name = "Optional Subject $subjectId",
                        description = "Optional Subject",
                        code = "OPT-${subjectId - 20}",
                        difficulty = 3,
                        popularity = 0,
                        paperOneSyllabus = null,
                        paperTwoSyllabus = null,
                        iconUrl = null,
                        totalTopics = 0,
                        completedTopics = 0,
                        orderIndex = subjectId.toInt() - 20
                    )
                }
            }
            
            // Insert into database
            optionalSubjectDao.insertOptionalSubject(optionalSubject)
            Timber.d("Successfully created missing optional subject: ${optionalSubject.name}")
            return true
        } catch (e: Exception) {
            Timber.e(e, "Failed to create missing optional subject: ${e.message}")
            return false
        }
    }
    
    /**
     * Create a fallback optional subject when one is not found
     */
    private fun createFallbackOptionalSubject(subjectId: Long): SubjectEntity {
        return when (subjectId) {
            21L -> {
                SubjectEntity(
                    subjectId = 21L,
                    name = "Psychology Paper I",
                    description = "Foundations of Psychology",
                    type = SubjectType.OPTIONAL,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = 1,
                    paperCode = "PSY-1",
                    difficulty = 3,
                    popularity = 0
                )
            }
            22L -> {
                SubjectEntity(
                    subjectId = 22L,
                    name = "Psychology Paper II",
                    description = "Psychology: Applications and Issues",
                    type = SubjectType.OPTIONAL,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = 2,
                    paperCode = "PSY-2",
                    difficulty = 3,
                    popularity = 0
                )
            }
            else -> {
                SubjectEntity(
                    subjectId = subjectId,
                    name = "Optional Subject $subjectId",
                    description = "Optional Subject",
                    type = SubjectType.OPTIONAL,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = subjectId.toInt() - 20,
                    paperCode = "OPT-${subjectId - 20}",
                    difficulty = 3,
                    popularity = 0
                )
            }
        }
    }
    
    /**
     * Ensures that all required optional subjects exist in the database
     * This is a safeguard method to prevent NullPointerExceptions
     */
    suspend fun ensureOptionalSubjectsExist() {
        try {
            Timber.d("Checking for required optional subjects...")
            
            // Get all existing optional subjects
            val allSubjects = optionalSubjectDao.getAllOptionalSubjects().first()
            val existingIds = allSubjects.map { it.optionalSubjectId }
            
            // List of subject IDs that must exist
            val requiredIds = listOf(21L, 22L)
            
            // Check each required ID
            for (id in requiredIds) {
                if (id !in existingIds) {
                    Timber.w("Required optional subject with ID $id is missing. Creating it now.")
                    createMissingOptionalSubject(id)
                }
            }
            
            Timber.d("Optional subject verification complete.")
        } catch (e: Exception) {
            Timber.e(e, "Error ensuring optional subjects exist: ${e.message}")
        }
    }
    
    /**
     * Populate the optional subjects in the database
     */
    suspend fun populateOptionalSubjects() {
        try {
            val optionalSubjects = listOf(
                OptionalSubjectEntity(
                    optionalSubjectId = 21L,
                    name = "Psychology Paper I",
                    description = "Foundations of Psychology",
                    code = "PSY-1",
                    difficulty = 3,
                    popularity = 0,
                    paperOneSyllabus = null,
                    paperTwoSyllabus = null,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = 1
                ),
                OptionalSubjectEntity(
                    optionalSubjectId = 22L,
                    name = "Psychology Paper II",
                    description = "Psychology: Applications and Issues",
                    code = "PSY-2",
                    difficulty = 3,
                    popularity = 0,
                    paperOneSyllabus = null,
                    paperTwoSyllabus = null,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = 2
                )
            )

            // Check for existing optional subjects before inserting
            val existingSubjects = optionalSubjectDao.getAllOptionalSubjects().first()
            val existingIds = existingSubjects.map { it.optionalSubjectId }

            optionalSubjects.forEach { subject ->
                if (subject.optionalSubjectId !in existingIds) {
                    try {
                        optionalSubjectDao.insertOptionalSubject(subject)
                        Timber.d("Created optional subject: ${subject.name}")
                    } catch (e: Exception) {
                        Timber.e(e, "Error inserting optional subject: ${subject.name}, ${e.message}")
                    }
                } else {
                    Timber.d("Optional subject already exists: ${subject.name}")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error populating Optional syllabus: ${e.message}")
            throw e
        }
    }
}