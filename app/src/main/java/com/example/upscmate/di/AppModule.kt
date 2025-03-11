package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.preferences.ThemePreferencesStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideThemePreferencesStore(
        @ApplicationContext context: Context
    ): ThemePreferencesStore {
        return ThemePreferencesStore(context)
    }
}