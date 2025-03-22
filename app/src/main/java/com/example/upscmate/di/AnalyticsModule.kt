package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.util.AnalyticsManager
import com.example.upscmate.util.FirebaseAnalyticsDebugHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {

    @Provides
    @Singleton
    fun provideAnalyticsManager(
        @ApplicationContext context: Context
    ): AnalyticsManager {
        return AnalyticsManager(context)
    }

    @Provides
    @Singleton
    fun provideAnalyticsDebugHelper(
        @ApplicationContext context: Context,
        analyticsManager: AnalyticsManager
    ): FirebaseAnalyticsDebugHelper {
        return FirebaseAnalyticsDebugHelper(context, analyticsManager)
    }
}