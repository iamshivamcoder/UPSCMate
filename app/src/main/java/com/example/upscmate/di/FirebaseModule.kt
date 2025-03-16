package com.example.upscmate.di

import com.example.upscmate.BuildConfig
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.ktx.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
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
        return Firebase.firestore
    }

    @Singleton
    @Provides
    fun provideFirebaseStorage(): FirebaseStorage = Firebase.storage
    
    @Singleton
    @Provides
    fun provideFirebaseAppCheck(): FirebaseAppCheck {
        val appCheck = Firebase.appCheck
        
        try {
            if (BuildConfig.DEBUG) {
                // Debug provider for development - this eliminates quota issues during testing
                try {
                    // Use reflection to access the debug provider - this avoids adding the dependency in prod builds
                    val debugProviderClass = Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
                    val getInstance = debugProviderClass.getMethod("getInstance")
                    val debugProvider = getInstance.invoke(null)
                    
                    // Install debug provider
                    appCheck.installAppCheckProviderFactory(debugProvider as AppCheckProviderFactory)
                    Timber.d("Firebase AppCheck configured with DEBUG provider for development")
                } catch (e: Exception) {
                    // Fallback to Play Integrity if debug provider isn't available
                    Timber.w("Debug provider not available, using Play Integrity even in debug mode")
                    appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
                }
            } else {
                // Play Integrity provider for production
                appCheck.installAppCheckProviderFactory(PlayIntegrityAppCheckProviderFactory.getInstance())
                Timber.d("Firebase AppCheck configured with PlayIntegrityAppCheckProviderFactory for production")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to configure Firebase AppCheck")
        }
        
        return appCheck
    }
}