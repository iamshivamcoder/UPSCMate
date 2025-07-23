package com.example.upscmate.data.repository.progress

import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.progress.SubjectProgressData
import com.example.upscmate.domain.model.progress.ProgressSummary
import com.example.upscmate.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import timber.log.Timber

/**
 * Central repository for progress tracking data across the app
 * This ensures consistent progress reporting across all screens
 */
@Singleton
class ProgressRepository @Inject constructor(
    private val studyProgressDao: StudyProgressDao,
    private val preliminarySubjectDao: PreliminarySubjectDao,
    private val mainsSubjectDao: MainsSubjectDao,
    private val optionalSubjectDao: OptionalSubjectDao,
    private val topicDao: TopicDao,
    private val userManager: UserManager
) {
    /**
     * Get an overall progress summary for the user
     * This is used for dashboard widgets and profile stats
     */
    fun getProgressSummary(): Flow<Resource<ProgressSummary>> = flow {
        emit(Resource.Loading())
        try {
            // Get each piece of data individually since the combine operator is having issues
            val prelimsProgress = getPrelimsProgress()
            val mainsProgress = getMainsProgress()
            val optionalProgress = getOptionalProgress()
            val streak = getCurrentStreak()
            val topicsCounts = getTotalAndCompletedTopics()
            
            // Calculate overall progress
            val overallProgress = when {
                topicsCounts.first == 0 -> 0f
                else -> topicsCounts.second.toFloat() / topicsCounts.first
            }

            // Create the progress summary
            val progressSummary = ProgressSummary(
                overallProgress = overallProgress,
                prelimsProgress = prelimsProgress,
                mainsProgress = mainsProgress,
                optionalProgress = optionalProgress,
                totalTopics = topicsCounts.first,
                completedTopics = topicsCounts.second,
                currentStreak = streak
            )
            
            emit(Resource.Success(progressSummary))
        } catch (e: Exception) {
            emit(Resource.Error("Error loading progress summary: ${e.message}"))
        }
    }

    /**
     * Get detailed progress data for all subjects
     * Used for progress screens and analytics
     */
    fun getDetailedProgress(): Flow<Resource<List<SubjectProgressData>>> = flow {
        emit(Resource.Loading())
        try {
            // Get preliminaries data
            val prelimsData = preliminarySubjectDao.getAllPreliminarySubjects().map { subjects ->
                subjects.map { subject ->
                    SubjectProgressData(
                        id = subject.preliminarySubjectId,
                        name = subject.name,
                        totalTopics = subject.totalTopics,
                        completedTopics = subject.completedTopics,
                        progress = if (subject.totalTopics > 0) 
                            subject.completedTopics.toFloat() / subject.totalTopics 
                        else 0f,
                        category = "Preliminary"
                    )
                }
            }.firstOrNull() ?: emptyList()

            // Get mains data
            val mainsData = mainsSubjectDao.getAllMainsSubjects().map { subjects ->
                subjects.map { subject ->
                    SubjectProgressData(
                        id = subject.mainsSubjectId,
                        name = subject.name,
                        totalTopics = subject.totalSections,
                        completedTopics = subject.completedSections,
                        progress = if (subject.totalSections > 0) 
                            subject.completedSections.toFloat() / subject.totalSections 
                        else 0f,
                        category = "Mains"
                    )
                }
            }.firstOrNull() ?: emptyList()

            // Get optional data
            val optionalData = optionalSubjectDao.getAllOptionalSubjects().map { subjects ->
                subjects.map { subject ->
                    SubjectProgressData(
                        id = subject.optionalSubjectId,
                        name = subject.name,
                        totalTopics = subject.totalTopics,
                        completedTopics = subject.completedTopics,
                        progress = if (subject.totalTopics > 0) 
                            subject.completedTopics.toFloat() / subject.totalTopics 
                        else 0f,
                        category = "Optional"
                    )
                }
            }.firstOrNull() ?: emptyList()

            // Combine the data
            val combinedData = prelimsData + mainsData + optionalData
            emit(Resource.Success(combinedData))
        } catch (e: Exception) {
            emit(Resource.Error("Error loading detailed progress: ${e.message}"))
        }
    }

    /**
     * Update topic status and recalculate subject progress
     */
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus): Resource<Unit> {
        return try {
            topicDao.updateTopicStatus(topicId, status)
            
            // Get the topic to find its subject
            val topic = topicDao.getTopicById(topicId)
            if (topic != null) {
                // Update parent subject progress
                updateSubjectProgress(topic.subjectId)
            }
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Error updating topic status: ${e.message}")
        }
    }

    /**
     * Recalculate and update subject progress based on its topics
     */
    private suspend fun updateSubjectProgress(subjectId: Long) {
        val completedTopics = topicDao.getCompletedTopicsCount(subjectId)
        
        // Check which type of subject this is and update accordingly
        if (preliminarySubjectDao.getPreliminarySubjectById(subjectId).firstOrNull() != null) {
            preliminarySubjectDao.updateCompletedTopicsCount(subjectId, completedTopics)
        } else if (mainsSubjectDao.getMainsSubjectById(subjectId).firstOrNull() != null) {
            mainsSubjectDao.updateCompletedSectionsCount(subjectId, completedTopics)
        } else if (optionalSubjectDao.getOptionalSubjectById(subjectId).firstOrNull() != null) {
            optionalSubjectDao.updateCompletedTopicsCount(subjectId, completedTopics)
        }
    }

    // Helper methods to get specific progress components

    private suspend fun getPrelimsProgress(): Float {
        val subjects = preliminarySubjectDao.getAllPreliminarySubjects().map { subjects ->
            var totalTopics = 0
            var completedTopics = 0
            subjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }
            if (totalTopics > 0) completedTopics.toFloat() / totalTopics else 0f
        }
        return subjects.firstOrNull() ?: 0f
    }

    private suspend fun getMainsProgress(): Float {
        val subjects = mainsSubjectDao.getAllMainsSubjects().map { subjects ->
            var totalTopics = 0
            var completedTopics = 0
            subjects.forEach { subject ->
                totalTopics += subject.totalSections
                completedTopics += subject.completedSections
            }
            if (totalTopics > 0) completedTopics.toFloat() / totalTopics else 0f
        }
        return subjects.firstOrNull() ?: 0f
    }

    private suspend fun getOptionalProgress(): Float {
        val subjects = optionalSubjectDao.getAllOptionalSubjects().map { subjects ->
            var totalTopics = 0
            var completedTopics = 0
            subjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }
            if (totalTopics > 0) completedTopics.toFloat() / totalTopics else 0f
        }
        return subjects.firstOrNull() ?: 0f
    }

    private suspend fun getCurrentStreak(): Int {
        val currentFbUserId = userManager.currentUserId
        if (currentFbUserId == null) {
            Timber.d("Cannot get current streak, user not signed in.")
            return 0 // Default to 0 if no user is signed in
        }
        val currentTimeMillis = System.currentTimeMillis()
        val thirtyDaysAgo = currentTimeMillis - 30L * 24L * 60L * 60L * 1000L
        
        return studyProgressDao.getStreakCount(currentFbUserId, thirtyDaysAgo, currentTimeMillis)
            .firstOrNull() ?: 0
    }

    private suspend fun getTotalAndCompletedTopics(): Pair<Int, Int> {
        val totalTopics = topicDao.getTopicCount()
        val completedTopics = topicDao.getTotalCompletedTopicsCount()
        return Pair(totalTopics, completedTopics)
    }
}

