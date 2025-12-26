package com.yanlab.app.data.settings

import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.domain.settings.model.UserProfile
import com.yanlab.app.domain.settings.repository.AccountRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull

class AccountRepositoryImpl @Inject constructor(
    private val preferencesManager: PreferencesManager
) : AccountRepository {

    override fun observeProfile(): Flow<UserProfile> {
        return combine(
            preferencesManager.userId,
            preferencesManager.profileNickname,
            preferencesManager.profileSignature,
            preferencesManager.profileAvatar
        ) { userId, nickname, signature, avatar ->
            UserProfile(
                userId = userId ?: DEFAULT_USER_ID,
                nickname = nickname ?: "Yan友",
                signature = signature ?: "记录当下的小情绪～",
                avatarUrl = avatar
            )
        }
    }

    override suspend fun updateNickname(nickname: String): Result<Unit> {
        return runCatching {
            ensureUserIdExists()
            preferencesManager.setProfileNickname(nickname)
        }
    }

    override suspend fun updateSignature(signature: String): Result<Unit> {
        return runCatching {
            ensureUserIdExists()
            preferencesManager.setProfileSignature(signature)
        }
    }

    override suspend fun updateAvatar(avatar: String): Result<Unit> {
        return runCatching {
            ensureUserIdExists()
            preferencesManager.setProfileAvatar(avatar)
        }
    }

    private suspend fun ensureUserIdExists(): String {
        val existing = preferencesManager.userId.firstOrNull()
        if (!existing.isNullOrBlank()) {
            return existing
        }
        val generated = "YANLAB-${System.currentTimeMillis() % 10000}"
        preferencesManager.setUserId(generated)
        return generated
    }

    private companion object {
        const val DEFAULT_USER_ID = "YANLAB-0001"
    }
}
