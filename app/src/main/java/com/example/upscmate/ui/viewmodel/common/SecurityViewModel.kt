package com.example.upscmate.ui.viewmodel.common

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.export.ExportResult
import com.example.upscmate.data.export.UserDataExporter
import com.example.upscmate.data.preferences.LoginHistoryEntry
import com.example.upscmate.data.preferences.LoginHistoryStore
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.util.consent.ConsentManager
import com.example.upscmate.util.consent.DataCollectionSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SecurityUiState {
    data object Initial : SecurityUiState()
    data object Loading : SecurityUiState()
    data class Success(val message: String) : SecurityUiState()
    data class Error(val message: String) : SecurityUiState()
}

sealed class SecurityEvent {
    data class ChangePassword(val currentPassword: String, val newPassword: String) : SecurityEvent()
    data class EnableTwoFactor(val enable: Boolean) : SecurityEvent()
    data class DeleteAccountData(val password: String) : SecurityEvent()
    data object ExportData : SecurityEvent()
    data class UpdatePrivacySettings(val setting: String, val value: Any) : SecurityEvent()
    data object ClearState : SecurityEvent()
}

@HiltViewModel
class SecurityViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataExporter: UserDataExporter,
    private val loginHistoryStore: LoginHistoryStore,
    private val consentManager: ConsentManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<SecurityUiState>(SecurityUiState.Initial)
    val uiState: StateFlow<SecurityUiState> = _uiState.asStateFlow()

    private val _loginHistory = MutableStateFlow<List<LoginHistoryEntry>>(emptyList())
    val loginHistory: StateFlow<List<LoginHistoryEntry>> = _loginHistory.asStateFlow()

    private val _exportResult = MutableStateFlow<ExportResult?>(null)
    val exportResult: StateFlow<ExportResult?> = _exportResult.asStateFlow()

    private val _mfaEnrolledCount = MutableStateFlow(0)
    val mfaEnrolledCount: StateFlow<Int> = _mfaEnrolledCount.asStateFlow()

    val dataCollectionSettings: StateFlow<DataCollectionSettings> = consentManager.dataCollectionSettings

    init {
        refreshSecurityMetadata()
    }

    fun refreshSecurityMetadata() {
        val uid = authRepository.getCurrentUserId()
        _loginHistory.value = if (!uid.isNullOrBlank()) loginHistoryStore.getLoginHistory(uid) else emptyList()
        _mfaEnrolledCount.value = authRepository.getEnrolledMfaFactorCount()
    }

    fun clearExportResult() {
        _exportResult.value = null
    }

    fun consumeExportUri(): Uri? = _exportResult.value?.contentUri

    fun onEvent(event: SecurityEvent) {
        when (event) {
            is SecurityEvent.ChangePassword -> changePassword(event.currentPassword, event.newPassword)
            is SecurityEvent.EnableTwoFactor -> enableTwoFactor(event.enable)
            is SecurityEvent.DeleteAccountData -> deleteAccountData(event.password)
            is SecurityEvent.ExportData -> exportUserData()
            is SecurityEvent.UpdatePrivacySettings -> updatePrivacySetting(event.setting, event.value)
            is SecurityEvent.ClearState -> _uiState.value = SecurityUiState.Initial
        }
    }

    private fun changePassword(currentPassword: String, newPassword: String) {
        if (_uiState.value is SecurityUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = SecurityUiState.Loading
            try {
                val reauth = authRepository.reauthenticate(currentPassword)
                if (reauth.isSuccess) {
                    authRepository.changePassword(newPassword)
                        .onSuccess {
                            _uiState.value = SecurityUiState.Success("Password changed successfully")
                        }
                        .onFailure { error ->
                            _uiState.value = SecurityUiState.Error(error.message ?: "Failed to change password")
                        }
                } else {
                    _uiState.value = SecurityUiState.Error(
                        reauth.exceptionOrNull()?.message ?: "Current password is incorrect"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SecurityUiState.Error("Error: ${e.message}")
            }
        }
    }

    private fun enableTwoFactor(enable: Boolean) {
        if (_uiState.value is SecurityUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = SecurityUiState.Loading
            try {
                authRepository.enableTwoFactorAuth(enable)
                    .onSuccess {
                        _mfaEnrolledCount.value = authRepository.getEnrolledMfaFactorCount()
                        val message = if (enable) "Two-factor authentication enabled"
                        else "Two-factor authentication disabled"
                        _uiState.value = SecurityUiState.Success(message)
                    }
                    .onFailure { error ->
                        _uiState.value = SecurityUiState.Error(
                            error.message ?: "Two-factor setup requires phone or authenticator enrollment."
                        )
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SecurityUiState.Error("Error: ${e.message}")
            }
        }
    }

    private fun deleteAccountData(password: String) {
        if (_uiState.value is SecurityUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = SecurityUiState.Loading
            try {
                val reauth = authRepository.reauthenticate(password)
                if (reauth.isSuccess) {
                    authRepository.deleteAccountData()
                        .onSuccess {
                            _uiState.value = SecurityUiState.Success("Account deleted successfully")
                        }
                        .onFailure { error ->
                            _uiState.value = SecurityUiState.Error(error.message ?: "Failed to delete account data")
                        }
                } else {
                    _uiState.value = SecurityUiState.Error(
                        reauth.exceptionOrNull()?.message ?: "Password is incorrect"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SecurityUiState.Error("Error: ${e.message}")
            }
        }
    }

    private fun exportUserData() {
        if (_uiState.value is SecurityUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = SecurityUiState.Loading
            try {
                val userId = authRepository.getCurrentUserId()
                    ?: throw IllegalStateException("Please sign in to export your data.")
                val exported = userDataExporter.exportUserDataJson(userId)
                _exportResult.value = exported
                _uiState.value = SecurityUiState.Success("Export ready: ${exported.summary}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SecurityUiState.Error("Export failed: ${e.message}")
            }
        }
    }

    private fun updatePrivacySetting(setting: String, value: Any) {
        if (value is Boolean) {
            consentManager.updateDataCollectionSetting(setting, value)
            _uiState.value = SecurityUiState.Success("Privacy setting saved")
        }
    }
}