package com.example.upscmate.di

import com.example.upscmate.data.repository.syllabus.SubjectRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SubjectRepositoryEntryPoint {
    fun getSubjectRepository(): SubjectRepository
}