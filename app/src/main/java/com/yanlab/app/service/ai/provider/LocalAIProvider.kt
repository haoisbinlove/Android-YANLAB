package com.yanlab.app.service.ai.provider

import com.yanlab.app.data.ai.prompt.SystemPromptProvider
import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.domain.ai.model.AIResponse
import com.yanlab.app.domain.ai.model.KnowledgeEntry
import com.yanlab.app.domain.ai.model.MessageRole
import com.yanlab.app.domain.ai.model.ProviderTag
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

@Singleton
class LocalAIProvider @Inject constructor(
    private val promptProvider: SystemPromptProvider
) : AIProvider {

    override val id: String = "local"
    override val displayName: String = "YanYan 本地助手"

    override fun stream(request: AIRequest): Flow<AIEvent> = flow {
        val knowledge = promptProvider.loadKnowledgeBase()
        val reply = composeReply(request, knowledge)
        val preview = reply.lines().firstOrNull().orEmpty()

        emit(
            AIEvent.Delta(
                conversationId = request.conversationId,
                text = preview,
                provider = ProviderTag.Local
            )
        )

        delay(180)

        emit(
            AIEvent.Final(
                AIResponse(
                    conversationId = request.conversationId,
                    content = reply,
                    provider = ProviderTag.Local
                )
            )
        )
    }

    private suspend fun composeReply(
        request: AIRequest,
        knowledge: List<KnowledgeEntry>
    ): String {
        val userMessage = request.messages.lastOrNull { it.role == MessageRole.USER }
            ?.content
            ?.trim()
            .orEmpty()
        val matched = findKnowledge(userMessage, knowledge)

        val suggestion = when {
            userMessage.contains("学习") || userMessage.contains("复习") ->
                "我可以帮你安排复习节奏，也能结合规划板块看看待办哦。"

            userMessage.contains("娱乐") || userMessage.contains("放松") ->
                "试试娱乐板块的新番茄休息曲目，5 分钟闪充一下大脑。"

            userMessage.contains("规划") || userMessage.contains("提醒") ->
                "规划板块的智能提醒和番茄钟已经准备好，随时可以接力。"

            else -> "我会一直陪你继续探索，如有需要随时叫我。"
        }

        val knowledgeLine = matched?.let { "\n\n📘 ${it.answer}" } ?: ""

        return buildString {
            appendLine("嗨，我是 YanYan 的哆啦 AI 实验助手！")
            if (userMessage.isNotEmpty()) {
                appendLine("我刚刚收到你的想法：\n『$userMessage』")
            }
            appendLine("我建议：")
            appendLine("1. $suggestion")
            appendLine("2. 若需要跨模块联动，点击提醒气泡即可创建待办。")
            append(knowledgeLine)
        }.trim()
    }

    private fun findKnowledge(input: String, knowledge: List<KnowledgeEntry>): KnowledgeEntry? {
        if (input.isBlank()) return null
        val normalized = input.lowercase()
        return knowledge.firstOrNull { entry ->
            entry.question.lowercase().contains(normalized) ||
                entry.tags.any { tag -> normalized.contains(tag.lowercase()) }
        }
    }
}
