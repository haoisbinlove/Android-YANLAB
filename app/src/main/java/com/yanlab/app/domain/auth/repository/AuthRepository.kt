package com.yanlab.app.domain.auth.repository

import kotlinx.coroutines.flow.Flow

/**
 * 轻量认证仓库（本地占位实现，后续可替换为自建后端）
 */
interface AuthRepository {
    fun isLoggedIn(): Boolean
    fun observeAuthState(): Flow<Boolean>
    suspend fun register(email: String, pass: String): Result<Unit>
    suspend fun login(email: String, pass: String): Result<Unit>
    suspend fun logout()
}
