package com.example.upscmate.ui.viewmodel.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Base ViewModel with common patterns to reduce duplication
 * 
 * Usage:
 * ```kotlin
 * @HiltViewModel
 * class MyViewModel @Inject constructor(
 *     private val repository: MyRepository
 * ) : BaseViewModel<MyUiState>(MyUiState()) {
 *     
 *     fun loadData() = launchWithLoading {
 *         val data = repository.getData()
 *         updateState { it.copy(data = data) }
 *     }
 * }
 * ```
 */
abstract class BaseViewModel<T : UiState>(
    initialState: T,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    protected val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<T> = _uiState.asStateFlow()

    init {
        // Set the current ViewModel as a custom key in Crashlytics
        try {
            FirebaseCrashlytics.getInstance().setCustomKey("current_viewmodel", this::class.simpleName ?: "UnknownViewModel")
        } catch (e: Exception) {
            // Ignore if Crashlytics is not initialized in tests
        }
    }

    /**
     * Launch a coroutine with automatic loading state management and error handling
     */
    protected fun launchWithLoading(
        dispatcher: CoroutineDispatcher = defaultDispatcher,
        onError: ((String) -> Unit)? = null,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch(dispatcher) {
            try {
                setLoading(true)
                clearError()
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "[${this@BaseViewModel::class.simpleName}] Operation failed")
                val errorMessage = e.message ?: "Unknown error occurred"
                setError(errorMessage)
                onError?.invoke(errorMessage)
            } finally {
                setLoading(false)
            }
        }
    }

    /**
     * Launch a coroutine without automatic loading state
     */
    protected fun launch(
        dispatcher: CoroutineDispatcher = defaultDispatcher,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch(dispatcher) {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "[${this@BaseViewModel::class.simpleName}] Operation failed")
                setError(e.message ?: "Unknown error occurred")
            }
        }
    }

    /**
     * Update UI state
     */
    protected fun updateState(update: (T) -> T) {
        _uiState.update(update)
    }

    /**
     * Set loading state
     */
    protected open fun setLoading(isLoading: Boolean) {
        _uiState.update { it.copyCommon(isLoading = isLoading) as T }
    }

    /**
     * Set error message
     */
    protected open fun setError(error: String?) {
        _uiState.update { it.copyCommon(error = error) as T }
    }

    /**
     * Clear error message - public for UI to call
     */
    fun clearError() {
        setError(null)
    }

    /**
     * Set message (for success notifications, etc.)
     */
    protected open fun setMessage(message: String?) {
        _uiState.update { it.copyCommon(message = message) as T }
    }
}

/**
 * Base interface that all UI states should implement
 * This allows BaseViewModel to manage common properties
 */
interface UiState {
    val isLoading: Boolean
    val error: String?
    val message: String?

    fun copyCommon(
        isLoading: Boolean = this.isLoading,
        error: String? = this.error,
        message: String? = this.message
    ): UiState
}
