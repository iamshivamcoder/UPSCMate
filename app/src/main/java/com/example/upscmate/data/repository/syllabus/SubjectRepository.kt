package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow

interface SubjectRepository {
    // Basic CRUD Operations
    fun getAllSubjects(): Flow<List<SubjectEntity>>
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?
    suspend fun getSubjectByName(name: String): SubjectEntity?
    suspend fun insertSubject(subject: SubjectEntity): Long
    suspend fun updateSubject(subject: SubjectEntity)
    suspend fun deleteSubject(subject: SubjectEntity)
    suspend fun deleteAllSubjects()
    
    // Relationship Queries
    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics>
    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>>
    
    // Progress Tracking
    suspend fun updateSubjectProgress(subjectId: Long)
    suspend fun getSubjectProgress(subjectId: Long): Float
    
    // Syllabus Management
    suspend fun populateUPSCSyllabus(): Int
    suspend fun populateMainsSyllabus()
    suspend fun populateOptionalSyllabus()
    suspend fun populateMainsGSISyllabus()
    /**
    * Ensures that all required optional subjects exist in the database
    * This is a safeguard method to prevent NullPointerExceptions
    */
    suspend fun ensureOptionalSubjectsExist()
    
    /**
    * Ensures that all required mains subjects exist in the database
    * This is a safeguard method to prevent NullPointerExceptions
    */
    suspend fun ensureMainsSubjectsExist()
    
    /**
    * Loads syllabus content from JSON files and stores it in the database
    * @param fileName Name of the JSON file to load
    * @return Number of subjects loaded
    */
    suspend fun loadSyllabusFromJson(fileName: String): Int
    
    /**
    * Updates existing syllabus with content from JSON
    * @param fileName Name of the JSON file to update from
    * @return Number of entities updated
    */
    suspend fun updateSyllabusFromJson(fileName: String): Int
}