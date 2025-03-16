package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.preferences.ThemePreferencesStore
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import timber.log.Timber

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
   fun provideAppCoroutineScope() = CoroutineScope(
       SupervisorJob() + 
       Dispatchers.Default + 
       CoroutineName("AppScope")
   )

   @Provides
   @Singleton
   fun provideErrorHandler() = CoroutineExceptionHandler { _, throwable ->
       Timber.e(throwable, "Global error: ${throwable.message}")
   }
}