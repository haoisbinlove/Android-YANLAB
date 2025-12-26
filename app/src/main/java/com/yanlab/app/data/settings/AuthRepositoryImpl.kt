package com.yanlab.app.data.settings

import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.domain.settings.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val preferencesManager: PreferencesManager
) : AuthRepository {

    override suspend fun logout(): Result<Unit> {
        return runCatching {
            preferencesManager.clearAuthToken()
            preferencesManager.clearUserId()
            preferencesManager.clearProfileInfo()
        }
    }
}
