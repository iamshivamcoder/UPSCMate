package com.example.upscmate.domain.util

/**
 * A generic class that holds a value with its loading status.
 * @param <T>
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable, val message: String = exception.localizedMessage ?: "An unexpected error occurred") : Result<Nothing>()
    object Loading : Result<Nothing>()
    
    /**
     * Returns true if this is a Success result
     */
    val isSuccess: Boolean get() = this is Success
    
    /**
     * Returns true if this is an Error result
     */
    val isError: Boolean get() = this is Error
    
    /**
     * Returns true if this is a Loading result
     */
    val isLoading: Boolean get() = this is Loading
    
    /**
     * Returns the Success value or null
     */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }
    
    /**
     * Maps the Success value using the provided transform function
     */
    inline fun <R> map(transform: (T) -> R): Result<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Error -> Error(exception, message)
            is Loading -> Loading
        }
    }
    
    /**
     * Executes the given block if this is a Success result
     */
    inline fun onSuccess(block: (T) -> Unit): Result<T> {
        if (this is Success) block(data)
        return this
    }
    
    /**
     * Executes the given block if this is an Error result
     */
    inline fun onError(block: (message: String, exception: Throwable) -> Unit): Result<T> {
        if (this is Error) block(message, exception)
        return this
    }
    
    /**
     * Executes the given block if this is a Loading result
     */
    inline fun onLoading(block: () -> Unit): Result<T> {
        if (this is Loading) block()
        return this
    }
    
    companion object {
        /**
         * Creates a Success result with the given value
         */
        fun <T> success(data: T): Result<T> = Success(data)
        
        /**
         * Creates an Error result with the given exception
         */
        fun error(exception: Throwable, message: String = exception.localizedMessage ?: "An unexpected error occurred"): Result<Nothing> = 
            Error(exception, message)
        
        /**
         * Creates a Loading result
         */
        fun <T> loading(): Result<T> = Loading
        
        /**
         * Wraps a suspending operation in a Result
         */
        suspend fun <T> of(block: suspend () -> T): Result<T> {
            return try {
                Success(block())
            } catch (e: Exception) {
                Error(e)
            }
        }
    }
}