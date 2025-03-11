package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.ui.components.content.ContentRendererFactory
import com.example.upscmate.util.syllabus.SyllabusAssetManager
import com.example.upscmate.util.syllabus.SyllabusJsonLoader
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import timber.log.Timber
import javax.inject.Named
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

    /**
     * Provides the SyllabusJsonLoader for loading syllabus data from JSON files
     */
    @Provides
    @Singleton
    fun provideSyllabusLoader(
        @ApplicationContext context: Context,
        syllabusAssetManager: SyllabusAssetManager,
        moshi: Moshi
    ): SyllabusJsonLoader {
        return SyllabusJsonLoader(
            context = context,
            assetManager = syllabusAssetManager,
            moshi = moshi
        ).also {
            // Set cache preferences
            context.getSharedPreferences("syllabus_preferences", Context.MODE_PRIVATE)
                .edit()
                .putInt("cache_size", 5 * 1024 * 1024)
                .putBoolean("enable_compression", true)
                .apply()
        }
    }
    
    /**
     * Ensures Timber is initialized properly for logging
     */
    @Provides
    @Singleton
    fun provideTimberInitializer(): Timber.Tree {
        if (Timber.forest().isEmpty()) {
            Timber.plant(Timber.DebugTree())
        }
        return Timber.forest().firstOrNull() ?: Timber.DebugTree()
    }

    /**
     * Provides the ContentRendererFactory for rendering syllabus content
     */
    @Provides
    @Singleton
    fun provideContentRendererFactory(): ContentRendererFactory {
        return ContentRendererFactory()
    }
    
    @Provides
    @Singleton
    fun provideSyllabusAssetManager(@ApplicationContext context: Context): SyllabusAssetManager {
        return SyllabusAssetManager(context)
    }
}