package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.repository.GeminiAIRepositoryImpl
import com.example.upscmate.BuildConfig
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.util.AnalyticsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AIModule {
    
    @Provides
    @Singleton
    fun provideApiKey(): String {
        return BuildConfig.GEMINI_API_KEY
    }
    
    @Provides
    @Singleton
    fun provideAIRepository(
        @ApplicationContext context: Context,
        apiKey: String,
        analyticsManager: AnalyticsManager
    ): AIRepository {
        return GeminiAIRepositoryImpl(context, apiKey, analyticsManager)
    }
}