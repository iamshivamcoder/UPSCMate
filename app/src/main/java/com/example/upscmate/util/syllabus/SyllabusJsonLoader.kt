package com.example.upscmate.util.syllabus

import android.content.Context
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.SubjectType
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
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
                            when {
                                subjectData.type.equals("PRELIMINARY", ignoreCase = true) -> 9L // Use remaining ID in 1-10 range
                                subjectData.type.equals("MAINS", ignoreCase = true) -> 16L // Use remaining ID in 11-20 range
                                else -> 23L // Use remaining ID in 21-30 range
                            }
                        }
                    }
                    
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