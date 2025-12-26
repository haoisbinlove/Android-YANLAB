package com.yanlab.app.domain.settings.repository

interface AuthRepository {
    suspend fun logout(): Result<Unit>
}
