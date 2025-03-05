package com.example.upscmate.di

import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import com.example.upscmate.data.repository.MockTestRepositoryImpl
import com.example.upscmate.domain.repository.MockTestRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MockTestModule {
}