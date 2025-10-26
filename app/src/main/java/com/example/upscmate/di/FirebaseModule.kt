package com.example.upscmate.di

import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.example.upscmate.BuildConfig
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckInterceptor
import com.example.upscmate.util.FirebaseAppCheckManager
import com.example.upscmate.util.FirestoreErrorHandler
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.ktx.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.ktx.app
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import timber.log.Timber
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Singleton
    @Provides
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

    @Singleton
    @Provides
    fun provideFirestore(): FirebaseFirestore {
        val firestore = Firebase.firestore
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
                PersistentCacheSettings.newBuilder()
                    .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                    .build()
            )
            .build()
        firestore.firestoreSettings = settings
        return firestore
    }

    @Singleton
    @Provides
    fun provideFirebaseStorage(): FirebaseStorage = Firebase.storage

    @Singleton
    @Provides
    fun provideAppPreferences(): SharedPreferences {
        return PreferenceManager.getDefaultSharedPreferences(Firebase.app.applicationContext)
    }

    @Singleton
    @Provides
    fun provideFirebaseAppCheckInterceptor(
        appCheckManager: FirebaseAppCheckManager,
        appCheckDebugHelper: FirebaseAppCheckDebugHelper
    ): FirebaseAppCheckInterceptor {
        return FirebaseAppCheckInterceptor(appCheckManager, appCheckDebugHelper)
    }

    @Singleton
    @Provides
    fun provideFirestoreErrorHandler(
        firestore: FirebaseFirestore,
        appCheckInterceptor: FirebaseAppCheckInterceptor,
        appCheckManager: FirebaseAppCheckManager
    ): FirestoreErrorHandler {
        val errorHandler = FirestoreErrorHandler(firestore, appCheckInterceptor, appCheckManager)
        // Configure Firestore with offline support
        errorHandler.configureFirestore()
        return errorHandler
    }
}