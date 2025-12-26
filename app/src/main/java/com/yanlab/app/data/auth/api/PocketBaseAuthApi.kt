package com.yanlab.app.data.auth.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

interface PocketBaseAuthApi {
    @POST("api/collections/users/auth-with-password")
    suspend fun login(@Body body: LoginRequest): AuthTokenResponse

    @POST("api/collections/users/records")
    suspend fun register(@Body body: RegisterRequest): UserRecordResponse
}

@Serializable
data class LoginRequest(
    val identity: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    @SerialName("passwordConfirm")
    val passwordConfirm: String,
    val accountId: String? = null,
    val nickname: String? = null,
    val avatar: String? = null,
    val signature: String? = null
)

@Serializable
data class AuthTokenResponse(
    val token: String,
    val record: UserRecordResponse
)

@Serializable
data class UserRecordResponse(
    val id: String,
    val email: String? = null,
    val username: String? = null,
    val accountId: String? = null,
    val nickname: String? = null,
    val avatar: String? = null,
    val signature: String? = null,
    @SerialName("created")
    val createdAt: String? = null,
    @SerialName("updated")
    val updatedAt: String? = null
)
