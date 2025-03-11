package com.example.upscmate.di

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

   @Provides
   @Singleton
   fun provideFirebaseFirestore(): FirebaseFirestore {
       return FirebaseFirestore.getInstance().apply {
           firestoreSettings = FirebaseFirestoreSettings.Builder()
               .setPersistenceEnabled(true)
               .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
               .build()
       }
   }
}