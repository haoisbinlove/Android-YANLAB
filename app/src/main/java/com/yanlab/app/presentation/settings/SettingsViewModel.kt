package com.yanlab.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.settings.repository.AccountRepository
import com.yanlab.app.domain.settings.repository.AuthRepository
import com.yanlab.app.service.DataManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository,
    private val dataManager: DataManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SettingsEvent>()
    val events = _events.asSharedFlow()

    init {
        observeProfile()
    }

    private fun observeProfile() {
        accountRepository.observeProfile()
            .onEach { profile ->
                _uiState.update {
                    it.copy(
                        profile = ProfileUiModel(
                            userId = profile.userId,
                            nickname = profile.nickname,
                            signature = profile.signature,
                            avatarUrl = profile.avatarUrl
                        ),
                        isLoadingProfile = false
                    )
                }
            }
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoadingProfile = false,
                        uiMessage = throwable.message ?: "加载个人资料失败"
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun openEditDialog(type: EditType) {
        val profile = _uiState.value.profile
        val initial = if (type == EditType.NICKNAME) profile.nickname else profile.signature
        val limit = if (type == EditType.NICKNAME) 20 else 60
        _uiState.update {
            it.copy(editDialogState = EditDialogState(type, initial, limit))
        }
    }

    fun updateEditValue(value: String) {
        val dialog = _uiState.value.editDialogState ?: return
        val truncated = value.take(dialog.charLimit)
        _uiState.update {
            it.copy(
                editDialogState = dialog.copy(
                    value = truncated,
                    errorMessage = validateInput(dialog.type, truncated)
                )
            )
        }
    }

    fun dismissEditDialog() {
        _uiState.update { it.copy(editDialogState = null) }
    }

    fun saveEditValue() {
        val dialog = _uiState.value.editDialogState ?: return
        val validation = validateInput(dialog.type, dialog.value)
        if (validation != null) {
            _uiState.update {
                it.copy(
                    editDialogState = dialog.copy(errorMessage = validation)
                )
            }
            return
        }

        _uiState.update { it.copy(isUpdatingProfile = true) }
        viewModelScope.launch {
            val result = when (dialog.type) {
                EditType.NICKNAME -> accountRepository.updateNickname(dialog.value.trim())
                EditType.SIGNATURE -> accountRepository.updateSignature(dialog.value.trim())
            }
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            editDialogState = null,
                            isUpdatingProfile = false,
                            uiMessage = if (dialog.type == EditType.NICKNAME) "昵称已更新" else "个性签名已更新"
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isUpdatingProfile = false,
                            editDialogState = dialog.copy(errorMessage = throwable.message ?: "更新失败")
                        )
                    }
                }
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(uiMessage = null) }
    }

    fun showComingSoon(message: String) {
        _uiState.update { it.copy(uiMessage = message) }
    }

    fun showLogoutDialog() {
        _uiState.update { it.copy(logoutDialogVisible = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(logoutDialogVisible = false) }
    }

    fun updateAvatar(avatarUri: String) {
        viewModelScope.launch {
            accountRepository.updateAvatar(avatarUri)
                .onSuccess {
                    _uiState.update { it.copy(uiMessage = "头像已更新") }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(uiMessage = throwable.message ?: "头像更新失败") }
                }
        }
    }

    fun confirmLogout() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            authRepository.logout()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            logoutDialogVisible = false,
                            uiMessage = "已退出登录"
                        )
                    }
                    _events.emit(SettingsEvent.LogoutSuccess)
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            logoutDialogVisible = false,
                            uiMessage = throwable.message ?: "退出登录失败"
                        )
                    }
                }
        }
    }

    fun showDataClearDialog() {
        _uiState.update {
            it.copy(
                clearDataDialogVisible = true,
                clearDataChecked = false,
                clearDataInput = "",
                clearDataError = null
            )
        }
    }

    fun dismissDataClearDialog() {
        _uiState.update {
            it.copy(clearDataDialogVisible = false, clearDataError = null)
        }
    }

    fun toggleClearDataConsent(checked: Boolean) {
        _uiState.update { it.copy(clearDataChecked = checked, clearDataError = null) }
    }

    fun updateClearDataInput(value: String) {
        _uiState.update { it.copy(clearDataInput = value.take(8), clearDataError = null) }
    }

    fun confirmClearData() {
        val state = _uiState.value
        if (state.isClearingData) return
        val required = requiredVerificationCode()
        if (!state.clearDataChecked) {
            _uiState.update { it.copy(clearDataError = "请勾选确认条款") }
            return
        }
        if (state.clearDataInput.trim() != required) {
            _uiState.update { it.copy(clearDataError = "请输入账号 ID 后四位：$required") }
            return
        }
        _uiState.update { it.copy(isClearingData = true, clearDataError = null) }
        viewModelScope.launch {
            dataManager.clearAll()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isClearingData = false,
                            clearDataDialogVisible = false,
                            clearDataChecked = false,
                            clearDataInput = "",
                            uiMessage = "数据已清理，请重新登录"
                        )
                    }
                    _events.emit(SettingsEvent.DataCleared)
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isClearingData = false,
                            clearDataError = throwable.message ?: "清理失败，请稍后重试"
                        )
                    }
                }
        }
    }

    private fun requiredVerificationCode(): String {
        val id = _uiState.value.profile.userId
        if (id.isBlank()) return "0000"
        return if (id.length >= 4) id.takeLast(4) else id
    }

    private fun validateInput(type: EditType, value: String): String? {
        val trimmed = value.trim()
        return when (type) {
            EditType.NICKNAME -> when {
                trimmed.length < 2 -> "昵称至少 2 个字符"
                trimmed.length > 20 -> "昵称不超过 20 个字符"
                else -> null
            }
            EditType.SIGNATURE -> if (trimmed.length > 60) "签名不超过 60 个字符" else null
        }
    }
}

sealed interface SettingsEvent {
    object LogoutSuccess : SettingsEvent
    object DataCleared : SettingsEvent
}
