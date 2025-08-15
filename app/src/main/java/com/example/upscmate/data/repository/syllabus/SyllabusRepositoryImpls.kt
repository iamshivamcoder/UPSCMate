package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.TopicDao
import javax.inject.Inject
import android.content.Context
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
// Content of TopicRepositoryImpl.kt (excluding package and imports)
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {
    // ... (rest of TopicRepositoryImpl content)
}

// Content of SubjectRepositoryImpl.kt (excluding package and imports)
class SubjectRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao,
    private val context: Context,
    private val syllabusJsonManager: SyllabusJsonManager // Added syllabusJsonManager
) : SubjectRepository {
    // ... (rest of SubjectRepositoryImpl content)
}

// Content of SyllabusJsonManager.kt (excluding package and imports)
class SyllabusJsonManager @Inject constructor(
    private val context: Context,
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao
) {
    // ... (rest of SyllabusJsonManager content)
}
