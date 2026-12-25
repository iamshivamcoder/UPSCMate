package com.example.upscmate.util.syllabus

import android.content.Context
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.ChapterData
import com.example.upscmate.data.model.syllabus.ContentBlock
import com.example.upscmate.data.model.syllabus.ResourceData
import com.example.upscmate.data.model.syllabus.SubjectData
import com.example.upscmate.data.model.syllabus.SubjectType
import com.example.upscmate.data.model.syllabus.SyllabusData
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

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
    // Cache the JSON adapters for better performance
    private val syllabusAdapter: JsonAdapter<SyllabusData> by lazy {
        moshi.adapter(SyllabusData::class.java)
    }
    private val contentListAdapter: JsonAdapter<List<ContentBlock>> by lazy {
        val type = Types.newParameterizedType(List::class.java, ContentBlock::class.java)
        moshi.adapter(type)
    }
    private val resourceListAdapter: JsonAdapter<List<ResourceData>> by lazy {
        val type = Types.newParameterizedType(List::class.java, ResourceData::class.java)
        moshi.adapter(type)
    }
   
    companion object {
        private const val TAG = "SyllabusJsonLoader"
    }

    /**
     * Load syllabus data from JSON file
     * @param fileName Name of the JSON file in assets/syllabus directory
     * @return SyllabusData object containing parsed data or null if parsing failed
     */
    suspend fun loadSyllabusData(fileName: String): SyllabusData? {
        return withContext(Dispatchers.IO) {
            try {
                Timber.d("Loading syllabus data from: $fileName")
                
                // Clean up the file path - remove "assets/" prefix if present
                val normalizedPath = fileName.let {
                    if (it.startsWith("assets/")) it.substring("assets/".length) else it
                }
                
                // Try to find the file using the asset manager
                var filePath = assetManager.findSyllabusFile(normalizedPath)
                if (filePath == null) {
                    // If not found, try prepending the syllabus/ path
                    filePath = assetManager.findSyllabusFile("syllabus/$normalizedPath")
                }

                if (filePath == null) {
                    Timber.e("Failed to find file $fileName")
                    return@withContext null
                }

                // Read the file content
                try {
                    val jsonString =
                        context.assets.open(filePath).bufferedReader().use { it.readText() }
                    Timber.d("Successfully read syllabus data from $filePath (${jsonString.length} bytes)")

                    try {
                        // Before parsing, try to repair common issues in the JSON data
                        val repairedJson = repairCommonJsonIssues(jsonString)
                        
                        // Use our cached adapter for better performance
                        val data = syllabusAdapter.fromJson(repairedJson)
                        if (data != null) {
                            Timber.d("Parsed syllabus data: ${data.subjects.size} subjects")

                            // Validate the parsed data
                            val validationResult = syllabusValidator.validate(data)
                            if (!validationResult.isValid) {
                                validationResult.logErrors()
                                Timber.w("Syllabus data from $filePath has validation errors, but will still be processed")
                            }

                            return@withContext data
                        } else {
                            Timber.e("Failed to parse syllabus data from $filePath - result is null")
                            return@withContext null
                        }
                    } catch (e: Exception) {
                        // Handle JSON parsing/encoding errors at the individual file level
                        Timber.e(
                            e,
                            "JSON parsing error in syllabus data from $filePath: ${e.message}"
                        )
                        // Try emergency parsing to at least get subject and topic structure
                        return@withContext tryEmergencySyllabusParsing(jsonString, filePath)
                    }
                } catch (e: IOException) {
                    Timber.e(e, "Error reading file $filePath: ${e.message}")
                    return@withContext null
                }
            } catch (e: Exception) {
                Timber.e(e, "Error processing syllabus data from $fileName: ${e.message}")
                return@withContext null
            }
        }
    }

    /**
     * Attempts to repair common issues in syllabus JSON files (e.g., raw string arrays in content)
     */
    private fun repairCommonJsonIssues(jsonString: String): String {
        return try {
            val contentArrayPattern = """"content"\s*:\s*\[\s*"((?:\\.|[^"\\])*)"\s*]""".toRegex()
            contentArrayPattern.replace(jsonString) { match ->
                val stringContent = match.groupValues[1]
                """"content": [{"type": "TEXT", "content": "$stringContent", "metadata": null}]"""
            }
        } catch (e: Exception) {
            Timber.e(e, "Error repairing JSON: ${e.message}")
            jsonString
        }
    }
    
    /**
     * Emergency parsing to extract subjects and topics even if subtopics have issues
     */
    private fun tryEmergencySyllabusParsing(jsonString: String, filePath: String): SyllabusData? {
        return try {
            Timber.w("Attempting emergency syllabus parsing for $filePath")
            
            // Create a more lenient adapter that ignores content blocks
            val lenientAdapter = moshi.adapter(SyllabusData::class.java)
                .serializeNulls()
            
            // Try to parse with lenient adapter
            val emergencyParsedData = lenientAdapter.fromJson(jsonString)
            
            if (emergencyParsedData != null) {
                Timber.w("Emergency parse successful. Retrieved ${emergencyParsedData.subjects.size} subjects")
                // Process data without failing on content blocks
                return createSanitizedSyllabusData(emergencyParsedData)
            } else {
                Timber.e("Emergency parse failed")
                null
            }
        } catch (e: Exception) {
            Timber.e(e, "Error in emergency parsing: ${e.message}")
            null
        }
    }
    
    /**
     * Creates a sanitized version of the syllabus data with problematic content removed
     */
    private fun createSanitizedSyllabusData(data: SyllabusData): SyllabusData {
        // Keep the basic structure but remove problematic content blocks
        return SyllabusData(
            version = data.version,
            lastUpdated = data.lastUpdated,
            examTypes = data.examTypes,
            subjects = data.subjects.map { subject ->
                // Handle both direct chapters and subSubjects
                if (subject.subSubjects != null) {
                    subject.copy(
                        subSubjects = subject.subSubjects.map { subSubject ->
                            subSubject.copy(
                                chapters = sanitizeChapters(subSubject.chapters)
                            )
                        }
                    )
                } else {
                    subject.copy(
                        chapters = subject.chapters?.let { sanitizeChapters(it) }
                    )
                }
            }
        )
    }
    
    /**
     * Sanitizes chapter data by removing problematic content blocks
     */
    private fun sanitizeChapters(chapters: List<ChapterData>): List<ChapterData> {
        return chapters.map { chapter ->
            chapter.copy(
                topics = chapter.topics.map { topic ->
                    topic.copy(
                        subtopics = topic.subtopics?.map { subtopic ->
                            // Remove content blocks since they're causing issues
                            subtopic.copy(content = null)
                        }
                    )
                }
            )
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
            val subjectIdMap = SyllabusConstants.SUBJECT_ID_MAP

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

                    // Process the topics first so totalTopics matches actual stored rows
                    val beforeCount = topics.size
                    processSubjectTopics(subjectData, subjectId, topics)
                    val totalTopics = topics.size - beforeCount

                    val subjectType = runCatching {
                        SubjectType.valueOf(subjectData.type.uppercase())
                    }.getOrDefault(SubjectType.PRELIMINARY)

                    val subject = SubjectEntity(
                        subjectId = subjectId,
                        name = subjectData.name,
                        description = subjectData.description,
                        type = subjectType,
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
                    
                } catch (e: Exception) {
                    Timber.e(e, "Error processing subject ${subjectData.id}: ${e.message}")
                }
            }

            Timber.d("Converted to entities: ${subjects.size} subjects, ${topics.size} topics")
            Pair(subjects, topics)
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
       
        subjectData.subSubjects?.forEach { subSubjectData ->
            val subSubjectId = SyllabusIDUtil.generateScopedId(subjectId, "ss", subSubjectData.id)
            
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
            subSubjectData.chapters.forEach { chapterData ->
                val chapterId = SyllabusIDUtil.generateScopedId(subjectId, "ss", subSubjectData.id, "ch", chapterData.id)
                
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
                processChapterTopics(chapterData, subjectId, chapter.id, topics, 3)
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
        subjectData.chapters?.forEach { chapterData ->
            val chapterId = SyllabusIDUtil.generateScopedId(subjectId, "ch", chapterData.id)
            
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
            processChapterTopics(chapterData, subjectId, chapter.id, topics, 2)
        }
    }
   
    /**
     * Process topics within a chapter using stable subject-scoped JSON IDs
     */
    private fun processChapterTopics(
        chapterData: ChapterData,
        subjectId: Long,
        chapterId: Long,
        topics: MutableList<TopicEntity>,
        topicLevel: Int
    ) {
        chapterData.topics.forEach { topicData ->
            val topicId = SyllabusIDUtil.generateScopedId(subjectId, "ch", chapterData.id, "t", topicData.id)
            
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
            
            // Process subtopics using stable JSON ID (never positional index)
            topicData.subtopics?.forEach { subtopicData ->
                val subtopicId = SyllabusIDUtil.generateScopedId(subjectId, "ch", chapterData.id, "t", topicData.id, "st", subtopicData.id)
                
                val contentJson = subtopicData.content
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { contentList ->
                        try {
                            contentListAdapter.toJson(contentList)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to serialize content blocks for subtopic ${subtopicData.id}")
                            null
                        }
                    }
                val resourcesJson = subtopicData.resources
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { resources ->
                        try {
                            resourceListAdapter.toJson(resources)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to serialize resources for subtopic ${subtopicData.id}")
                            null
                        }
                    }

                // Create subtopic entity
                val subtopic = TopicEntity(
                    id = subtopicId,
                    subjectId = subjectId,
                    name = subtopicData.name,
                    description = subtopicData.description,
                    importance = 3, // Default importance
                    status = TopicStatus.NOT_STARTED,
                    level = topicLevel + 1, // Subtopic level is one higher than topic
                    parentId = topicId, // Parent is the topic
                    contentJson = contentJson,
                    resourcesJson = resourcesJson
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
