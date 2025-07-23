package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Main implementation of SubjectRepository that delegates to specialized repositories
 */
@Singleton
class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicRepository: TopicRepository
) : SubjectRepository {

    override fun getAllSubjects(): Flow<List<SubjectEntity>> {
        return subjectDao.getAllSubjects()
    }

    override suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
        return subjectDao.getSubjectById(subjectId)
    }

    override suspend fun getSubjectByName(name: String): SubjectEntity? {
        return subjectDao.getSubjectByName(name)
    }

    override fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics> {
        return subjectDao.getSubjectWithTopics(subjectId)
    }

    override fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>> {
        return subjectDao.getAllSubjectsWithTopics()
    }

    override suspend fun insertSubject(subject: SubjectEntity): Long {
        return subjectDao.insertSubject(subject)
    }

    override suspend fun updateSubject(subject: SubjectEntity) {
        subjectDao.updateSubject(subject)
    }

    override suspend fun deleteSubject(subject: SubjectEntity) {
        subjectDao.deleteSubject(subject)
    }

    override suspend fun deleteAllSubjects() {
        subjectDao.deleteAllSubjects()
    }

    override suspend fun updateSubjectProgress(subjectId: Long) {
        try {
            subjectDao.updateCompletedTopicsCount(subjectId)
            subjectDao.updateTotalTopicsCount(subjectId)
        } catch (e: Exception) {
            Timber.e(e, "Error updating subject progress: ${e.message}")
            throw e
        }
    }

    override suspend fun getSubjectProgress(subjectId: Long): Float {
        return try {
            val subject = subjectDao.getSubjectById(subjectId)
            if (subject != null && subject.totalTopics > 0) {
                subject.completedTopics.toFloat() / subject.totalTopics
            } else {
                0f
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting subject progress: ${e.message}")
            0f
        }
    }

    

    override suspend fun populateUPSCSyllabus(): Int {
        // TODO: Implement UPSC syllabus population logic, possibly via syllabusJsonManager
        return 0
    }

    override suspend fun populateMainsSyllabus() {
        // TODO: Implement mains syllabus population logic
    }

    override suspend fun populateOptionalSyllabus() {
        // TODO: Implement optional syllabus population logic
    }

    override suspend fun populateMainsGSISyllabus() {
        // TODO: Implement main GS I syllabus population logic
    }

    override suspend fun ensureOptionalSubjectsExist() {
        // TODO: Implement logic to ensure optional subjects exist
    }

    override suspend fun ensureMainsSubjectsExist() {
        // TODO: Implement logic to ensure mains subjects exist
    }

    override suspend fun loadSyllabusFromJson(fileName: String): Int {
        // TODO: Implement logic to load syllabus from JSON
        return 0
    }

    override suspend fun updateSyllabusFromJson(fileName: String): Int {
        // TODO: Implement logic to update syllabus from JSON
        return 0
    }
}