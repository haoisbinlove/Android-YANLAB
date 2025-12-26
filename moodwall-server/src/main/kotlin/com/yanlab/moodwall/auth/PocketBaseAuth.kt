package com.yanlab.moodwall.auth

import com.yanlab.moodwall.plugins.UnauthorizedException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable

/**
 * PocketBase 鉴权客户端，通过调用 `/api/collections/users/auth-refresh` 校验 Bearer Token。
 */
class PocketBaseAuth(
    private val baseUrl: String,
    private val client: HttpClient = defaultClient()
) {
    suspend fun requireUserId(authorizationHeader: String?): String {
        return resolveUserId(authorizationHeader)
            ?: throw UnauthorizedException("请先登录")
    }

    suspend fun resolveUserId(authorizationHeader: String?): String? {
        val token = authorizationHeader
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.removePrefix("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return null

        val response: HttpResponse = client.post("$baseUrl/api/collections/users/auth-refresh") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }

        if (!response.status.isSuccess()) {
            throw UnauthorizedException("登录状态已过期")
        }

        val payload = response.body<AuthRefreshResponse>()
        return payload.record?.id ?: throw UnauthorizedException("无效用户")
    }

    companion object {
        private fun defaultClient(): HttpClient = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(
                    kotlinx.serialization.json.Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    }
                )
            }
            install(Logging) {
                level = LogLevel.NONE
            }
        }
    }
}

@Serializable
private data class AuthRefreshResponse(
    val record: Record? = null
) {
    @Serializable
    data class Record(val id: String)
}
