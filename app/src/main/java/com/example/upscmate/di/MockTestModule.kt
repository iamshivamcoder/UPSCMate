package com.example.upscmate.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
* This module has been deprecated. All MockTest-related dependencies are now provided in
* DatabaseModule and RepositoryModule to avoid duplicate bindings.
*/
@Module
@InstallIn(SingletonComponent::class)
object MockTestModule {
}