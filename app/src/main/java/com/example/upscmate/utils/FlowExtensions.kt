package com.example.upscmate.utils

import com.example.upscmate.data.model.Result
import kotlinx.coroutines.flow.*

object FlowExtensions {
    fun <T> Flow<T>.asResult(): Flow<Result<T>> = this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { e -> emit(Result.Error(Exception(e))) }

    fun <T> Flow<T?>.asNonNullResult(): Flow<Result<T>> = this
        .map<T?, Result<T>> { value -> 
            value?.let { Result.Success(it) } 
                ?: Result.Error(Exception("Null value")) 
        }
        .onStart { emit(Result.Loading) }
        .catch { e -> emit(Result.Error(Exception(e))) }
}