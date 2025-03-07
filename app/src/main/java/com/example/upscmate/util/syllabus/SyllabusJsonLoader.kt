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
import kotlin.math.abs

/**
 * Class for managing syllabus data loading and parsing from JSON files
 */
@Singleton
class SyllabusJsonLoader @Inject constructor(
    private val context: Context,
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
                android.util.Log.d("SyllabusJsonLoader", "Loading syllabus data from $fileName")
                // Remove the syllabus/ prefix from fileName since it's already in the path
                val actualFileName = if (fileName.startsWith("syllabus/")) {
                    fileName.substring("syllabus/".length)
                } else {
                    fileName
                }
                
                val jsonString = context.assets.open("syllabus/$actualFileName").bufferedReader().use { it.readText() }
                val adapter: JsonAdapter<SyllabusData> = moshi.adapter(SyllabusData::class.java)
               
                android.util.Log.d("SyllabusJsonLoader", "Parsing JSON data from $actualFileName, length: ${jsonString.length}")
               
                val data = adapter.fromJson(jsonString)
                android.util.Log.d("SyllabusJsonLoader", "Successfully parsed syllabus data: ${data?.subjects?.size ?: 0} subjects")
                data
            } catch (e: IOException) {
                android.util.Log.e("SyllabusJsonLoader", "Error loading syllabus data from $fileName", e)
                Timber.e(e, "Error loading syllabus data from $fileName")
                null
            } catch (e: JsonDataException) {
                android.util.Log.e("SyllabusJsonLoader", "Error parsing syllabus data from $fileName: ${e.message}", e)
                Timber.e(e, "Error parsing syllabus data from $fileName")
                null
            } catch (e: Exception) {
                android.util.Log.e("SyllabusJsonLoader", "Error parsing syllabus data from $fileName: ${e.message}", e)
                Timber.e(e, "Error parsing syllabus data from $fileName")
                null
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
                            // Use abs() to ensure positive ID and ensure preliminary IDs are in range 1-10
                            if (subjectData.type.equals("PRELIMINARY", ignoreCase = true)) {
                                (abs(subjectData.id.hashCode() % 10) + 1).toLong()
                            }
                            // Mains IDs in range 11-20
                            else if (subjectData.type.equals("MAINS", ignoreCase = true)) {
                                (abs(subjectData.id.hashCode() % 10) + 11).toLong()
                            }
                            // Optional IDs in range 21-30
                            else {
                                (abs(subjectData.id.hashCode() % 10) + 21).toLong()
                            }
                        }
                    }
                    
                    val subject = SubjectEntity(
                        subjectId = subjectId,
                        name = subjectData.name,
                        description = subjectData.description,
                        type = SubjectType.valueOf(subjectData.type),
                        iconUrl = subjectData.iconUrl,
                        totalTopics = subjectData.chapters.sumOf { it.topics.size },
                        completedTopics = 0,
                        orderIndex = subjectData.orderIndex ?: 0,
                        paperCode = subjectData.paperCode,
                        examType = subjectData.examType,
                        totalMarks = subjectData.totalMarks,
                        duration = subjectData.duration
                    )
                    
                    android.util.Log.d("SyllabusJsonLoader", "Created subject entity: $subjectId - ${subject.name}")
                    subjects.add(subject)
                    
                    // Process chapters (level 1 topics)
                    subjectData.chapters.forEachIndexed { chapterIndex, chapterData ->
                        val chapterId = (subjectId * 1000) + (chapterIndex + 1)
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
                            val topicId = (chapterId * 100) + (topicIndex + 1)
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
                            
                            // Process subtopics (level 3)
                            topicData.subtopics?.forEachIndexed { subtopicIndex, subtopicData ->
                                val subtopicId = (topicId * 10) + (subtopicIndex + 1)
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
                                
                                // Note: Content and resources would be stored in separate tables
                                // that we'll implement later
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SyllabusJsonLoader", "Error processing subject ${subjectData.id}: ${e.message}", e)
                }
            }
            
            android.util.Log.d("SyllabusJsonLoader", "Converted to entities: ${subjects.size} subjects, ${topics.size} topics")
            Pair(subjects, topics)
        }
    }
    
    /**
     * Load and store all syllabus data
     * @return Number of subjects loaded
     */
    suspend fun loadAllSyllabusFiles(): Int {
        // Here we'll call loadSyllabusData for each subject file
        // For now, we're just implementing history
        var totalSubjectsLoaded = 0
        
        loadSyllabusData("history_syllabus.json")?.let { _ ->
            // We would use our repository to store the data here
            totalSubjectsLoaded++
        }
        
        return totalSubjectsLoaded
    }
}