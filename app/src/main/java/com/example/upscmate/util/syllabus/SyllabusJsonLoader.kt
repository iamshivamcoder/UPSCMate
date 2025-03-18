package com.example.upscmate.util.syllabus

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.SubjectType
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Utility object for standardized ID generation across the app
 */
object SyllabusIDUtil {
    /**
     * Generates a standardized chapter ID based on the subject ID
     * @param subjectId The subject ID
     * @param chapterIndex The index of the chapter (1-based)
     * @return A unique chapter ID
     */
    fun generateChapterId(subjectId: Long, chapterIndex: Int): Long {
        return subjectId * 1000 + chapterIndex
    }

    /**
     * Generates a standardized topic ID based on the chapter ID
     * @param chapterId The chapter ID
     * @param topicIndex The index of the topic (1-based)
     * @return A unique topic ID
     */
    fun generateTopicId(chapterId: Long, topicIndex: Int): Long {
        return chapterId * 100 + topicIndex
    }

    /**
     * Generates a standardized subtopic ID based on the topic ID
     * @param topicId The topic ID
     * @param subtopicIndex The index of the subtopic (1-based)
     * @return A unique subtopic ID
     */
    fun generateSubtopicId(topicId: Long, subtopicIndex: Int): Long {
        return topicId * 10 + subtopicIndex
    }

    /**
     * Generates a standardized sub-subject ID based on subject ID
     * @param subjectId The subject ID
     * @param subSubjectIndex The index of the sub-subject (1-based)
     * @return A unique sub-subject ID
     */
    fun generateSubSubjectId(subjectId: Long, subSubjectIndex: Int): Long {
        return subjectId * 100 + subSubjectIndex
    }
}

/**
 * Class for managing syllabus data loading and parsing from JSON files
 */
