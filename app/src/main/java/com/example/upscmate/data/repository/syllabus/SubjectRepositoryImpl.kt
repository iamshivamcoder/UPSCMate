package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.relations.SubjectWithTopics
import com.example.upscmate.data.model.syllabus.SubjectType
import com.example.upscmate.util.syllabus.SyllabusJsonLoader
import dagger.Lazy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val preliminarySubjectDao: PreliminarySubjectDao,
    private val mainsSubjectDao: MainsSubjectDao,
    private val optionalSubjectDao: OptionalSubjectDao,
    private val syllabusJsonLoader: Lazy<SyllabusJsonLoader>,
    private val topicRepository: Lazy<TopicRepository>
) : SubjectRepository {

    override fun getAllSubjects(): Flow<List<SubjectEntity>> {
        return combine(
            preliminarySubjectDao.getAllPreliminarySubjects(),
            mainsSubjectDao.getAllMainsSubjects(),
            optionalSubjectDao.getAllOptionalSubjects()
        ) { preliminary, mains, optional ->
            // Map preliminary subjects
            val preliminarySubjects = preliminary.map { prelim ->
                SubjectEntity(
                    subjectId = prelim.preliminarySubjectId,
                    name = prelim.name,
                    description = prelim.description,
                    type = SubjectType.PRELIMINARY,
                    iconUrl = prelim.iconUrl,
                    totalTopics = prelim.totalTopics ?: 0,
                    completedTopics = prelim.completedTopics ?: 0,
                    orderIndex = prelim.orderIndex,
                    paperCode = prelim.paperCode,
                    examType = prelim.examType,
                    syllabus = prelim.syllabus
                )
            }
            
            // Map mains subjects
            val mainsSubjects = mains.map { main ->
                SubjectEntity(
                    subjectId = main.mainsSubjectId,
                    name = main.name,
                    description = main.description,
                    type = SubjectType.MAINS,
                    iconUrl = main.iconUrl,
                    totalTopics = main.totalSections ?: 0,
                    completedTopics = main.completedSections ?: 0,
                    orderIndex = main.orderIndex,
                    paperCode = main.paperCode,
                    examType = main.paperType,
                    syllabus = main.syllabus,
                    totalSections = main.totalSections,
                    completedSections = main.completedSections,
                    totalMarks = main.totalMarks ?: 0,
                    duration = main.duration ?: 0
                )
            }
            
            // Map optional subjects
            val optionalSubjects = optional.map { opt ->
                SubjectEntity(
                    subjectId = opt.optionalSubjectId,
                    name = opt.name,
                    description = opt.description,
                    type = SubjectType.OPTIONAL,
                    iconUrl = opt.iconUrl,
                    totalTopics = opt.totalTopics ?: 0,
                    completedTopics = opt.completedTopics ?: 0,
                    orderIndex = opt.orderIndex,
                    paperCode = opt.code,
                    difficulty = opt.difficulty,
                    popularity = opt.popularity,
                    paperOneSyllabus = opt.paperOneSyllabus,
                    paperTwoSyllabus = opt.paperTwoSyllabus
                )
            }
            
            // Combine all subjects and sort by ID to maintain order
            (preliminarySubjects + mainsSubjects + optionalSubjects).sortedBy { it.subjectId }
        }
    }

    override suspend fun getSubjectById(subjectId: Long): SubjectEntity? {
        // Map to appropriate subject type based on ID range
        return try {
            when (subjectId) {
                in 1L..10L -> {
                    // Preliminary subjects (IDs 1-10)
                    val prelimSubject = preliminarySubjectDao.getPreliminarySubjectById(subjectId)
                        .first()
                    SubjectEntity(
                        subjectId = prelimSubject.preliminarySubjectId,
                        name = prelimSubject.name,
                        description = prelimSubject.description,
                        type = SubjectType.PRELIMINARY,
                        iconUrl = prelimSubject.iconUrl,
                        totalTopics = prelimSubject.totalTopics ?: 0,
                        completedTopics = prelimSubject.completedTopics ?: 0,
                        orderIndex = prelimSubject.orderIndex,
                        paperCode = prelimSubject.paperCode,
                        examType = prelimSubject.examType,
                        syllabus = prelimSubject.syllabus
                    )
                }
                in 11L..15L -> {
                    // Mains subjects (IDs 11-15)
                    val mainsSubject = mainsSubjectDao.getMainsSubjectById(subjectId)
                        .first()
                    SubjectEntity(
                        subjectId = mainsSubject.mainsSubjectId,
                        name = mainsSubject.name,
                        description = mainsSubject.description,
                        type = SubjectType.MAINS,
                        iconUrl = mainsSubject.iconUrl,
                        totalTopics = mainsSubject.totalSections ?: 0,
                        completedTopics = mainsSubject.completedSections ?: 0,
                        orderIndex = mainsSubject.orderIndex,
                        paperCode = mainsSubject.paperCode,
                        examType = mainsSubject.paperType,
                        syllabus = mainsSubject.syllabus,
                        totalSections = mainsSubject.totalSections,
                        completedSections = mainsSubject.completedSections,
                        totalMarks = mainsSubject.totalMarks ?: 0,
                        duration = mainsSubject.duration ?: 0
                    )
                }
                in 21L..30L -> {
                    // Optional subjects (IDs 21-30)
                    val optionalSubject = optionalSubjectDao.getOptionalSubjectById(subjectId)
                        .first()
                    SubjectEntity(
                        subjectId = optionalSubject.optionalSubjectId,
                        name = optionalSubject.name,
                        description = optionalSubject.description,
                        type = SubjectType.OPTIONAL,
                        iconUrl = optionalSubject.iconUrl,
                        totalTopics = optionalSubject.totalTopics ?: 0,
                        completedTopics = optionalSubject.completedTopics ?: 0,
                        orderIndex = optionalSubject.orderIndex,
                        paperCode = optionalSubject.code,
                        difficulty = optionalSubject.difficulty,
                        popularity = optionalSubject.popularity,
                        paperOneSyllabus = optionalSubject.paperOneSyllabus,
                        paperTwoSyllabus = optionalSubject.paperTwoSyllabus
                    )
                }
                else -> null
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting subject $subjectId: ${e.message}")
            null
        }
    }

    override suspend fun getSubjectByName(name: String): SubjectEntity? =
        subjectDao.getSubjectByName(name)

    override fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics> =
        subjectDao.getSubjectWithTopics(subjectId)

    override fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>> =
        subjectDao.getAllSubjectsWithTopics()

    override suspend fun insertSubject(subject: SubjectEntity): Long =
        subjectDao.insertSubject(subject)

    override suspend fun updateSubject(subject: SubjectEntity) =
        subjectDao.updateSubject(subject)

    override suspend fun deleteSubject(subject: SubjectEntity) =
        subjectDao.deleteSubject(subject)

    override suspend fun deleteAllSubjects() {
        try {
            Timber.d("Deleting all subjects")
            preliminarySubjectDao.deleteAllPreliminarySubjects()
            mainsSubjectDao.deleteAllMainsSubjects()
            optionalSubjectDao.deleteAllOptionalSubjects()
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
        var createdCount = 0
        val subjects = listOf(
            SubjectEntity(
                subjectId = 1L,
                name = "History",
                description = "Indian History and Culture",
                type = SubjectType.PRELIMINARY,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 1,
                paperCode = "GS-P1-HIS",
                examType = "GS"
            ),
            SubjectEntity(
                subjectId = 2L,
                name = "Geography",
                description = "Indian and World Geography",
                type = SubjectType.PRELIMINARY,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 2,
                paperCode = "GS-P1-GEO",
                examType = "GS"
            ),
            SubjectEntity(
                subjectId = 3L,
                name = "Polity",
                description = "Indian Polity and Governance",
                type = SubjectType.PRELIMINARY,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 3,
                paperCode = "GS-P1-POL",
                examType = "GS"
            ),
            SubjectEntity(
                subjectId = 4L,
                name = "Economy",
                description = "Indian Economy and Development",
                type = SubjectType.PRELIMINARY,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 4,
                paperCode = "GS-P1-ECO",
                examType = "GS"
            ),
            SubjectEntity(
                subjectId = 5L,
                name = "Environment",
                description = "Environment and Ecology",
                type = SubjectType.PRELIMINARY,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 5,
                paperCode = "GS-P1-ENV",
                examType = "GS"
            ),
            SubjectEntity(
                subjectId = 6L,
                name = "Science & Technology",
                description = "Science and Technology",
                type = SubjectType.PRELIMINARY,
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 6,
                paperCode = "GS-P1-SCI",
                examType = "GS"
            )
        )

        try {
            // Get existing preliminary subjects to avoid duplicates
            val existingSubjects = preliminarySubjectDao.getAllPreliminarySubjects().first()
            val existingIds = existingSubjects.map { it.preliminarySubjectId }

            subjects.forEach { subject ->
                if (subject.subjectId !in existingIds) {
                    try {
                        val prelimSubject = com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity(
                            preliminarySubjectId = subject.subjectId,
                            name = subject.name,
                            description = subject.description,
                            paperCode = "GS-P1-${subject.name.take(3).uppercase()}",
                            examType = "GS",
                            syllabus = null,
                            iconUrl = subject.iconUrl,
                            totalTopics = 0,
                            completedTopics = 0,
                            orderIndex = subject.orderIndex
                        )
                        preliminarySubjectDao.insertPreliminarySubject(prelimSubject)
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

    override suspend fun populateMainsSyllabus() {
        try {
            val mainsSubjects = listOf(
                com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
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
                    totalMarks = 0,
                    duration = 0
                ),
                com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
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
                    totalMarks = 0,
                    duration = 0
                ),
                com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
                    mainsSubjectId = 13L,
                    name = "General Studies Paper III",
                    description = "Economy, Science & Technology",
                    paperCode = "GS-M3",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 3,
                    totalMarks = 0,
                    duration = 0
                ),
                com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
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
                    totalMarks = 0,
                    duration = 0
                ),
                com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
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
                    totalMarks = 0,
                    duration = 0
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

    override suspend fun populateOptionalSyllabus() {
        try {
            val optionalSubjects = listOf(
                com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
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
                com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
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
            // Don't throw the exception, just log it to prevent app crash
        }
    }

    override suspend fun loadSyllabusFromJson(fileName: String): Int {
        try {
            // First check if we already have subjects in the database
            val hasExistingSubjects = try {
                val preliminaryCount = preliminarySubjectDao.getAllPreliminarySubjects().first().size
                val mainsCount = mainsSubjectDao.getAllMainsSubjects().first().size
                val optionalCount = optionalSubjectDao.getAllOptionalSubjects().first().size
                
                preliminaryCount > 0 || mainsCount > 0 || optionalCount > 0
            } catch (e: Exception) {
                Timber.e(e, "Error checking for existing subjects: ${e.message}")
                false
            }
            
            // Skip loading from JSON if we already have data
            if (hasExistingSubjects) {
                Timber.d("Database already contains subjects, skipping JSON load")
                return 0
            }
            
            Timber.d("Loading syllabus data from JSON: $fileName")
            
            // Load the syllabus data from JSON
            val syllabusData = syllabusJsonLoader.get().loadSyllabusData(fileName) ?: return 0
            
            // Convert to database entities
            val (subjects, topics) = syllabusJsonLoader.get().convertToEntities(syllabusData)
            
            // Store subjects in database - guarantee unique IDs
            var insertedCount = 0
            subjects.forEach { subject ->
                try {
                    // Ensure consistent ID generation for subjects
                    // Verify ID doesn't already exist
                    var subjectExists = false
                    when(subject.type) {
                        SubjectType.PRELIMINARY -> {
                            try {
                                val existing = preliminarySubjectDao.getPreliminarySubjectById(subject.subjectId).first()
                                subjectExists = true
                            } catch (e: Exception) {
                                subjectExists = false
                            }
                        }
                        SubjectType.MAINS -> {
                            try {
                                val existing = mainsSubjectDao.getMainsSubjectById(subject.subjectId).first()
                                subjectExists = true
                            } catch (e: Exception) {
                                subjectExists = false
                            }
                        }
                        SubjectType.OPTIONAL -> {
                            try {
                                val existing = optionalSubjectDao.getOptionalSubjectById(subject.subjectId).first()
                                subjectExists = true
                            } catch (e: Exception) {
                                subjectExists = false
                            }
                        }
                    }
                    
                    if (!subjectExists) {
                        // Insert new subject based on type
                        try {
                            when(subject.type) {
                                SubjectType.PRELIMINARY -> {
                                    // Try to avoid UNIQUE constraint violations by making the name and paperCode unique
                                    val uniqueSuffix = "_${System.currentTimeMillis() % 1000}"
                                    val existingNames = preliminarySubjectDao.getAllPreliminarySubjects()
                                        .first().map { it.name }
                                    val existingCodes = preliminarySubjectDao.getAllPreliminarySubjects()
                                        .first().map { it.paperCode }
                                        
                                    // Make sure name is unique
                                    var uniqueName = subject.name
                                    if (existingNames.contains(uniqueName)) {
                                        uniqueName = "${subject.name}$uniqueSuffix"
                                    }
                                    
                                    // Make sure paperCode is unique
                                    var uniqueCode = subject.paperCode ?: "GS-P1-${subject.name.take(3).uppercase()}"
                                    if (existingCodes.contains(uniqueCode)) {
                                        uniqueCode = "${uniqueCode}$uniqueSuffix"
                                    }
                                    
                                    val prelimSubject = com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity(
                                        preliminarySubjectId = subject.subjectId,
                                        name = uniqueName,
                                        description = subject.description,
                                        paperCode = uniqueCode,
                                        examType = subject.examType ?: "GS",
                                        syllabus = null,
                                        iconUrl = subject.iconUrl,
                                        totalTopics = subject.totalTopics,
                                        completedTopics = subject.completedTopics,
                                        orderIndex = subject.orderIndex
                                    )
                                    preliminarySubjectDao.insertPreliminarySubject(prelimSubject)
                                    Timber.d("Inserted prelim subject: ${prelimSubject.name} with ID ${prelimSubject.preliminarySubjectId}")
                                }
                                SubjectType.MAINS -> {
                                    // Similar uniqueness handling for mains subjects
                                    val uniqueSuffix = "_${System.currentTimeMillis() % 1000}"
                                    val existingNames = mainsSubjectDao.getAllMainsSubjects()
                                        .first().map { it.name }
                                    val existingCodes = mainsSubjectDao.getAllMainsSubjects()
                                        .first().map { it.paperCode }
                                        
                                    // Make sure name is unique
                                    var uniqueName = subject.name
                                    if (existingNames.contains(uniqueName)) {
                                        uniqueName = "${subject.name}$uniqueSuffix"
                                    }
                                    
                                    // Make sure paperCode is unique
                                    var uniqueCode = subject.paperCode ?: "GS-M1"
                                    if (existingCodes.contains(uniqueCode)) {
                                        uniqueCode = "${uniqueCode}$uniqueSuffix"
                                    }
                                    
                                    val mainsSubject = com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
                                        mainsSubjectId = subject.subjectId,
                                        name = uniqueName,
                                        description = subject.description,
                                        paperCode = uniqueCode,
                                        paperType = subject.examType ?: "GS",
                                        syllabus = null,
                                        iconUrl = subject.iconUrl,
                                        totalSections = subject.totalTopics,
                                        completedSections = subject.completedTopics,
                                        orderIndex = subject.orderIndex,
                                        totalMarks = subject.totalMarks ?: 0,
                                        duration = subject.duration ?: 0
                                    )
                                    mainsSubjectDao.insertMainsSubject(mainsSubject)
                                    Timber.d("Inserted mains subject: ${mainsSubject.name} with ID ${mainsSubject.mainsSubjectId}")
                                }
                                SubjectType.OPTIONAL -> {
                                    // Similar uniqueness handling for optional subjects
                                    val uniqueSuffix = "_${System.currentTimeMillis() % 1000}"
                                    val existingNames = optionalSubjectDao.getAllOptionalSubjects()
                                        .first().map { it.name }
                                    val existingCodes = optionalSubjectDao.getAllOptionalSubjects()
                                        .first().map { it.code }
                                        
                                    // Make sure name is unique
                                    var uniqueName = subject.name
                                    if (existingNames.contains(uniqueName)) {
                                        uniqueName = "${subject.name}$uniqueSuffix"
                                    }
                                    
                                    // Make sure code is unique
                                    var uniqueCode = subject.paperCode ?: "${subject.name.take(3).uppercase()}-1"
                                    if (existingCodes.contains(uniqueCode)) {
                                        uniqueCode = "${uniqueCode}$uniqueSuffix"
                                    }
                                    
                                    val optionalSubject = com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
                                        optionalSubjectId = subject.subjectId,
                                        name = uniqueName,
                                        description = subject.description,
                                        code = uniqueCode,
                                        difficulty = subject.difficulty ?: 3,
                                        popularity = subject.popularity ?: 0,
                                        paperOneSyllabus = null,
                                        paperTwoSyllabus = null,
                                        iconUrl = subject.iconUrl,
                                        totalTopics = subject.totalTopics,
                                        completedTopics = subject.completedTopics,
                                        orderIndex = subject.orderIndex
                                    )
                                    optionalSubjectDao.insertOptionalSubject(optionalSubject)
                                    Timber.d("Inserted optional subject: ${optionalSubject.name} with ID ${optionalSubject.optionalSubjectId}")
                                }
                            }
                            insertedCount++
                            Timber.d("Inserted subject from JSON: ${subject.name}")
                        } catch (e: Exception) {
                            Timber.e(e, "Error inserting subject ${subject.name}: ${e.message}")
                        }
                        insertedCount++
                        Timber.d("Inserted subject from JSON: ${subject.name}")
                    } else {
                        Timber.d("Subject already exists: ${subject.name}")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error inserting subject ${subject.name}: ${e.message}")
                }
            }
            
            // Store topics in database
            topics.forEach { topic ->
                try {
                    topicRepository.get().insertTopic(topic)
                    Timber.d("Inserted topic from JSON: ${topic.name}")
                } catch (e: Exception) {
                    Timber.e(e, "Error inserting topic ${topic.name}: ${e.message}")
                }
            }
            
            return insertedCount
        } catch (e: Exception) {
            Timber.e(e, "Error loading syllabus from JSON: ${e.message}")
            return 0
        }
    }

    override suspend fun updateSyllabusFromJson(fileName: String): Int {
        try {
            // Load the syllabus data from JSON
            val syllabusData = syllabusJsonLoader.get().loadSyllabusData(fileName) ?: return 0
            
            // Convert to database entities and handle null results
            val convertResult = syllabusJsonLoader.get().convertToEntities(syllabusData)
            val subjects = convertResult.first ?: emptyList()
            val topics = convertResult.second ?: emptyList()
            
            if (subjects.isEmpty()) {
                return 0
            }
            
            var updatedCount = 0
            
            // Update existing subjects
            subjects.forEach { subject ->
                try {
                    // Check if subject exists
                    var subjectExists = false
                    when(subject.type) {
                        SubjectType.PRELIMINARY -> {
                            try {
                                val existing = preliminarySubjectDao.getPreliminarySubjectById(subject.subjectId).first()
                                subjectExists = true
                            } catch (e: Exception) {
                                subjectExists = false
                            }
                        }
                        SubjectType.MAINS -> {
                            try {
                                val existing = mainsSubjectDao.getMainsSubjectById(subject.subjectId).first()
                                subjectExists = true
                            } catch (e: Exception) {
                                subjectExists = false
                            }
                        }
                        SubjectType.OPTIONAL -> {
                            try {
                                val existing = optionalSubjectDao.getOptionalSubjectById(subject.subjectId).first()
                                subjectExists = true
                            } catch (e: Exception) {
                                subjectExists = false
                            }
                        }
                    }
                    
                    if (subjectExists) {
                        // Update existing subject based on type
                        when(subject.type) {
                            SubjectType.PRELIMINARY -> {
                                val updatedSubject = com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity(
                                    preliminarySubjectId = subject.subjectId,
                                    name = subject.name,
                                    description = subject.description,
                                    paperCode = subject.paperCode ?: "GS-P1-${subject.name.take(3).uppercase()}",
                                    examType = subject.examType ?: "GS",
                                    syllabus = null,
                                    iconUrl = subject.iconUrl,
                                    totalTopics = subject.totalTopics,
                                    completedTopics = subject.completedTopics,
                                    orderIndex = subject.orderIndex
                                )
                                preliminarySubjectDao.updatePreliminarySubject(updatedSubject)
                                updatedCount++
                            }
                            SubjectType.MAINS -> {
                                val updatedSubject = com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
                                    mainsSubjectId = subject.subjectId,
                                    name = subject.name,
                                    description = subject.description,
                                    paperCode = subject.paperCode ?: "GS-M1",
                                    paperType = subject.examType ?: "GS",
                                    syllabus = null,
                                    iconUrl = subject.iconUrl,
                                    totalSections = subject.totalTopics,
                                    completedSections = subject.completedTopics,
                                    orderIndex = subject.orderIndex,
                                    totalMarks = subject.totalMarks ?: 0,
                                    duration = subject.duration ?: 0
                                )
                                mainsSubjectDao.updateMainsSubject(updatedSubject)
                                updatedCount++
                            }
                            SubjectType.OPTIONAL -> {
                                val updatedSubject = com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
                                    optionalSubjectId = subject.subjectId,
                                    name = subject.name,
                                    description = subject.description,
                                    code = subject.paperCode ?: "${subject.name.take(3).uppercase()}-1",
                                    difficulty = subject.difficulty ?: 3,
                                    popularity = subject.popularity ?: 0,
                                    paperOneSyllabus = null,
                                    paperTwoSyllabus = null,
                                    iconUrl = subject.iconUrl,
                                    totalTopics = subject.totalTopics,
                                    completedTopics = subject.completedTopics,
                                    orderIndex = subject.orderIndex
                                )
                                optionalSubjectDao.updateOptionalSubject(updatedSubject)
                                updatedCount++
                            }
                        }
                    } else {
                        // Subject doesn't exist, insert it as new
                        when(subject.type) {
                            SubjectType.PRELIMINARY -> {
                                val prelimSubject = com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity(
                                    preliminarySubjectId = subject.subjectId,
                                    name = subject.name,
                                    description = subject.description,
                                    paperCode = subject.paperCode ?: "GS-P1-${subject.name.take(3).uppercase()}",
                                    examType = subject.examType ?: "GS",
                                    syllabus = null,
                                    iconUrl = subject.iconUrl,
                                    totalTopics = subject.totalTopics,
                                    completedTopics = subject.completedTopics,
                                    orderIndex = subject.orderIndex
                                )
                                preliminarySubjectDao.insertPreliminarySubject(prelimSubject)
                                Timber.d("Inserted new preliminary subject: ${subject.name} with ID ${subject.subjectId}")
                                updatedCount++
                            }
                            SubjectType.MAINS -> {
                                val mainsSubject = com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
                                    mainsSubjectId = subject.subjectId,
                                    name = subject.name,
                                    description = subject.description,
                                    paperCode = subject.paperCode ?: "GS-M1",
                                    paperType = subject.examType ?: "GS",
                                    syllabus = null,
                                    iconUrl = subject.iconUrl,
                                    totalSections = subject.totalTopics,
                                    completedSections = subject.completedTopics,
                                    orderIndex = subject.orderIndex,
                                    totalMarks = subject.totalMarks ?: 0,
                                    duration = subject.duration ?: 0
                                )
                                mainsSubjectDao.insertMainsSubject(mainsSubject)
                                Timber.d("Inserted new mains subject: ${subject.name} with ID ${subject.subjectId}")
                                updatedCount++
                            }
                            SubjectType.OPTIONAL -> {
                                val optionalSubject = com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
                                    optionalSubjectId = subject.subjectId,
                                    name = subject.name,
                                    description = subject.description,
                                    code = subject.paperCode ?: "${subject.name.take(3).uppercase()}-1",
                                    difficulty = subject.difficulty ?: 3,
                                    popularity = subject.popularity ?: 0,
                                    paperOneSyllabus = null,
                                    paperTwoSyllabus = null,
                                    iconUrl = subject.iconUrl,
                                    totalTopics = subject.totalTopics,
                                    completedTopics = subject.completedTopics,
                                    orderIndex = subject.orderIndex
                                )
                                optionalSubjectDao.insertOptionalSubject(optionalSubject)
                                Timber.d("Inserted new optional subject: ${subject.name} with ID ${subject.subjectId}")
                                updatedCount++
                            }
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error updating subject ${subject.name}: ${e.message}")
                }
            }
            
            // Update existing topics or insert new ones
            topics.forEach { topic ->
                try {
                    val existingTopic = topicRepository.get().getTopicById(topic.id)
                    if (existingTopic != null) {
                        // Update existing topic but preserve progress and other user data
                        val updatedTopic = topic.copy(
                            prelimsProgress = existingTopic.prelimsProgress,
                            mainsProgress = existingTopic.mainsProgress,
                            status = existingTopic.status,
                            lastStudied = existingTopic.lastStudied,
                            lastStudiedFor = existingTopic.lastStudiedFor,
                            prelimsRevisionCount = existingTopic.prelimsRevisionCount,
                            mainsRevisionCount = existingTopic.mainsRevisionCount
                        )
                        topicRepository.get().updateTopic(updatedTopic)
                        updatedCount++
                        Timber.d("Updated existing topic: ${topic.name} (ID: ${topic.id})")
                    } else {
                        // Insert new topic
                        topicRepository.get().insertTopic(topic)
                        updatedCount++
                        Timber.d("Inserted new topic: ${topic.name} (ID: ${topic.id})")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error updating topic ${topic.name}: ${e.message}")
                }
            }
            
            return updatedCount
        } catch (e: Exception) {
            Timber.e(e, "Error updating syllabus from JSON: ${e.message}")
            throw e
        }
    }
}