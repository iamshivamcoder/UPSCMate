package com.example.upscmate.di

import com.example.upscmate.analytics.CrashlyticsErrorLogger
import com.example.upscmate.analytics.ErrorLogger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {

    @Binds
    abstract fun bindErrorLogger(impl: CrashlyticsErrorLogger): ErrorLogger
}