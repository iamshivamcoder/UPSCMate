package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.repository.ai.GeminiAIRepositoryImpl
import com.example.upscmate.domain.repository.AIRepository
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
        // In a real app, you'd retrieve this from a secure source
        // For prototyping, we're using a hardcoded value that you should replace with your key
        return "AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g"
    }
    
    @Provides
    @Singleton
    fun provideAIRepository(
        @ApplicationContext context: Context,
        apiKey: String
    ): AIRepository {
        return GeminiAIRepositoryImpl(context, apiKey)
    }
}