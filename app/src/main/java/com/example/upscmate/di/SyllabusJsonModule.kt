package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.util.syllabus.SyllabusAssetManager
import com.example.upscmate.util.syllabus.SyllabusFileUpdater
import com.example.upscmate.util.syllabus.SyllabusJsonLoader
import com.example.upscmate.util.syllabus.SyllabusValidator
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SyllabusJsonModule {

    /**
     * Provides a Moshi instance for JSON parsing
     */
    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideSyllabusAssetManager(
        @ApplicationContext context: Context
    ): SyllabusAssetManager {
        return SyllabusAssetManager(context)
    }
    
    @Provides
    @Singleton
    fun provideSyllabusValidator(): SyllabusValidator {
        return SyllabusValidator()
    }

    /**
     * Provides the SyllabusJsonLoader for loading syllabus data from JSON files
     */
    @Provides
    @Singleton
    fun provideSyllabusLoader(
        @ApplicationContext context: Context,
        assetManager: SyllabusAssetManager,
        syllabusValidator: SyllabusValidator,
        moshi: Moshi
    ): SyllabusJsonLoader {
        return SyllabusJsonLoader(
            context = context,
            assetManager = assetManager,
            syllabusValidator = syllabusValidator,
            moshi = moshi
        )
    }
    
    @Provides
    @Singleton
    fun provideSyllabusFileUpdater(
        @ApplicationContext context: Context,
        syllabusValidator: SyllabusValidator,
        syllabusJsonLoader: SyllabusJsonLoader,
        syllabusAssetManager: SyllabusAssetManager,
        moshi: Moshi
    ): SyllabusFileUpdater {
        return SyllabusFileUpdater(
            context = context,
            syllabusValidator = syllabusValidator,
            syllabusJsonLoader = syllabusJsonLoader,
            syllabusAssetManager = syllabusAssetManager,
            moshi = moshi
        )
    }
}