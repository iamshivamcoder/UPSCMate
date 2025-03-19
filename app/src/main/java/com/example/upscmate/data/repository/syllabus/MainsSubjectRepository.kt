package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.model.syllabus.SubjectType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing mains subjects
 */
@Singleton
class MainsSubjectRepository @Inject constructor(
    private val mainsSubjectDao: MainsSubjectDao
) {
    // Cache for subjects to avoid frequent database queries
    private val subjectCache = mutableMapOf<Long, MainsSubjectEntity>()
    private var allSubjectsCache: List<MainsSubjectEntity>? = null
    private var lastCacheRefreshTime = 0L
    private val CACHE_EXPIRY_MS = 60000L // 1 minute cache expiry

    // Check if cache needs refresh
    private fun shouldRefreshCache(): Boolean {
        val now = System.currentTimeMillis()
        return allSubjectsCache == null || (now - lastCacheRefreshTime > CACHE_EXPIRY_MS)
    }

    // Clear cache when data might be outdated
    private fun invalidateCache() {
        subjectCache.clear()
        allSubjectsCache = null
        lastCacheRefreshTime = 0L
    }

    // Refresh the full subjects cache
    private suspend fun refreshCache() {
        try {
            allSubjectsCache = mainsSubjectDao.getAllMainsSubjects().first()
            lastCacheRefreshTime = System.currentTimeMillis()
            
            // Update individual subject cache entries
            allSubjectsCache?.forEach { subject ->
                subjectCache[subject.mainsSubjectId] = subject
            }
            
            Timber.d("Refreshed mains subject cache with ${allSubjectsCache?.size ?: 0} subjects")
        } catch (e: Exception) {
            Timber.e(e, "Error refreshing subject cache")
        }
    }

    /**
     * Convert mains entities to subject entities
     */
    suspend fun getAllMainsSubjects(): List<SubjectEntity> {
        // Use cached data if available and fresh
        if (shouldRefreshCache()) {
            refreshCache()
        }
        
        return allSubjectsCache?.map { main ->
            SubjectEntity(
                subjectId = main.mainsSubjectId,
                name = main.name,
                description = main.description,
                type = SubjectType.MAINS,
                iconUrl = main.iconUrl,
                totalTopics = main.totalSections,
                completedTopics = main.completedSections,
                orderIndex = main.orderIndex,
                paperCode = main.paperCode,
                examType = main.paperType,
                syllabus = main.syllabus,
                totalSections = main.totalSections,
                completedSections = main.completedSections,
                totalMarks = main.totalMarks,
                duration = main.duration
            )
        } ?: emptyList()
    }
    
    /**
     * Get a mains subject by ID
     */
    suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
        try {
            // First try to ensure the subject exists in the database
            if (subjectId in 11L..15L) {
                // Check if subject needs to be created in database
                val exists = subjectExists(subjectId)
                if (!exists) {
                    Timber.w("Subject $subjectId should exist but doesn't. Creating it.")
                    createMissingMainsSubject(subjectId)
                }
            }
            
            // Check cache first
            val cachedSubject = subjectCache[subjectId]
            
            val mainsSubject = if (cachedSubject != null) {
                cachedSubject
            } else {
                // Query database if not in cache
                val subject = mainsSubjectDao.getMainsSubjectById(subjectId).first()
                if (subject != null) {
                    // Update cache
                    subjectCache[subjectId] = subject
                }
                subject
            }
            
            if (mainsSubject != null) {
                return SubjectEntity(
                    subjectId = mainsSubject.mainsSubjectId,
                    name = mainsSubject.name,
                    description = mainsSubject.description,
                    type = SubjectType.MAINS,
                    iconUrl = mainsSubject.iconUrl,
                    totalTopics = mainsSubject.totalSections,
                    completedTopics = mainsSubject.completedSections,
                    orderIndex = mainsSubject.orderIndex,
                    paperCode = mainsSubject.paperCode,
                    examType = mainsSubject.paperType,
                    syllabus = mainsSubject.syllabus,
                    totalSections = mainsSubject.totalSections,
                    completedSections = mainsSubject.completedSections,
                    totalMarks = mainsSubject.totalMarks,
                    duration = mainsSubject.duration
                )
            } else {
                // Create fallback subject only after we've tried to ensure it exists
                Timber.w("Mains subject with ID $subjectId not found. Creating fallback.")
                return createFallbackMainsSubject(subjectId)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting mains subject $subjectId: ${e.message}")
            // Return fallback
            return createFallbackMainsSubject(subjectId)
        }
    }
    
    /**
     * Insert a mains subject
     */
    suspend fun insertSubject(subject: MainsSubjectEntity): Long {
        return try {
            val id = mainsSubjectDao.insertMainsSubject(subject)
            // Update cache
            subjectCache[subject.mainsSubjectId] = subject
            invalidateCache() // Full cache needs refresh
            subject.mainsSubjectId
        } catch (e: Exception) {
            Timber.e(e, "Error inserting mains subject: ${e.message}")
            -1
        }
    }
    
    /**
     * Update a mains subject
     */
    suspend fun updateSubject(subject: MainsSubjectEntity): Boolean {
        return try {
            mainsSubjectDao.updateMainsSubject(subject)
            // Update cache
            subjectCache[subject.mainsSubjectId] = subject
            invalidateCache() // Full cache needs refresh
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating mains subject: ${e.message}")
            false
        }
    }
    
    /**
     * Delete all mains subjects
     */
    suspend fun deleteAllSubjects() {
        try {
            mainsSubjectDao.deleteAllMainsSubjects()
        } catch (e: Exception) {
            Timber.e(e, "Error deleting all mains subjects: ${e.message}")
            throw e
        }
    }
    
    /**
     * Checks if a mains subject exists
     */
    suspend fun subjectExists(subjectId: Long): Boolean {
        return try {
            val subject = mainsSubjectDao.getMainsSubjectById(subjectId).first()
            subject != null
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get mains subjects flow for combining
     */
    fun getMainsSubjectsFlow(): Flow<List<MainsSubjectEntity>> {
        return mainsSubjectDao.getAllMainsSubjects()
    }
    
    /**
     * Create a fallback mains subject when one is not found
     */
    private fun createFallbackMainsSubject(subjectId: Long): SubjectEntity {
        val subjectName = when (subjectId) {
            11L -> "General Studies Paper I"
            12L -> "General Studies Paper II"
            13L -> "General Studies Paper III"
            14L -> "General Studies Paper IV"
            15L -> "Essay Paper"
            else -> "Mains Subject $subjectId"
        }
        
        val description = when (subjectId) {
            11L -> "Indian Heritage & Culture, History and Geography"
            12L -> "Governance, Constitution & Polity"
            13L -> "Technology, Economic Development, Bio-diversity, Security and Disaster Management"
            14L -> "Ethics, Integrity and Aptitude"
            15L -> "Essay Writing"
            else -> "Mains Subject"
        }
        
        val paperCode = when (subjectId) {
            11L -> "GS-M1"
            12L -> "GS-M2"
            13L -> "GS-M3"
            14L -> "GS-M4"
            15L -> "ESSAY"
            else -> "GS-M${subjectId - 10}"
        }
        
        val paperType = when (subjectId) {
            15L -> "ESSAY"
            else -> "GS"
        }
        
        return SubjectEntity(
            subjectId = subjectId,
            name = subjectName,
            description = description,
            type = SubjectType.MAINS,
            iconUrl = null,
            totalTopics = 0,
            completedTopics = 0,
            orderIndex = subjectId.toInt() - 10,
            paperCode = paperCode,
            examType = paperType,
            syllabus = null,
            totalSections = 0,
            completedSections = 0,
            totalMarks = 250,
            duration = 180
        )
    }
    
    /**
     * Create a missing mains subject in the database 
     */
    suspend fun createMissingMainsSubject(subjectId: Long): Boolean {
        try {
            Timber.w("Attempting to create missing mains subject with ID $subjectId")
            
            // Create subject entity based on ID
            val mainsSubject = when (subjectId) {
                11L -> {
                    MainsSubjectEntity(
                        mainsSubjectId = 11L,
                        name = "General Studies Paper I",
                        description = "Indian Heritage & Culture, History and Geography",
                        paperCode = "GS-M1",
                        paperType = "GS",
                        syllabus = null,
                        iconUrl = null,
                        totalSections = 0,
                        completedSections = 0,
                        orderIndex = 1,
                        totalMarks = 250,
                        duration = 180
                    )
                }
                12L -> {
                    MainsSubjectEntity(
                        mainsSubjectId = 12L,
                        name = "General Studies Paper II",
                        description = "Governance, Constitution & Polity",
                        paperCode = "GS-M2",
                        paperType = "GS",
                        syllabus = null,
                        iconUrl = null,
                        totalSections = 0,
                        completedSections = 0,
                        orderIndex = 2,
                        totalMarks = 250,
                        duration = 180
                    )
                }
                13L -> {
                    Timber.d("Creating GS Paper III subject")
                    MainsSubjectEntity(
                        mainsSubjectId = 13L,
                        name = "General Studies Paper III",
                        description = "Technology, Economic Development, Bio-diversity, Security and Disaster Management",
                        paperCode = "GS-M3",
                        paperType = "GS",
                        syllabus = null,
                        iconUrl = null,
                        totalSections = 6,
                        completedSections = 0,
                        orderIndex = 3,
                        totalMarks = 250,
                        duration = 180
                    )
                }
                14L -> {
                    MainsSubjectEntity(
                        mainsSubjectId = 14L,
                        name = "General Studies Paper IV",
                        description = "Ethics, Integrity and Aptitude",
                        paperCode = "GS-M4",
                        paperType = "GS",
                        syllabus = null,
                        iconUrl = null,
                        totalSections = 0,
                        completedSections = 0,
                        orderIndex = 4,
                        totalMarks = 250,
                        duration = 180
                    )
                }
                15L -> {
                    MainsSubjectEntity(
                        mainsSubjectId = 15L,
                        name = "Essay Paper",
                        description = "Essay Writing",
                        paperCode = "ESSAY",
                        paperType = "ESSAY",
                        syllabus = null,
                        iconUrl = null,
                        totalSections = 0,
                        completedSections = 0,
                        orderIndex = 5,
                        totalMarks = 250,
                        duration = 180
                    )
                }
                else -> {
                    MainsSubjectEntity(
                        mainsSubjectId = subjectId,
                        name = "Mains Subject $subjectId",
                        description = "Mains Subject",
                        paperCode = "GS-M${subjectId - 10}",
                        paperType = "GS",
                        syllabus = null,
                        iconUrl = null,
                        totalSections = 0,
                        completedSections = 0,
                        orderIndex = subjectId.toInt() - 10,
                        totalMarks = 250,
                        duration = 180
                    )
                }
            }
            
            // Insert into database
            mainsSubjectDao.insertMainsSubject(mainsSubject)
            Timber.d("Successfully created missing mains subject: ${mainsSubject.name}")
            return true
        } catch (e: Exception) {
            Timber.e(e, "Failed to create missing mains subject: ${e.message}")
            return false
        }
    }

    /**
     * Ensures that all required mains subjects exist in the database
     */
    suspend fun ensureMainsSubjectsExist() {
        try {
            Timber.d("Checking for required mains subjects...")

            // Get all existing mains subjects
            val allSubjects = mainsSubjectDao.getAllMainsSubjects().first()
            val existingIds = allSubjects.map { it.mainsSubjectId }

            // List of subject IDs that must exist
            val requiredIds = listOf(11L, 12L, 13L, 14L, 15L)

            // Log diagnostic information about existing subjects
            Timber.d("Found ${allSubjects.size} mains subjects: ${existingIds.joinToString()}")

            // Special emphasis on GS Paper III (ID 13)
            if (13L !in existingIds) {
                Timber.w("GS Paper III (ID 13) is missing - creating it with priority")
                val gsPaper3Subject = MainsSubjectEntity(
                    mainsSubjectId = 13L,
                    name = "General Studies Paper III",
                    description = "Technology, Economic Development, Bio-diversity, Security and Disaster Management",
                    paperCode = "GS-M3",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 6,
                    completedSections = 0,
                    orderIndex = 3,
                    totalMarks = 250,
                    duration = 180
                )
                mainsSubjectDao.insertMainsSubject(gsPaper3Subject)
                // Update cache immediately
                subjectCache[13L] = gsPaper3Subject
                Timber.d("Created and cached GS Paper III subject with ID 13")
            }

            // Check each required ID
            for (id in requiredIds) {
                if (id != 13L && id !in existingIds) {  // Skip 13 since we handled it specially
                    Timber.w("Required mains subject with ID $id is missing. Creating it now.")
                    val success = createMissingMainsSubject(id)
                    if (success) {
                        // Update cache with the newly created subject
                        val newSubject = mainsSubjectDao.getMainsSubjectById(id).first()
                        if (newSubject != null) {
                            subjectCache[id] = newSubject
                            Timber.d("Added subject ${newSubject.name} to cache")
                        } else {
                            Timber.e("Failed to retrieve newly created subject with ID $id")
                        }
                    } else {
                        Timber.e("Failed to create missing subject with ID $id")
                    }
                } else if (id != 13L) {  // Skip 13 since we handled it specially
                    Timber.d("Verified mains subject with ID $id exists")
                    
                    // Update cache with existing subject
                    if (subjectCache[id] == null) {
                        val subject = allSubjects.find { it.mainsSubjectId == id }
                        if (subject != null) {
                            subjectCache[id] = subject
                            Timber.d("Added existing subject ${subject.name} to cache")
                        } else {
                            Timber.w("Subject with ID $id exists in database but couldn't be found in allSubjects list!")
                        }
                    }
                }
            }

            // Refresh the full subjects cache
            refreshCache()

            // Double check all required subjects now exist
            val updatedSubjects = mainsSubjectDao.getAllMainsSubjects().first()
            val updatedIds = updatedSubjects.map { it.mainsSubjectId }
            val allRequired = requiredIds.all { it in updatedIds }
            if (allRequired) {
                Timber.d("All required mains subjects exist: ${updatedIds.joinToString()}")
            } else {
                val missing = requiredIds.filter { it !in updatedIds }
                Timber.e("Still missing some required mains subjects: ${missing.joinToString()}")
            }

            Timber.d("Mains subject verification complete.")
        } catch (e: Exception) {
            Timber.e(e, "Error ensuring mains subjects exist: ${e.message}")
        }
    }
    
    /**
     * Populate the default mains subjects in the database
     */
    suspend fun populateMainsSubjects() {
        try {
            val mainsSubjects = listOf(
                MainsSubjectEntity(
                    mainsSubjectId = 11L,
                    name = "General Studies Paper I",
                    description = "Indian Heritage & Culture, History and Geography",
                    paperCode = "GS-M1",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 1,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 12L,
                    name = "General Studies Paper II",
                    description = "Governance, Constitution & Polity",
                    paperCode = "GS-M2",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 2,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 13L,
                    name = "General Studies Paper III",
                    description = "Technology, Economic Development, Bio-diversity, Security and Disaster Management",
                    paperCode = "GS-M3",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 6,
                    completedSections = 0,
                    orderIndex = 3,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 14L,
                    name = "General Studies Paper IV",
                    description = "Ethics, Integrity and Aptitude",
                    paperCode = "GS-M4",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 4,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 15L,
                    name = "Essay Paper",
                    description = "Essay Writing",
                    paperCode = "ESSAY",
                    paperType = "ESSAY",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 5,
                    totalMarks = 250,
                    duration = 180
                )
            )
            
            // Check for existing subjects first before inserting
            val existingSubjects = mainsSubjectDao.getAllMainsSubjects().first()
            val existingIds = existingSubjects.map { it.mainsSubjectId }
            
            mainsSubjects.forEach { subject ->
                if (subject.mainsSubjectId !in existingIds) {
                    try {
                        mainsSubjectDao.insertMainsSubject(subject)
                        Timber.d("Created mains subject: ${subject.name}")
                    } catch (e: Exception) {
                        Timber.e(e, "Error inserting mains subject: ${subject.name}, ${e.message}")
                    }
                } else {
                    Timber.d("Mains subject already exists: ${subject.name}")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error populating Mains syllabus: ${e.message}")
            throw e
        }
    }
}