@Singleton
class SyllabusJsonLoader @Inject constructor(
    private val context: Context,
    private val assetManager: SyllabusAssetManager,
    private val syllabusValidator: SyllabusValidator,
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
) {
    // Cache the JSON adapter for better performance
    private val syllabusAdapter: JsonAdapter<SyllabusData> by lazy {
        moshi.adapter(SyllabusData::class.java)
    }
   
    /**
     * Load syllabus data from JSON file
     * @param fileName Name of the JSON file in assets/syllabus directory
     * @return SyllabusData object containing parsed data or null if parsing failed
     */
    suspend fun loadSyllabusData(fileName: String): SyllabusData? {
        return withContext(Dispatchers.IO) {
            try {
                // Find the correct path to the file, searching in subdirectories if needed
                val filePath = assetManager.findSyllabusFile(fileName)

                if (filePath == null) {
                    Timber.e("File not found: $fileName")
                    return@withContext null
                }

                Timber.d("Loading syllabus data from syllabus/$filePath")
                val actualFileName = if (fileName.startsWith("syllabus/")) {
                    fileName.substring("syllabus/".length)
                } else {
                    fileName // Keep subdirectory structure like "preliminary/history_syllabus.json"
                }
               
                // Use buffered reader for efficiency and proper stream handling
                val jsonString = context.assets.open("syllabus/$actualFileName").bufferedReader().use { it.readText() }

                Timber.d("Parsing JSON data from $actualFileName, length: ${jsonString.length}")

                // Use our cached adapter for better performance
                val data = syllabusAdapter.fromJson(jsonString)
                if (data != null) {
                    Timber.d("Successfully parsed syllabus data from $actualFileName: ${data.subjects?.size ?: 0} subjects")
                    
                    // Validate the parsed data
                    val validationResult = syllabusValidator.validate(data)
                    if (!validationResult.isValid) {
                        validationResult.logErrors()
                        Timber.w("Syllabus data from $actualFileName has validation errors, but will still be processed")
                    }
                } else {
                    Timber.e("Failed to parse syllabus data from $actualFileName - data is null")
                }
                return@withContext data
            } catch (e: IOException) {
                Timber.e(e, "IO Error loading syllabus data from $fileName")
                return@withContext null
            } catch (e: JsonDataException) {
                Timber.e(e, "JSON parsing error in syllabus data from $fileName")
                return@withContext null
            } catch (e: Exception) {
                Timber.e(e, "Error parsing syllabus data from $fileName")
                return@withContext null
            }
        }
    }

    /**
     * Convert syllabus data to database entities for storage with validation
     */
    suspend fun convertToEntities(syllabusData: SyllabusData): Pair<List<SubjectEntity>, List<TopicEntity>> {
        return withContext(Dispatchers.Default) {
            // Validate data before converting to entities
            val validationResult = syllabusValidator.validate(syllabusData)
            if (!validationResult.isValid) {
                validationResult.logErrors()
                Timber.w("Converting syllabus data with validation errors. Some content may be missing.")
            }
            
            val subjects = ArrayList<SubjectEntity>(syllabusData.subjects.size)
            val topics = ArrayList<TopicEntity>(syllabusData.subjects.size * 20) // Pre-allocate for better performance
            
            // Create subject ID lookup map for faster resolution
            val subjectIdMap = createSubjectIdMap()

            syllabusData.subjects.forEach { subjectData ->
                try {
                    // Validate required fields
                    requireNotNull(subjectData.id) { "Subject ID is required" }
                    requireNotNull(subjectData.name) { "Subject name is required" }
                    requireNotNull(subjectData.type) { "Subject type is required" }

                    Timber.d("Loading subject: ${subjectData.name} (${subjectData.id}) of type ${subjectData.type}")

                    // Lookup subject ID from map for better performance instead of the when statement
                    val subjectId = subjectIdMap[subjectData.id.lowercase()] ?: when {
                        subjectData.type.equals("PRELIMINARY", ignoreCase = true) -> 9L // fallback
                        subjectData.type.equals("MAINS", ignoreCase = true) -> 16L // fallback
                        else -> 23L // fallback
                    }

                    Timber.d("Mapped subject ID '${subjectData.id}' to database ID $subjectId for subject ${subjectData.name}")

                    // Calculate total topics - combining into a single pass for better performance
                    val totalTopics = calculateTotalTopics(subjectData)

                    val subject = SubjectEntity(
                        subjectId = subjectId,
                        name = subjectData.name,
                        description = subjectData.description,
                        type = SubjectType.valueOf(subjectData.type),
                        iconUrl = subjectData.iconUrl,
                        totalTopics = totalTopics,
                        completedTopics = 0,
                        orderIndex = subjectData.orderIndex ?: 0,
                        paperCode = subjectData.paperCode,
                        examType = subjectData.examType,
                        totalMarks = subjectData.totalMarks,
                        duration = subjectData.duration
                    )

                    subjects.add(subject)

                    // Process the topics based on structure (subSubjects or direct chapters)
                    processSubjectTopics(subjectData, subjectId, topics)
                    
                } catch (e: Exception) {
                    Timber.e(e, "Error processing subject ${subjectData.id}: ${e.message}")
                }
            }

            Timber.d("Converted to entities: ${subjects.size} subjects, ${topics.size} topics")
            Pair(subjects, topics)
        }
    }
   
    /**
     * Creates a lookup map for subject IDs for faster resolution
     */
    private fun createSubjectIdMap(): Map<String, Long> {
        return mapOf(
            "history" to 1L,
            "geography" to 2L,
            "polity" to 3L,
            "economy" to 4L,
            "environment" to 5L,
            "science_tech" to 6L,
            "current_affairs" to 7L,
            "csat" to 8L,
            "gs_paper1" to 11L,
            "gs_paper2" to 12L,
            "gs_paper3" to 13L,
            "gs_paper4" to 14L,
            "essay" to 15L,
            "psychology_1" to 21L,
            "psychology_2" to 22L
        )
    }
   
    /**
     * Calculates the total number of topics in a subject
     */
    private fun calculateTotalTopics(subjectData: SubjectData): Int {
        // Handle both direct chapters and subSubjects with a more efficient approach
        return if (subjectData.subSubjects != null && subjectData.subSubjects.isNotEmpty()) {
            subjectData.subSubjects.sumOf { subSubject ->
                subSubject.chapters.sumOf { chapter -> chapter.topics.size }
            }
        } else {
            subjectData.chapters?.sumOf { it.topics.size } ?: 0
        }
    }
   
    /**
     * Process topics for a subject based on its structure
     */
    private fun processSubjectTopics(
        subjectData: SubjectData,
        subjectId: Long,
        topics: MutableList<TopicEntity>
    ) {
        if (subjectData.subSubjects != null && subjectData.subSubjects.isNotEmpty()) {
            // Process subSubjects structure
            processSubSubjectStructure(subjectData, subjectId, topics)
        } else {
            // Process standard chapter structure
            processChapterStructure(subjectData, subjectId, topics)
        }
    }
   
    /**
     * Process topics that are organized in a subSubject structure
     */
    private fun processSubSubjectStructure(
        subjectData: SubjectData,
        subjectId: Long,
        topics: MutableList<TopicEntity>
    ) {
        Timber.d("Processing ${subjectData.subSubjects?.size} subSubjects for ${subjectData.name}")
       
        subjectData.subSubjects?.forEachIndexed { subSubjectIndex, subSubjectData ->
            val subSubjectId = SyllabusIDUtil.generateSubSubjectId(subjectId, subSubjectIndex + 1)
            
            // Create subSubject as Level 1 topic
            val subSubjectTopic = TopicEntity(
                id = subSubjectId,
                subjectId = subjectId,
                name = subSubjectData.name,
                description = subSubjectData.description,
                importance = subSubjectData.importance ?: 3,
                status = TopicStatus.NOT_STARTED,
                level = 1, // SubSubject level
                parentId = null // Level 1 items must have null parentId
            )
            topics.add(subSubjectTopic)
            
            // Process chapters within this subSubject
            subSubjectData.chapters.forEachIndexed { chapterIndex, chapterData ->
                val chapterId = SyllabusIDUtil.generateChapterId(subSubjectId, chapterIndex + 1)
                
                // Create chapter as Level 2 topic
                val chapter = TopicEntity(
                    id = chapterId,
                    subjectId = subjectId,
                    name = chapterData.name,
                    description = chapterData.description,
                    importance = chapterData.importance ?: 3,
                    status = TopicStatus.NOT_STARTED,
                    level = 2, // Chapter level
                    parentId = subSubjectId // Parent is the subSubject
                )
                topics.add(chapter)
                
                // Process topics in this chapter
                processChapterTopics(chapterData, subjectId, chapterId, topics, 3)
            }
        }
    }
   
    /**
     * Process topics that are organized in a standard chapter structure
     */
    private fun processChapterStructure(
        subjectData: SubjectData,
        subjectId: Long,
        topics: MutableList<TopicEntity>
    ) {
        subjectData.chapters?.forEachIndexed { chapterIndex, chapterData ->
            val chapterId = SyllabusIDUtil.generateChapterId(subjectId, chapterIndex + 1)
            
            // Create chapter as Level 1 topic
            val chapter = TopicEntity(
                id = chapterId,
                subjectId = subjectId,
                name = chapterData.name,
                description = chapterData.description,
                importance = chapterData.importance ?: 3,
                status = TopicStatus.NOT_STARTED,
                level = 1, // Chapter level
                parentId = null // Top-level chapters must have null parentId
            )
            topics.add(chapter)
            
            // Process topics in this chapter
            processChapterTopics(chapterData, subjectId, chapterId, topics, 2)
        }
    }
   
    /**
     * Process topics within a chapter
     * @param chapterData The chapter data
     * @param subjectId The subject ID
     * @param chapterId The chapter ID
     * @param topics Mutable list to add topics to
     * @param topicLevel The level for topics in this chapter
     */
    private fun processChapterTopics(
        chapterData: ChapterData,
        subjectId: Long,
        chapterId: Long,
        topics: MutableList<TopicEntity>,
        topicLevel: Int
    ) {
        chapterData.topics.forEachIndexed { topicIndex, topicData ->
            val topicId = SyllabusIDUtil.generateTopicId(chapterId, topicIndex + 1)
            
            // Create topic entity
            val topic = TopicEntity(
                id = topicId,
                subjectId = subjectId,
                name = topicData.name,
                description = topicData.description,
                importance = topicData.importance ?: 3,
                status = TopicStatus.NOT_STARTED,
                level = topicLevel, // Topic level depends on hierarchy
                parentId = chapterId // Parent is the chapter
            )
            topics.add(topic)
            
            // Process subtopics
            topicData.subtopics?.forEachIndexed { subtopicIndex, subtopicData ->
                val subtopicId = SyllabusIDUtil.generateSubtopicId(topicId, subtopicIndex + 1)
                
                // Create subtopic entity
                val subtopic = TopicEntity(
                    id = subtopicId,
                    subjectId = subjectId,
                    name = subtopicData.name,
                    description = subtopicData.description,
                    importance = 3, // Default importance
                    status = TopicStatus.NOT_STARTED,
                    level = topicLevel + 1, // Subtopic level is one higher than topic
                    parentId = topicId // Parent is the topic
                )
                topics.add(subtopic)
            }
        }
    }
    
    /**
     * Validate a syllabus file against the schema
     */
    suspend fun validateSyllabusFile(fileName: String): SyllabusValidator.ValidationResult {
        val syllabusData = loadSyllabusData(fileName)
        return syllabusData?.let { syllabusValidator.validate(it) } ?: SyllabusValidator.ValidationResult.invalid(
            listOf(
                SyllabusValidator.ValidationError(
                    message = "Failed to load syllabus data from $fileName",
                    path = "root",
                    errorType = SyllabusValidator.ValidationError.ErrorType.MISSING_REQUIRED_FIELD
                )
            )
        )
    }
}

