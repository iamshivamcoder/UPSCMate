package com.example.upscmate.di

import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepositoryImpl
import com.example.upscmate.data.repository.firestore.StudySessionRepository
import com.example.upscmate.data.repository.firestore.StudySessionRepositoryImpl
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirestoreModule {

    // Removing duplicate provider
    // @Provides
    // @Singleton
    // fun provideFirebaseFirestore(): FirebaseFirestore {
    //    return FirebaseFirestore.getInstance()
    // }

    @Provides
    @Singleton
    fun provideFirestoreRepository(
        firestore: FirebaseFirestore
    ): FirestoreRepository {
        return FirestoreRepositoryImpl(firestore)
    }
    
    @Provides
    @Singleton
    fun provideStudySessionRepository(
        firestore: FirebaseFirestore
    ): StudySessionRepository {
        return StudySessionRepositoryImpl(firestore)
    }
}