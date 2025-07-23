package com.example.upscmate.di

import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.repository.progress.ProgressRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProgressModule {

    @Singleton
    @Provides
    fun provideProgressRepository(
        studyProgressDao: StudyProgressDao,
        preliminarySubjectDao: PreliminarySubjectDao,
        mainsSubjectDao: MainsSubjectDao,
        optionalSubjectDao: OptionalSubjectDao,
        topicDao: TopicDao,
        userManager: UserManager
    ): ProgressRepository {
        return ProgressRepository(
            studyProgressDao,
            preliminarySubjectDao,
            mainsSubjectDao,
            optionalSubjectDao,
            topicDao,
            userManager
        )
    }
}