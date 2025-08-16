package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.preferences.ThemePreferencesStore
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineExceptionHandler
import timber.log.Timber
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideThemePreferencesStore(
        @ApplicationContext context: Context,
        userPreferencesRepository: UserPreferencesRepository
    ): ThemePreferencesStore {
        return ThemePreferencesStore(context, userPreferencesRepository)
    }

   @Provides
   @Singleton
   fun provideErrorHandler() = CoroutineExceptionHandler { _, throwable ->
       Timber.e(throwable, "Global error: ${throwable.message}")
   }
}