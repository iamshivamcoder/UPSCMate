package com.example.upscmate.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppInitializer {
   // Note: Database provider has been removed to avoid duplicate binding
   // AppDatabase is now provided solely by DatabaseModule
}