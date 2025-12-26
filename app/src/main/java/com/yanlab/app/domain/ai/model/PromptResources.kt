package com.yanlab.app.domain.ai.model

import kotlinx.serialization.Serializable

@Serializable
data class SystemPrompt(
    val version: String,
    val content: String
)

@Serializable
data class PromptExample(
    val id: String,
    val question: String,
    val answer: String
)

@Serializable
data class KnowledgeEntry(
    val id: String,
    val question: String,
    val answer: String,
    val tags: List<String> = emptyList()
)
