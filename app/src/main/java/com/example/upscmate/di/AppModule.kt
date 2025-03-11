package com.example.upscmate.di

import android.content.Context
import android.util.Log
import com.example.upscmate.data.preferences.ThemePreferencesStore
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
       Log.e("AppError", "Global error: ${throwable.message}", throwable)
   }
}