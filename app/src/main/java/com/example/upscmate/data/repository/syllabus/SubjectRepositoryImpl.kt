package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.relations.SubjectWithTopics
import com.example.upscmate.data.model.syllabus.SubjectType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Main implementation of SubjectRepository that delegates to specialized repositories
 */
@Singleton
class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val preliminarySubjectRepository: PreliminarySubjectRepository,
    private val mainsSubjectRepository: MainsSubjectRepository,
    private val optionalSubjectRepository: OptionalSubjectRepository,
    private val syllabusJsonManager: SyllabusJsonManager,
    private val topicRepository: TopicRepository
) : SubjectRepository {

    override fun getAllSubjects(): Flow<List<SubjectEntity>> {
        return combine(
            preliminarySubjectRepository.getPreliminarySubjectsFlow(),
            mainsSubjectRepository.getMainsSubjectsFlow(),
            optionalSubjectRepository.getOptionalSubjectsFlow()
        ) { preliminary, mains, optional ->
            val combinedSubjects = mutableListOf<SubjectEntity>()
            
            // Add preliminary subjects
            combinedSubjects.addAll(preliminary.map { prelim ->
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
            })
            
            // Add mains subjects
            combinedSubjects.addAll(mains.map { main ->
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
            })
            
            // Add optional subjects
            combinedSubjects.addAll(optional.map { opt ->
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
            })
            
            // Sort by ID to maintain consistent order
            combinedSubjects.sortedBy { it.subjectId }
        }
    }

    override suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
        // Map to appropriate subject type based on ID range
        return try {
            when (subjectId) {
                in 1L..10L -> {
                    // Delegate to PreliminarySubjectRepository
                    preliminarySubjectRepository.getSubjectById(subjectId)
                }
                in 11L..15L -> {
                    // Delegate to MainsSubjectRepository
                    mainsSubjectRepository.getSubjectById(subjectId)
                }
                in 21L..30L -> {
                    // Delegate to OptionalSubjectRepository
                    optionalSubjectRepository.getSubjectById(subjectId)
                }
                else -> null
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting subject $subjectId: ${e.message}")
            null
        }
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
        try {
            Timber.d("Deleting all subjects")
            preliminarySubjectRepository.deleteAllSubjects()
            mainsSubjectRepository.deleteAllSubjects()
            optionalSubjectRepository.deleteAllSubjects()
            Timber.d("Successfully deleted all subjects")
        } catch (e: Exception) {
            Timber.e(e, "Error deleting all subjects: ${e.message}")
            throw e
        }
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
        return preliminarySubjectRepository.populatePreliminarySubjects()
    }

    override suspend fun populateMainsSyllabus() {
        mainsSubjectRepository.populateMainsSubjects()
    }

    override suspend fun populateOptionalSyllabus() {
        optionalSubjectRepository.populateOptionalSubjects()
    }
    
    override suspend fun ensureOptionalSubjectsExist() {
        optionalSubjectRepository.ensureOptionalSubjectsExist()
    }

    override suspend fun ensureMainsSubjectsExist() {
        mainsSubjectRepository.ensureMainsSubjectsExist()
    }

    override suspend fun populateMainsGSISyllabus() {
        try {
            val existingSubject = subjectDao.getSubjectById(10L)
            if (existingSubject == null) {
                val gs1Subject = SubjectEntity(
                    name = "General Studies Paper I",
                    description = "Indian Heritage & Culture, History and Geography",
                    iconUrl = null,
                    orderIndex = 1,
                    type = SubjectType.MAINS
                )
                subjectDao.insertSubject(gs1Subject)
                Timber.d("Created GS Paper I subject")
            } else {
                Timber.d("GS Paper I subject already exists")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error populating GS Paper I syllabus: ${e.message}")
        }
    }

    override suspend fun loadSyllabusFromJson(fileName: String): Int {
        return syllabusJsonManager.loadSyllabusFromJson(fileName)
    }

    override suspend fun updateSyllabusFromJson(fileName: String): Int {
        return syllabusJsonManager.updateSyllabusFromJson(fileName)
    }
}