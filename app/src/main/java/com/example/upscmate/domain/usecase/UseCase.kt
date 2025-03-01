/**
 * UPSCMate App
 * Module: Common
 * Feature: Base Use Case
 * 
 * Purpose: Base class for all use cases with common functionality
 * 
 * Location Rule: This file must remain in domain/usecase/
 * Naming Rule: Must follow pattern UseCase.kt
 */

package com.example.upscmate.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart

sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Exception) : Result<Nothing>
    object Loading : Result<Nothing>
}

abstract class UseCase<in P, R> {
    operator fun invoke(parameters: P): Flow<Result<R>> = flow {
        emit(Result.Loading)
        try {
            emit(Result.Success(execute(parameters)))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(parameters: P): R
}

abstract class FlowUseCase<in P, R> {
    operator fun invoke(parameters: P): Flow<Result<R>> =
        execute(parameters)
            .onStart { emit(Result.Loading) }
            .catch { e -> emit(Result.Error(Exception(e))) }

    protected abstract fun execute(parameters: P): Flow<Result<R>>
}

/** Use this when no parameters are needed */
abstract class NoParamsUseCase<R> : UseCase<Unit, R>() {
    fun execute() = invoke(Unit)
}

/** Use this when no parameters are needed and result is a Flow */
abstract class NoParamsFlowUseCase<R> : FlowUseCase<Unit, R>() {
    fun execute() = invoke(Unit)
}