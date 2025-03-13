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
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
) {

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

                val jsonString = context.assets.open("syllabus/$actualFileName").bufferedReader().use { it.readText() }
                val adapter: JsonAdapter<SyllabusData> = moshi.adapter(SyllabusData::class.java)

                Timber.d("Parsing JSON data from $actualFileName, length: ${jsonString.length}")

                val data = adapter.fromJson(jsonString)
                if (data != null) {
                    Timber.d("Successfully parsed syllabus data from $actualFileName: ${data.subjects?.size ?: 0} subjects")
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
            val subjects = mutableListOf<SubjectEntity>()
            val topics = mutableListOf<TopicEntity>()

            syllabusData.subjects.forEach { subjectData ->
                try {
                    // Validate required fields
                    requireNotNull(subjectData.id) { "Subject ID is required" }
                    requireNotNull(subjectData.name) { "Subject name is required" }
                    requireNotNull(subjectData.type) { "Subject type is required" }

                    Timber.d("Loading subject: ${subjectData.name} (${subjectData.id}) of type ${subjectData.type}")

                    // Assign fixed IDs based on subject type
                    val subjectId = when (subjectData.id.lowercase()) {
                        "history" -> 1L
                        "geography" -> 2L
                        "polity" -> 3L
                        "economy" -> 4L
                        "environment" -> 5L
                        "science_tech" -> 6L
                        "current_affairs" -> 7L
                        "csat" -> 8L
                        "gs_paper1" -> 11L
                        "gs_paper2" -> 12L
                        "gs_paper3" -> 13L
                        "gs_paper4" -> 14L
                        "essay" -> 15L
                        "psychology_1" -> 21L
                        "psychology_2" -> 22L
                        else -> {
                            // Standardized approach: Use type-based ranges
                            Timber.d("Subject ID '${subjectData.id}' not found in mapping, using type-based ID")
                            when {
                                subjectData.type.equals("PRELIMINARY", ignoreCase = true) -> 9L // Use remaining ID in 1-10 range
                                subjectData.type.equals("MAINS", ignoreCase = true) -> 16L // Use remaining ID in 11-20 range
                                else -> 23L // Use remaining ID in 21-30 range
                            }
                        }
                    }

                    Timber.d("Mapped subject ID '${subjectData.id}' to database ID $subjectId for subject ${subjectData.name}")

                    // Calculate total topics - handle both direct chapters and subSubjects
                    val totalTopics = if (subjectData.subSubjects != null && subjectData.subSubjects.isNotEmpty()) {
                        subjectData.subSubjects.sumOf { it.chapters.sumOf { chapter -> chapter.topics.size } }
                    } else {
                        subjectData.chapters?.sumOf { it.topics.size } ?: 0
                    }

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

                    Timber.d("Created subject entity: $subjectId - ${subject.name}")
                    subjects.add(subject)

                    if (subjectData.subSubjects != null && subjectData.subSubjects.isNotEmpty()) {
                        // Process subSubjects structure
                        Timber.d("Processing ${subjectData.subSubjects.size} subSubjects for ${subject.name}")
                        Timber.d("SubSubject names: ${subjectData.subSubjects.map { it.name }}")

                        // First, create topic entities for each subSubject (level 1)
                        subjectData.subSubjects.forEachIndexed { subSubjectIndex, subSubjectData ->
                            val subSubjectId = SyllabusIDUtil.generateSubSubjectId(subjectId, subSubjectIndex + 1)

                            val subSubjectTopic = TopicEntity(
                                id = subSubjectId,
                                subjectId = subjectId,
                                name = subSubjectData.name,
                                description = subSubjectData.description,
                                importance = subSubjectData.importance ?: 3,
                                status = TopicStatus.NOT_STARTED,
                                level = 1, // SubSubject level
                                parentId = null // Top level
                            )
                            topics.add(subSubjectTopic)

                            // Process chapters within each subSubject (level 2)
                            subSubjectData.chapters.forEachIndexed { chapterIndex, chapterData ->
                                val chapterId = SyllabusIDUtil.generateChapterId(subSubjectId, chapterIndex + 1)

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

                                // Process topics within each chapter (level 3)
                                chapterData.topics.forEachIndexed { topicIndex, topicData ->
                                    val topicId = SyllabusIDUtil.generateTopicId(chapterId, topicIndex + 1)

                                    val topic = TopicEntity(
                                        id = topicId,
                                        subjectId = subjectId,
                                        name = topicData.name,
                                        description = topicData.description,
                                        importance = topicData.importance ?: 3,
                                        status = TopicStatus.NOT_STARTED,
                                        level = 3, // Topic level
                                        parentId = chapterId // Parent is the chapter
                                    )
                                    topics.add(topic)
                                    Timber.v("Added topic: ${topic.name} (ID: ${topic.id}) under chapter $chapterId")
                                    Timber.v("Topic ${topic.name} (ID: ${topic.id}) has parent: ${topic.parentId}")
                                    // Process subtopics within each topic (level 4)
                                    topicData.subtopics?.forEachIndexed { subtopicIndex, subtopicData ->
                                        val subtopicId = SyllabusIDUtil.generateSubtopicId(topicId, subtopicIndex + 1)

                                        val subtopic = TopicEntity(
                                            id = subtopicId,
                                            subjectId = subjectId,
                                            name = subtopicData.name,
                                            description = subtopicData.description,
                                            importance = 3, // Default importance
                                            status = TopicStatus.NOT_STARTED,
                                            level = 4, // Subtopic level
                                            parentId = topicId // Parent is the topic
                                        )
                                        topics.add(subtopic)
                                    }
                                }
                            }
                        }
                    } else {
                        // Handle traditional chapter structure (backward compatibility)
                        // Process chapters (level 1 topics)
                        subjectData.chapters?.forEachIndexed { chapterIndex, chapterData ->
                            val chapterId = SyllabusIDUtil.generateChapterId(subjectId, chapterIndex + 1)
                            val chapter = TopicEntity(
                                id = chapterId,
                                subjectId = subjectId,
                                name = chapterData.name,
                                description = chapterData.description,
                                importance = chapterData.importance ?: 3,
                                status = TopicStatus.NOT_STARTED,
                                level = 1, // Chapter level
                                parentId = null // Top level
                            )
                            topics.add(chapter)

                            // Process topics (level 2)
                            chapterData.topics.forEachIndexed { topicIndex, topicData ->
                                val topicId = SyllabusIDUtil.generateTopicId(chapterId, topicIndex + 1)
                                val topic = TopicEntity(
                                    id = topicId,
                                    subjectId = subjectId,
                                    name = topicData.name,
                                    description = topicData.description,
                                    importance = topicData.importance ?: 3,
                                    status = TopicStatus.NOT_STARTED,
                                    level = 2, // Topic level
                                    parentId = chapterId
                                )
                                topics.add(topic)
                                Timber.v("Added topic: ${topic.name} (ID: ${topic.id}) under chapter $chapterId")
                                Timber.v("Topic ${topic.name} (ID: ${topic.id}) has parent: ${topic.parentId}")
                                // Process subtopics (level 3)
                                topicData.subtopics?.forEachIndexed { subtopicIndex, subtopicData ->
                                    val subtopicId = SyllabusIDUtil.generateSubtopicId(topicId, subtopicIndex + 1)
                                    val subtopic = TopicEntity(
                                        id = subtopicId,
                                        subjectId = subjectId,
                                        name = subtopicData.name,
                                        description = subtopicData.description,
                                        importance = 3, // Default importance
                                        status = TopicStatus.NOT_STARTED,
                                        level = 3, // Subtopic level
                                        parentId = topicId
                                    )
                                    topics.add(subtopic)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error processing subject ${subjectData.id}: ${e.message}")
                }
            }

            Timber.d("Converted to entities: ${subjects.size} subjects, ${topics.size} topics")
            Pair(subjects, topics)
        }
    }
}

/**
 * Responsible for initializing syllabus data from JSON files
 */
@Singleton
class SyllabusInitializer @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val topicRepository: TopicRepository,
    @Named("syllabusPrefs") private val syllabusPrefs: SharedPreferences
) {
    companion object {
        private const val TAG = "SyllabusInitializer"
        private const val KEY_SYLLABUS_VERSION = "syllabus_version"
        private const val KEY_SYLLABUS_INITIALIZED = "syllabus_initialized"
        private const val CURRENT_VERSION = "1.0.0"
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

            // List of all syllabus files to process
            val syllabusFiles = listOf(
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
                "psychology_paper1_syllabus.json"
            )

            var totalLoaded = 0

            // Process each file
            syllabusFiles.forEach { fileName ->
                val count = if (isUpdate) {
                    subjectRepository.updateSyllabusFromJson(fileName)
                } else {
                    subjectRepository.loadSyllabusFromJson(fileName)
                }
                Timber.d("${if (isUpdate) "Updated" else "Loaded"} $count subjects from $fileName")
                totalLoaded += count
            }

            // Mark as initialized with current version
            syllabusPrefs.edit()
                .putBoolean(KEY_SYLLABUS_INITIALIZED, true)
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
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
            // Update history syllabus
            val historyUpdated = subjectRepository.updateSyllabusFromJson("history_syllabus.json")
            Timber.d("Updated $historyUpdated entities from history_syllabus.json")
            totalUpdated += historyUpdated

            // Update additional preliminary syllabus files
            val geographyUpdated =
                subjectRepository.updateSyllabusFromJson("geography_syllabus.json")
            Timber.d("Updated $geographyUpdated entities from geography_syllabus.json")
            totalUpdated += geographyUpdated

            val polityUpdated = subjectRepository.updateSyllabusFromJson("polity_syllabus.json")
            Timber.d("Updated $polityUpdated entities from polity_syllabus.json")
            totalUpdated += polityUpdated

            val economyUpdated = subjectRepository.updateSyllabusFromJson("economy_syllabus.json")
            Timber.d("Updated $economyUpdated entities from economy_syllabus.json")
            totalUpdated += economyUpdated

            val environmentUpdated =
                subjectRepository.updateSyllabusFromJson("environment_syllabus.json")
            Timber.d("Updated $environmentUpdated entities from environment_syllabus.json")
            totalUpdated += environmentUpdated

            val scienceTechUpdated =
                subjectRepository.updateSyllabusFromJson("science_tech_syllabus.json")
            Timber.d("Updated $scienceTechUpdated entities from science_tech_syllabus.json")
            totalUpdated += scienceTechUpdated

            val prelimsGsUpdated =
                subjectRepository.updateSyllabusFromJson("prelims_gs_syllabus.json")
            Timber.d("Updated $prelimsGsUpdated entities from prelims_gs_syllabus.json")
            totalUpdated += prelimsGsUpdated

            val csatUpdated = subjectRepository.updateSyllabusFromJson("csat_syllabus.json")
            Timber.d("Updated $csatUpdated entities from csat_syllabus.json")
            totalUpdated += csatUpdated

            // Update mains syllabus files
            val gs1Updated = subjectRepository.updateSyllabusFromJson("gs_paper1_syllabus.json")
            Timber.d("Updated $gs1Updated entities from gs_paper1_syllabus.json")
            totalUpdated += gs1Updated

            val gs2Updated = subjectRepository.updateSyllabusFromJson("gs_paper2_syllabus.json")
            Timber.d("Updated $gs2Updated entities from gs_paper2_syllabus.json")
            totalUpdated += gs2Updated

            val gs3Updated = subjectRepository.updateSyllabusFromJson("gs_paper3_syllabus.json")
            Timber.d("Updated $gs3Updated entities from gs_paper3_syllabus.json")
            totalUpdated += gs3Updated

            val gs4Updated = subjectRepository.updateSyllabusFromJson("gs_paper4_syllabus.json")
            Timber.d("Updated $gs4Updated entities from gs_paper4_syllabus.json")
            totalUpdated += gs4Updated

            val essayUpdated = subjectRepository.updateSyllabusFromJson("essay_syllabus.json")
            Timber.d("Updated $essayUpdated entities from essay_syllabus.json")
            totalUpdated += essayUpdated

            // Update governance syllabus
            val governanceUpdated = subjectRepository.updateSyllabusFromJson("governance_syllabus.json")
            Timber.d("Updated $governanceUpdated entities from governance_syllabus.json")
            totalUpdated += governanceUpdated

            // Update optional subject
            val optionalUpdated =
                subjectRepository.updateSyllabusFromJson("optional_subjects_syllabus.json")
            Timber.d("Updated $optionalUpdated entities from optional_subjects_syllabus.json")
            totalUpdated += optionalUpdated


            // Update version even if already initialized
            syllabusPrefs.edit()
                .putString(KEY_SYLLABUS_VERSION, CURRENT_VERSION)
                .apply()

            return@withContext totalUpdated
        } catch (e: Exception) {
            Timber.e(e, "Error updating syllabus data")
            throw e
        }
    }
}