package com.yanlab.app.domain.settings.repository

import com.yanlab.app.domain.settings.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeProfile(): Flow<UserProfile>
    suspend fun updateNickname(nickname: String): Result<Unit>
    suspend fun updateSignature(signature: String): Result<Unit>
    suspend fun updateAvatar(avatar: String): Result<Unit>
}
