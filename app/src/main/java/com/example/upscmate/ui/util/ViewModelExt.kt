package com.example.upscmate.ui.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.domain.util.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

/**
 * Helper function to collect a Flow safely within a ViewModel
 */
fun <T> ViewModel.safeCollect(
    flow: Flow<T>,
    onStart: () -> Unit = {},
    onSuccess: (T) -> Unit,
    onError: (Throwable) -> Unit,
    dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    viewModelScope.launch {
        flow
            .flowOn(dispatcher)
            .onStart { onStart() }
            .catch { onError(it) }
            .collect { onSuccess(it) }
    }
}

/**
 * Helper function to collect a Flow and convert it to a Result
 */
fun <T> ViewModel.collectAsResult(
    flow: Flow<T>,
    resultFlow: MutableStateFlow<Result<T>>,
    dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    viewModelScope.launch {
        flow
            .flowOn(dispatcher)
            .onStart { resultFlow.value = Result.Loading }
            .catch { resultFlow.value = Result.Error(it) }
            .collect { resultFlow.value = Result.Success(it) }
    }
}

/**
 * Extension function to convert a Flow to a Result Flow
 */
fun <T> Flow<T>.asResult(dispatcher: CoroutineDispatcher = Dispatchers.IO): Flow<Result<T>> {
    return this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { emit(Result.Error(it)) }
        .flowOn(dispatcher)
}

/**
 * Helper function to execute a suspend operation safely and emit the result
 */
fun <T> ViewModel.launchSafe(
    resultFlow: MutableStateFlow<Result<T>>,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    block: suspend () -> T
) {
    viewModelScope.launch(dispatcher) {
        resultFlow.value = Result.Loading
        try {
            val result = block()
            resultFlow.value = Result.Success(result)
        } catch (e: Exception) {
            resultFlow.value = Result.Error(e)
        }
    }
}