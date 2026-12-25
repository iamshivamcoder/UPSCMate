package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.study.RevisionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StudyModule {

    @Provides
    @Singleton
    fun provideRevisionRepository(
        topicRevisionDao: TopicRevisionDao,
        topicDao: TopicDao,
        firestoreRepository: FirestoreRepository,
        authRepository: AuthRepository,
        @ApplicationContext context: Context
    ): RevisionRepository {
        return RevisionRepository(topicRevisionDao, topicDao, firestoreRepository, authRepository, context)
    }
}
