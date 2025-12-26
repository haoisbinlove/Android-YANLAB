package com.yanlab.moodwall.plugins

import com.yanlab.moodwall.auth.PocketBaseAuth
import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import java.util.UUID

class UnauthorizedException(message: String) : RuntimeException(message)

suspend fun ApplicationCall.requireUserId(auth: PocketBaseAuth): String =
    auth.requireUserId(request.headers[HttpHeaders.Authorization])

suspend fun ApplicationCall.optionalUserId(auth: PocketBaseAuth): String? =
    auth.resolveUserId(request.headers[HttpHeaders.Authorization])

fun ApplicationCall.requireUuidParam(name: String): UUID {
    val value = parameters[name] ?: throw IllegalArgumentException("缺少参数 $name")
    return runCatching { UUID.fromString(value) }
        .getOrElse { throw IllegalArgumentException("无效的 $name") }
}
