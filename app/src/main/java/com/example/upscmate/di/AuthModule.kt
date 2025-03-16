package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.auth.FirebaseAuthRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.ui.auth.AuthContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    
    @Singleton
    @Provides
    fun provideAuthRepository(
        firebaseAuth: FirebaseAuth,
        firestore: FirebaseFirestore,
        userProfileDao: UserProfileDao,
        profileDao: ProfileDao,
        userProfileMapper: UserProfileMapper
    ): AuthRepository {
        return FirebaseAuthRepository(
            firebaseAuth,
            firestore,
            userProfileDao,
            profileDao,
            userProfileMapper
        )
    }

    @Singleton
    @Provides
    fun provideAuthContext(
        @ApplicationContext context: Context,
        firebaseAuth: FirebaseAuth
    ): AuthContext {
        return AuthContext(context, firebaseAuth)
    }
}