package com.example.upscmate.di

import android.content.Context
import com.example.upscmate.data.database.AppDatabase // Added import
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.FirebaseAuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.ui.auth.AuthContext
import com.example.upscmate.util.FirestoreErrorHandler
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

    @Provides
    @Singleton
    fun provideAuthRepository(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore,
        appDatabase: AppDatabase,
        userProfileMapper: UserProfileMapper,
        firestoreErrorHandler: FirestoreErrorHandler,
        firestoreRepository: FirestoreRepository,
        userPreferencesRepository: UserPreferencesRepository,
        loginHistoryStore: com.example.upscmate.data.preferences.LoginHistoryStore,
        firebaseStorage: com.google.firebase.storage.FirebaseStorage
    ): AuthRepository {
        return FirebaseAuthRepository(
            auth = auth,
            firestore = firestore,
            userProfileDao = appDatabase.userProfileDao(),
            userPreferencesDao = appDatabase.userPreferencesDao(),
            userMappingDao = appDatabase.userMappingDao(),
            mapper = userProfileMapper,
            firestoreErrorHandler = firestoreErrorHandler,
            firestoreRepository = firestoreRepository,
            userPreferencesRepository = userPreferencesRepository,
            loginHistoryStore = loginHistoryStore,
            firebaseStorage = firebaseStorage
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