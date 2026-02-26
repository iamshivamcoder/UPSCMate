package com.example.upscmate.ui.screens.study.mindmap

import com.example.upscmate.domain.repository.AIRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AIRepositoryEntryPoint {
    fun getAIRepository(): AIRepository
}
