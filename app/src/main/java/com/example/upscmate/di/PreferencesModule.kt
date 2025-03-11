package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.data.preferences.ThemePreferencesStore
import com.example.upscmate.ui.theme.config.ThemeManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

private const val APP_PREFERENCES_NAME = "app_preferences"
private const val DATA_INIT_PREFERENCES_NAME = "data_init_preferences"

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    fun provideThemeManager(
        themePrefsStore: ThemePreferencesStore,
        @ApplicationContext context: Context
    ): ThemeManager {
        return ThemeManager(themePrefsStore, context)
    }

    @Provides
    @Singleton
    @Named("appPrefs")
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences(
            APP_PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).apply {
           edit()
               .putInt("cache_size", 2 * 1024 * 1024) // 2MB cache
               .putBoolean("enable_memory_cache", true)
               .apply()
       }
    }

    @Provides
    @Singleton
    @Named("dataInitPrefs")
    fun provideDataInitPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences(
            DATA_INIT_PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).apply {
           edit()
               .putInt("cache_size", 1024 * 1024) // 1MB cache for init data
               .apply()
       }
    }
}