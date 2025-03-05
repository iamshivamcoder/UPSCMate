package com.example.upscmate.util

/**
* Resource class for handling API and data operation results.
* This provides states for success, error, and loading.
*/
sealed class Resource<T> {
   class Success<T>(val data: T) : Resource<T>()
   class Error<T>(val message: String, val exception: Exception? = null) : Resource<T>()
   class Loading<T> : Resource<T>()

   companion object {
       fun <T> success(data: T): Resource<T> = Success(data)
       fun <T> error(message: String, exception: Exception? = null): Resource<T> = Error(message, exception)
       fun <T> loading(): Resource<T> = Loading()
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
}