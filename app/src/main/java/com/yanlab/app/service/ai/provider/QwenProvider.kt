package com.yanlab.app.service.ai.provider

import com.alibaba.dashscope.aigc.completion.ChatCompletionParam
import com.alibaba.dashscope.aigc.completion.ChatCompletionUsage
import com.alibaba.dashscope.aigc.completion.ChatCompletions
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationUsage
import com.alibaba.dashscope.common.Message
import com.alibaba.dashscope.common.MultiModalMessage
import com.alibaba.dashscope.common.Role
import com.alibaba.dashscope.exception.ApiException
import com.alibaba.dashscope.exception.NoApiKeyException
import com.alibaba.dashscope.exception.UploadFileException
import com.alibaba.dashscope.utils.Constants
import com.yanlab.app.BuildConfig
import com.yanlab.app.data.ai.prompt.SystemPromptProvider
import com.yanlab.app.domain.ai.model.AIErrorCode
import com.yanlab.app.domain.ai.model.AIEvent
import com.yanlab.app.domain.ai.model.AIRequest
import com.yanlab.app.domain.ai.model.AIResponse
import com.yanlab.app.domain.ai.model.AttachmentType
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.InteractionMode
import com.yanlab.app.domain.ai.model.MessageRole
import com.yanlab.app.domain.ai.model.ProviderTag
import com.yanlab.app.domain.ai.model.TokenUsage
import com.yanlab.app.domain.ai.model.PromptExample
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import android.util.Log

