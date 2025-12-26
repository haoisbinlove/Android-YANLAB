package com.yanlab.app.data.auth.repository

import com.yanlab.app.data.auth.api.AuthTokenResponse
import com.yanlab.app.data.auth.api.LoginRequest
import com.yanlab.app.data.auth.api.PocketBaseAuthApi
import com.yanlab.app.data.auth.api.RegisterRequest
import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.data.remote.interceptor.AuthInterceptor
import com.yanlab.app.domain.auth.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val api: PocketBaseAuthApi,
    private val authInterceptor: AuthInterceptor
) : AuthRepository {

    private val authState = MutableStateFlow(false)

    init {
        // 读取本地 token 初始化登录状态（默认维持 30 天）
        runBlocking {
            val token = preferencesManager.authToken.first()
            if (token.isNullOrBlank()) {
                authState.value = false
                authInterceptor.setAuthToken(null)
                return@runBlocking
            }

            val now = System.currentTimeMillis()
            val savedAt = preferencesManager.authTokenSavedAt.first()
            val effectiveSavedAt = if (savedAt <= 0L) {
                preferencesManager.setAuthTokenSavedAt(now)
                now
            } else {
                savedAt
            }

            val expired = now - effectiveSavedAt > AUTH_VALIDITY_MILLIS
            if (expired) {
                preferencesManager.clearAuthToken()
                authState.value = false
                authInterceptor.setAuthToken(null)
            } else {
                authState.value = true
                authInterceptor.setAuthToken(token)
            }
        }
    }

    override fun isLoggedIn(): Boolean = authState.value

    override fun observeAuthState(): Flow<Boolean> = authState.asStateFlow()

    override suspend fun register(email: String, pass: String): Result<Unit> {
        return runCatching {
            if (email.isBlank() || pass.isBlank()) error("邮箱或密码不能为空")
            val resp = api.register(
                RegisterRequest(
                    email = email,
                    password = pass,
                    passwordConfirm = pass
                )
            )
            persistAuth(AuthTokenResponse(token = "local_token_${resp.id}", record = resp))
        }
    }

    override suspend fun login(email: String, pass: String): Result<Unit> {
        return runCatching {
            if (email.isBlank() || pass.isBlank()) error("邮箱或密码不能为空")
            val resp = api.login(LoginRequest(identity = email, password = pass))
            persistAuth(resp)
        }
    }

    override suspend fun logout() {
        preferencesManager.clearAuthToken()
        preferencesManager.clearUserId()
        preferencesManager.clearProfileInfo()
        authState.value = false
        authInterceptor.setAuthToken(null)
    }

    private suspend fun persistAuth(resp: AuthTokenResponse) {
        preferencesManager.setAuthToken(resp.token)
        preferencesManager.setAuthTokenSavedAt(System.currentTimeMillis())
        authInterceptor.setAuthToken(resp.token)
        val record = resp.record
        preferencesManager.setUserId(record.id)
        record.nickname?.let { preferencesManager.setProfileNickname(it) }
        record.signature?.let { preferencesManager.setProfileSignature(it) }
        record.avatar?.let { preferencesManager.setProfileAvatar(it) }
        authState.value = true
    }

    private companion object {
        private const val AUTH_VALIDITY_MILLIS = 30L * 24 * 60 * 60 * 1000
    }
}
