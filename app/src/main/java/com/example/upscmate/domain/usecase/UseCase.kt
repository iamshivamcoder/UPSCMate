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
import kotlinx.coroutines.CancellationException

sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Exception) : Result<Nothing>
    object Loading : Result<Nothing>
}

abstract class UseCase<in P, R> {
    suspend operator fun invoke(parameters: P): R = execute(parameters)

    protected abstract suspend fun execute(parameters: P): R
}

// For use cases that don't need parameters
abstract class NoParameterUseCase<R> {
    suspend operator fun invoke(): R = execute()

    protected abstract suspend fun execute(): R
}

abstract class FlowUseCase<in P, R> {
    operator fun invoke(parameters: P): Flow<Result<R>> = flow {
        emit(Result.Loading)
        try {
            emit(Result.Success(execute(parameters)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(parameters: P): R
}

/** Use this when no parameters are needed */
abstract class NoParamsUseCase<R> : UseCase<Unit, R>() {
   suspend fun execute() = invoke(Unit)
}

/** Use this when no parameters are needed and result is a Flow */
abstract class NoParamsFlowUseCase<R> : FlowUseCase<Unit, R>() {
    fun execute() = invoke(Unit)
}