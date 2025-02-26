package com.example.upscmate.ui.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.ui.components.common.ErrorMessage
import com.example.upscmate.ui.components.common.LoadingIndicator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import org.xml.sax.ErrorHandler

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(
        val message: String,
        val type: ErrorType = ErrorType.GENERAL
    ) : UiState<Nothing>
}

enum class ErrorType {
    NETWORK,
    DATABASE,
    VALIDATION,
    GENERAL
}

sealed interface UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent
    data class ShowError(val message: String) : UiEvent
    object NavigateBack : UiEvent
}

abstract class BaseViewModel : ViewModel() {
    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events

    protected fun emitEvent(event: UiEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    protected fun showError(message: String, @Suppress("UNUSED_PARAMETER") type: ErrorType = ErrorType.GENERAL) {
        emitEvent(UiEvent.ShowError(message))
    }

    protected fun showSnackbar(message: String) {
        emitEvent(UiEvent.ShowSnackbar(message))
    }

    protected fun navigateBack() {
        emitEvent(UiEvent.NavigateBack)
    }
}

@Composable
fun <T> HandleUiState(
    uiState: UiState<T>,
    onSuccess: @Composable (T) -> Unit,
    onError: @Composable (String, ErrorType, () -> Unit) -> Unit = { message, _, retry ->
        ErrorMessage(
            message = message,
            onRetry = retry
        )
    },
    onLoading: @Composable () -> Unit = {
        LoadingIndicator()
    },
    onRetry: () -> Unit = {}
) = when (uiState) {
    is UiState.Success -> onSuccess(uiState.data)
    is UiState.Error -> onError(uiState.message, uiState.type, onRetry)
    is UiState.Loading -> onLoading()
}

@Composable
fun HandleEvents(
    events: Flow<UiEvent>,
    onShowSnackbar: (String) -> Unit,
    onShowError: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        val eventHandler: (UiEvent) -> Unit = { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> onShowSnackbar(event.message)
                is UiEvent.ShowError -> onShowError(event.message)
                is UiEvent.NavigateBack -> onNavigateBack()
            }
        }
        events.collect(eventHandler)
    }
}

@Composable
fun rememberDialogState(initial: Boolean = false): DialogState {
    var isVisible by rememberSaveable { mutableStateOf(initial) }
    return DialogState(
        isVisible = isVisible,
        show = { isVisible = true },
        dismiss = { isVisible = false }
    )
}

data class DialogState(
    val isVisible: Boolean,
    val show: () -> Unit,
    val dismiss: () -> Unit
)