@Singleton
class QwenProvider @Inject constructor(
    private val promptProvider: SystemPromptProvider
) : AIProvider {

    override val id: String = "qwen"
    override val displayName: String = "通义千问"

    private val chatClient by lazy { ChatCompletions() }
    private val visionClient by lazy { MultiModalConversation() }
    private val tag = "QwenProvider"

    override suspend fun isAvailable(): Boolean = BuildConfig.QWEN_API_KEY.isNotBlank()

    override fun stream(request: AIRequest): Flow<AIEvent> = flow<AIEvent> {
        Log.d(tag, "stream start mode=${request.mode} messages=${request.messages.size}")
        if (!isAvailable()) {
            Log.w(tag, "QWEN_API_KEY is blank")
            throw NoApiKeyException()
        }
        configureDashScope()

        val systemPrompt = composeSystemPrompt(promptProvider.loadSystemPrompt().content)
        val fewShots = promptProvider.loadFewShots()

        val aiResponse = if (request.requiresVision()) {
            Log.d(tag, "routing to vision provider")
            handleVisionRequest(request, systemPrompt)
        } else {
            Log.d(tag, "routing to text provider (fewShots=${fewShots.size})")
            handleTextRequest(request, systemPrompt, fewShots)
        }
        Log.d(tag, "Qwen response length=${aiResponse.content.length}")
        emit(AIEvent.Final(aiResponse))
    }.catch { throwable ->
        Log.e(tag, "stream error", throwable)
        emit(
            AIEvent.Error(
                conversationId = request.conversationId,
                code = throwable.toErrorCode(),
                message = throwable.readableMessage()
            )
        )
    }

    private suspend fun handleTextRequest(
        request: AIRequest,
        systemPrompt: String,
        fewShots: List<PromptExample>
    ): AIResponse {
        val dashMessages = buildChatMessages(systemPrompt, fewShots, request.messages)
        val param = ChatCompletionParam.builder()
            .model(TEXT_MODEL)
            .messages(dashMessages)
            .temperature(TEXT_TEMPERATURE)
            .user(request.locale)
            .build()

        val completion = withContext(Dispatchers.IO) {
            Log.d(tag, "calling DashScope text API")
            chatClient.call(param)
        }
        val content = completion.choices
            ?.firstOrNull()
            ?.message
            ?.content
            ?.trim()
            .orEmpty()

        Log.d(tag, "text API finishReason=${completion.choices?.firstOrNull()?.finishReason}")
        return AIResponse(
            conversationId = request.conversationId,
            content = content.ifBlank { "（通义千问没有返回内容）" },
            provider = ProviderTag.Qwen,
            usage = completion.usage.toTokenUsage()
        )
    }

    private suspend fun handleVisionRequest(
        request: AIRequest,
        systemPrompt: String
    ): AIResponse {
        val multiMessages = buildMultiModalMessages(request, systemPrompt)
        val builder = MultiModalConversationParam.builder()
            .model(VISION_MODEL)
            .temperature(VISION_TEMPERATURE)
        multiMessages.forEach { builder.message(it) }
        val param = builder.build()

        val result = withContext(Dispatchers.IO) {
            Log.d(tag, "calling DashScope vision API with ${multiMessages.size} messages")
            visionClient.call(param)
        }
        val content = result.extractText().ifBlank { "（通义千问未返回多模态内容）" }

        return AIResponse(
            conversationId = request.conversationId,
            content = content,
            provider = ProviderTag.Qwen,
            usage = result.usage.toTokenUsage()
        )
    }

    private fun buildChatMessages(
        systemPrompt: String,
        fewShots: List<PromptExample>,
        history: List<ChatMessage>
    ): List<Message> {
        val dashMessages = mutableListOf(
            Message.builder()
                .role(Role.SYSTEM.value)
                .content(systemPrompt)
                .build()
        )

        fewShots.forEach { example ->
            dashMessages += Message.builder()
                .role(Role.USER.value)
                .content(example.question)
                .build()
            dashMessages += Message.builder()
                .role(Role.ASSISTANT.value)
                .content(example.answer)
                .build()
        }

        history.forEach { message ->
            dashMessages += Message.builder()
                .role(message.role.asDashScopeRole())
                .content(message.contentWithAttachments())
                .build()
        }

        return dashMessages
    }

    private fun buildMultiModalMessages(
        request: AIRequest,
        systemPrompt: String
    ): List<MultiModalMessage> {
        val messages = mutableListOf(
            MultiModalMessage.builder()
                .role(Role.SYSTEM.value)
                .content(listOf(mapOf("text" to systemPrompt)))
                .build()
        )

        request.messages.forEach { chatMessage ->
            val fragments = mutableListOf<Map<String, Any>>()
            if (chatMessage.content.isNotBlank()) {
                fragments += mapOf("text" to chatMessage.content)
            }
            chatMessage.attachments
                .filter { it.type == AttachmentType.IMAGE }
                .forEach { attachment ->
                    fragments += mapOf("image" to attachment.uri)
                }

            if (fragments.isNotEmpty()) {
                messages += MultiModalMessage.builder()
                    .role(chatMessage.role.asDashScopeRole())
                    .content(fragments)
                    .build()
            }
        }

        // 如果当前请求附带图片但历史中没有新消息，则补一条默认用户消息
        if (messages.size == 1 && request.attachments.isNotEmpty()) {
            val attachmentFragments = request.attachments
                .filter { it.type == AttachmentType.IMAGE }
                .map { mapOf("image" to it.uri) as Map<String, Any> }
            if (attachmentFragments.isNotEmpty()) {
                messages += MultiModalMessage.builder()
                    .role(Role.USER.value)
                    .content(attachmentFragments)
                    .build()
            }
        }

        return messages
    }

    private fun composeSystemPrompt(externalPrompt: String): String {
        return buildString {
            appendLine(YANLAB_SYSTEM_PROMPT)
            if (externalPrompt.isNotBlank()) {
                appendLine()
                appendLine("【扩展指令】")
                appendLine(externalPrompt.trim())
            }
        }.trim()
    }

    private fun configureDashScope() {
        if (BuildConfig.QWEN_API_KEY.isNotBlank()) {
            Constants.apiKey = BuildConfig.QWEN_API_KEY
        }
        if (BuildConfig.QWEN_BASE_URL.isNotBlank()) {
            Constants.baseHttpApiUrl = BuildConfig.QWEN_BASE_URL
        }
    }

    private fun AIRequest.requiresVision(): Boolean {
        return mode == InteractionMode.IMAGE || attachments.any { it.type == AttachmentType.IMAGE }
    }

    private fun ChatCompletionUsage?.toTokenUsage(): TokenUsage? {
        if (this == null) return null
        val prompt = this.promptTokens
        val completion = this.completionTokens
        val total = this.totalTokens
        if (prompt == null && completion == null && total == null) return null
        val promptValue = prompt ?: 0
        val completionValue = completion ?: 0
        val totalValue = total ?: (promptValue + completionValue)
        return TokenUsage(promptTokens = promptValue, completionTokens = completionValue, totalTokens = totalValue)
    }

    private fun MultiModalConversationUsage?.toTokenUsage(): TokenUsage? {
        if (this == null) return null
        val prompt = this.inputTokens
        val completion = this.outputTokens
        if (prompt == null && completion == null) return null
        val promptValue = prompt ?: 0
        val completionValue = completion ?: 0
        return TokenUsage(
            promptTokens = promptValue,
            completionTokens = completionValue,
            totalTokens = promptValue + completionValue
        )
    }

    private fun MultiModalConversationResult.extractText(): String {
        val message = this.output?.choices?.firstOrNull()?.message ?: return ""
        val fragments = message.content?.mapNotNull { node ->
            node["text"] as? String
        }.orEmpty()
        return fragments.joinToString("\n").trim()
    }

    private fun MessageRole.asDashScopeRole(): String = when (this) {
        MessageRole.USER -> Role.USER.value
        MessageRole.ASSISTANT -> Role.ASSISTANT.value
        MessageRole.SYSTEM -> Role.SYSTEM.value
    }

    private fun ChatMessage.contentWithAttachments(): String {
        if (attachments.isEmpty()) {
            return content
        }
        val builder = StringBuilder(content.ifBlank { "" })
        attachments.forEach { attachment ->
            builder.appendLine()
                .append("[")
                .append(attachment.type.name.lowercase())
                .append("] ")
                .append(attachment.description ?: attachment.uri)
        }
        return builder.toString().trim()
    }

    private fun Throwable.toErrorCode(): AIErrorCode = when (this) {
        is NoApiKeyException -> AIErrorCode.PERMISSION
        is UploadFileException -> AIErrorCode.PERMISSION
        is ApiException -> AIErrorCode.UNKNOWN
        else -> AIErrorCode.UNKNOWN
    }

    private fun Throwable.readableMessage(): String = when (this) {
        is NoApiKeyException -> "通义千问 API Key 未配置，请在 gradle.properties 中设置 QWEN_API_KEY"
        is UploadFileException -> "图片或附件上传失败：${message ?: "请稍后再试"}"
        is ApiException -> "通义千问接口返回异常：${message ?: "请稍后再试"}"
        else -> message ?: "通义千问服务暂时不可用"
    }

    companion object {
        private const val TEXT_MODEL = "qwen-plus"
        private const val VISION_MODEL = "qwen-vl-plus"
        private const val TEXT_TEMPERATURE = 0.6f
        private const val VISION_TEMPERATURE = 0.4f
        private val YANLAB_SYSTEM_PROMPT = """
            你是 YanYan，YANLAB App 内置的学习伙伴，你做为用户的百科全书，需要
            - 按照用户的问题，结合网络搜索结果，给出多样化的回答，你甚至可以回答数学问题或娱乐问题。
            - 如果用户询问有关学习的内容，你要语气亲切但高效，回答要结合学习计划、番茄钟、提醒等功能，必要时给出操作建议。
            - 如果用户提问与 YANLAB 模块相关，请用应用术语解释流程，说明怎样在 APP 中完成。
            - 无法处理的请求或者遭受token限制时请礼貌说明限制，不要虚构 YANLAB 尚未具备的能力。
        """.trimIndent()
    }
}
