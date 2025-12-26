package com.yanlab.app.service.ai.provider

import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import kotlinx.coroutines.flow.Flow

interface AIProvider {
    val id: String
    val displayName: String

    /** 是否可以被选用，例如网络可用、密钥配置正确等 */
    suspend fun isAvailable(): Boolean = true

    fun stream(request: AIRequest): Flow<AIEvent>
}
