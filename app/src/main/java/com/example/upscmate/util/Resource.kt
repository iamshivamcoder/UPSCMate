package com.example.upscmate.util

import com.example.upscmate.data.model.Result

/**
 * Resource class for handling API and data operation results.
 * This provides states for success, error, and loading.
 * Compatible with the Result class.
 */
sealed class Resource<T> {
   class Success<T>(val data: T) : Resource<T>()
   class Error<T>(val message: String, val exception: Exception? = null) : Resource<T>()
   class Loading<T> : Resource<T>()

   companion object {
       fun <T> success(data: T): Resource<T> = Success(data)
       fun <T> error(message: String, exception: Exception? = null): Resource<T> = Error(message, exception)
       fun <T> loading(): Resource<T> = Loading()
       
       // Convert from Result to Resource
       fun <T> fromResult(result: Result<T>): Resource<T> = when(result) {
           is Result.Success -> success(result.data)
           is Result.Error -> error(result.exception?.message ?: "Unknown error", result.exception)
           is Result.Loading -> loading()
       }
   }

   val isSuccess: Boolean get() = this is Success
   val isError: Boolean get() = this is Error
   val isLoading: Boolean get() = this is Loading

   fun getOrNull(): T? = when (this) {
       is Success -> data
       else -> null
   }

   fun getOrThrow(): T = when (this) {
       is Success -> data
       is Error -> throw exception ?: IllegalStateException(message)
       is Loading -> throw IllegalStateException("Resource is in loading state")
   }
   
   // Convert to Result for compatibility with existing code
   fun toResult(): Result<T> = when(this) {
       is Success -> Result.Success(data)
       is Error -> Result.Error(exception ?: Exception(message)) 
       is Loading -> Result.Loading
   }
}