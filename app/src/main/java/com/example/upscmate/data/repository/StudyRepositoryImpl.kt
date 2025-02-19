package com.example.upscmate.data.repository

import com.example.upscmate.data.dao.StudyDao
import com.example.upscmate.data.models.StudySession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StudyRepositoryImpl @Inject constructor(
    private val studyDao: StudyDao
) : StudyRepository {
    override fun getStudyProgress(): Flow<Float> {
        return studyDao.getStudyProgress()
    }

    override suspend fun updateProgress(progress: Float) {
        studyDao.updateProgress(progress)
    }

    suspend fun saveStudySession(session: StudySession) {
        studyDao.insertSession(session)
    }
} 