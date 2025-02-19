package com.example.upscmate.data.repository

import kotlinx.coroutines.flow.Flow

interface StudyRepository {
    fun getStudyProgress(): Flow<Float>
    suspend fun updateProgress(progress: Float)
} 