/**
 * Responsible for initializing syllabus data from JSON files
 */
@Singleton
class SyllabusInitializer @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val topicRepository: TopicRepository,
    private val syllabusJsonLoader: SyllabusJsonLoader,
    @Named("syllabusPrefs") private val syllabusPrefs: SharedPreferences
) {
    companion object {
        private const val TAG = "SyllabusInitializer"
        private const val KEY_SYLLABUS_VERSION = "syllabus_version"
        private const val KEY_SYLLABUS_INITIALIZED = "syllabus_initialized"
        private const val KEY_SYLLABUS_VALIDATED = "syllabus_validated"
        private const val CURRENT_VERSION = "1.0.0"
        
        // Centralized list of syllabus files to avoid duplication
        val SYLLABUS_FILES = listOf(
            "history_syllabus.json",
            "geography_syllabus.json",
            "polity_syllabus.json",
            "economy_syllabus.json",
            "environment_syllabus.json",
            "science_tech_syllabus.json",
            "prelims_gs_syllabus.json",
            "csat_syllabus.json",
            "gs_paper1_syllabus.json",
            "gs_paper2_syllabus.json",
            "gs_paper3_syllabus.json",
            "gs_paper4_syllabus.json",
            "essay_syllabus.json",
            "governance_syllabus.json",  
            "optional_subjects_syllabus.json",
            "psychology_paper1_syllabus.json",
            "psychology_paper2_syllabus.json"
        )
    }

    /**
     * Initialize or update the syllabus data from JSON files
     * @param forceReload If true, forces reinitialization regardless of current state
     * @param isUpdate If true, updates existing data instead of reloading
     * @return true if initialization/update was performed, false if it was skipped
     */
    suspend fun initializeSyllabusIfNeeded(
        forceReload: Boolean = true,
        isUpdate: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        if (!forceReload) {
            val initialized = syllabusPrefs.getBoolean(KEY_SYLLABUS_INITIALIZED, false)
            val version = syllabusPrefs.getString(KEY_SYLLABUS_VERSION, null)
            if (initialized && version == CURRENT_VERSION) {
                Timber.d("Syllabus already initialized with version $version")
                return@withContext false
            }
        }

        try {
            // Clear previous initialization flag if needed
            if (!isUpdate) {
                syllabusPrefs.edit()
                    .putBoolean(KEY_SYLLABUS_INITIALIZED, false)
                    .apply()

                Timber.d("Initializing syllabus data from JSON...")

                // Ensure all subject references exist before loading topics
                topicRepository.ensureSubjectsInMainTable()
            } else {
                Timber.d("Updating syllabus data from JSON...")
            }

            // First validate all syllabus files
            val validationResults = validateAllSyllabusFiles()
            val allValid = validationResults.all { it.second.isValid }
            
            if (!allValid) {
                Timber.w("Some syllabus files have validation errors. Please check the logs.")
                // We'll continue anyway but log the errors
                validationResults.filter { !it.second.isValid }.forEach { (fileName, result) ->
                    Timber.w("File $fileName has ${result.errors.size} validation errors")
                    result.logErrors()
                }
            }

            var totalLoaded = 0

            // Process each file
            for (fileName in SYLLABUS_FILES) {
                try {
                    val count = if (isUpdate) {
                        subjectRepository.updateSyllabusFromJson(fileName)
                    } else {
                        subjectRepository.loadSyllabusFromJson(fileName)
                    }
                    Timber.d("${if (isUpdate) "Updated" else "Loaded"} $count subjects from $fileName")
                    totalLoaded += count
                } catch (e: Exception) {
                    Timber.e(e, "Error processing $fileName: ${e.message}")
                }
            }

            // Mark as initialized with current version
            syllabusPrefs.edit()
                .putBoolean(KEY_SYLLABUS_INITIALIZED, true)
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .putBoolean(KEY_SYLLABUS_VALIDATED, allValid)
                .apply()

            Timber.d("Total subjects ${if (isUpdate) "updated" else "loaded"}: $totalLoaded")
            return@withContext true
        } catch (e: Exception) {
            Timber.e(e, "Error ${if (isUpdate) "updating" else "initializing"} syllabus data")
            throw e
        }
    }

    /**
     * Updates the syllabus data from JSON files, regardless of initialization status
     * @return Number of subjects updated
     */
    suspend fun updateSyllabusData(): Int = withContext(Dispatchers.IO) {
        var totalUpdated = 0

        try {
            // Validate all files before updating
            val validationResults = validateAllSyllabusFiles()
            val allValid = validationResults.all { it.second.isValid }
            
            if (!allValid) {
                Timber.w("Some syllabus files have validation errors. Updates may not be complete.")
                validationResults.filter { !it.second.isValid }.forEach { (fileName, result) ->
                    Timber.w("File $fileName has ${result.errors.size} validation errors")
                }
            }
            
            // Use the centralized list of files for consistency
            for (fileName in SYLLABUS_FILES) {
                try {
                    val updated = subjectRepository.updateSyllabusFromJson(fileName)
                    Timber.d("Updated $updated entities from $fileName")
                    totalUpdated += updated
                } catch (e: Exception) {
                    Timber.e(e, "Error updating $fileName: ${e.message}")
                }
            }

            // Update version even if already initialized
            syllabusPrefs.edit()
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .putBoolean(KEY_SYLLABUS_VALIDATED, allValid)
                .apply()

            return@withContext totalUpdated
        } catch (e: Exception) {
            Timber.e(e, "Error updating syllabus data")
            throw e
        }
    }
    
    /**
     * Validates all syllabus files and returns the results
     */
    suspend fun validateAllSyllabusFiles(): List<Pair<String, SyllabusValidator.ValidationResult>> {
        return withContext(Dispatchers.IO) {
            val results = mutableListOf<Pair<String, SyllabusValidator.ValidationResult>>()
            
            for (fileName in SYLLABUS_FILES) {
                try {
                    Timber.d("Validating $fileName")
                    val result = syllabusJsonLoader.validateSyllabusFile(fileName)
                    results.add(fileName to result)
                    
                    if (!result.isValid) {
                        Timber.w("$fileName has ${result.errors.size} validation errors")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error validating $fileName")
                    results.add(fileName to SyllabusValidator.ValidationResult.invalid(
                        listOf(
                            SyllabusValidator.ValidationError(
                                message = "Exception during validation: ${e.message}",
                                path = "root",
                                errorType = SyllabusValidator.ValidationError.ErrorType.INVALID_DATA_FORMAT
                            )
                        )
                    ))
                }
            }
            
            results
        }
    }
}