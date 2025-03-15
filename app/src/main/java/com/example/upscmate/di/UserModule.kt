package com.example.upscmate.di

import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.repository.AuthRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UserModule {

    @Singleton
    @Provides
    fun provideUserManager(authRepository: AuthRepository): UserManager {
        return UserManager(authRepository)
    }
}