package com.example.upscmate.di

import android.content.Context
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
* This module has been deprecated. All MockTest-related dependencies are now provided in
* DatabaseModule and RepositoryModule to avoid duplicate bindings.
*/
@Module
@InstallIn(SingletonComponent::class)
object MockTestModule {
   // Removed unresolved MockTestConfig and MockTestCache references
}

class MockTestCache(private val context: Context, private val maxSize: Int) {

}
