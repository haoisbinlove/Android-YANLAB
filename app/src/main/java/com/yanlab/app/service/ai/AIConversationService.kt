package com.yanlab.app.service.ai

import com.yanlab.app.data.ai.local.AIPreferences
import com.yanlab.app.domain.ai.model.AIErrorCode
import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.service.ai.provider.AIProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.buildList
import kotlin.jvm.JvmSuppressWildcards
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

@Singleton
class AIConversationService @Inject constructor(
    private val providers: List<@JvmSuppressWildcards AIProvider>,
    private val preferences: AIPreferences
) {

    private val tag = "AIConversationSvc"

    fun streamConversation(request: AIRequest): Flow<AIEvent> = flow {
        val provider = selectProvider()
        val localFallback = providers.firstOrNull { it.id == LOCAL_PROVIDER_ID } ?: provider

        val stream = provider.stream(request).catch { cause ->
            if (provider.id != localFallback.id) {
                emitAll(localFallback.stream(request))
            } else {
                throw cause
            }
        }
        emitAll(stream)
    }.catch { throwable ->
        emit(
            AIEvent.Error(
                conversationId = request.conversationId,
                code = AIErrorCode.UNKNOWN,
                message = throwable.message ?: "AI 服务暂时不可用"
            )
        )
    }

    private suspend fun selectProvider(): AIProvider {
        val preferredId = preferences.preferredProvider.first()
        val sorted = buildList {
            providers.firstOrNull { it.id == preferredId }?.let { add(it) }
            addAll(providers)
        }.distinctBy { it.id }

        sorted.forEach { candidate ->
            val available = runCatching { candidate.isAvailable() }.getOrDefault(false)
            android.util.Log.d(tag, "provider ${candidate.id} available=$available")
        }

        for (candidate in sorted) {
            if (runCatching { candidate.isAvailable() }.getOrDefault(false)) {
                return candidate
            }
        }
        return providers.first()
    }

    companion object {
        private const val LOCAL_PROVIDER_ID = "local"
    }
}
