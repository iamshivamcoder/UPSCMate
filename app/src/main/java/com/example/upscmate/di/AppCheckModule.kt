package com.example.upscmate.di

import android.content.SharedPreferences
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckManager
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.ktx.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.ktx.Firebase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import timber.log.Timber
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
    fun provideFirebaseAppCheck(): FirebaseAppCheck {
        val appCheck = Firebase.appCheck

        try {
            // For development, we use a debug provider if available
            if (com.example.upscmate.BuildConfig.DEBUG) {
                try {
                    // Use reflection to access the debug provider - this avoids adding the dependency in prod builds
                    val debugProviderClass =
                        Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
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

    @Provides
    @Singleton
    fun provideFirebaseAppCheckDebugHelper(
        @Named("appPrefs") sharedPreferences: SharedPreferences
    ): FirebaseAppCheckDebugHelper {
        return FirebaseAppCheckDebugHelper(sharedPreferences)
    }
}