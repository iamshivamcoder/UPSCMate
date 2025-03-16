package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckManager
import com.google.firebase.appcheck.FirebaseAppCheck
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppCheckModule {
    
    @Provides
    @Singleton
    fun provideFirebaseAppCheckManager(
        firebaseAppCheck: FirebaseAppCheck
    ): FirebaseAppCheckManager {
        return FirebaseAppCheckManager(firebaseAppCheck)
    }
    
    @Provides
    @Singleton
    fun provideFirebaseAppCheckDebugHelper(
        @Named("appPrefs") sharedPreferences: SharedPreferences
    ): FirebaseAppCheckDebugHelper {
        return FirebaseAppCheckDebugHelper(sharedPreferences)
    }
}