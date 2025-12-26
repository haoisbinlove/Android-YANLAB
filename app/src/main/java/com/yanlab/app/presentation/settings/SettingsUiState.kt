package com.yanlab.app.presentation.settings

data class ProfileUiModel(
    val userId: String = "",
    val nickname: String = "",
    val signature: String = "",
    val avatarUrl: String? = null
)

enum class EditType {
    NICKNAME,
    SIGNATURE
}

data class EditDialogState(
    val type: EditType,
    val value: String,
    val charLimit: Int,
    val errorMessage: String? = null
)

data class SettingsUiState(
    val profile: ProfileUiModel = ProfileUiModel(),
    val isLoadingProfile: Boolean = true,
    val editDialogState: EditDialogState? = null,
    val isUpdatingProfile: Boolean = false,
    val uiMessage: String? = null,
    val isLoggingOut: Boolean = false,
    val logoutDialogVisible: Boolean = false,
    val clearDataDialogVisible: Boolean = false,
    val clearDataChecked: Boolean = false,
    val clearDataInput: String = "",
    val clearDataError: String? = null,
    val isClearingData: Boolean = false
)
