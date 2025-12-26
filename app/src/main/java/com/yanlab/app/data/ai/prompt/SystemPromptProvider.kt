package com.yanlab.app.data.ai.prompt

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import com.yanlab.app.domain.ai.model.KnowledgeEntry
import com.yanlab.app.domain.ai.model.PromptExample
import com.yanlab.app.domain.ai.model.SystemPrompt

@Singleton
class SystemPromptProvider @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    suspend fun loadSystemPrompt(): SystemPrompt = withContext(Dispatchers.IO) {
        val raw = context.assets.open(SYSTEM_PROMPT_PATH).bufferedReader().use { it.readText() }
        SystemPrompt(version = extractVersion(raw), content = raw)
    }

    suspend fun loadFewShots(): List<PromptExample> = withContext(Dispatchers.IO) {
        val raw = context.assets.open(FEW_SHOT_PATH).bufferedReader().use { it.readText() }
        json.decodeFromString(ListSerializer(PromptExample.serializer()), raw)
    }

    suspend fun loadKnowledgeBase(): List<KnowledgeEntry> = withContext(Dispatchers.IO) {
        val raw = context.assets.open(FAQ_PATH).bufferedReader().use { it.readText() }
        json.decodeFromString(ListSerializer(KnowledgeEntry.serializer()), raw)
    }

    private fun extractVersion(content: String): String {
        val versionLine = content.lineSequence().firstOrNull { it.startsWith("version:", ignoreCase = true) }
        return versionLine?.substringAfter(":")?.trim()?.ifEmpty { DEFAULT_VERSION } ?: DEFAULT_VERSION
    }

    companion object {
        private const val SYSTEM_PROMPT_PATH = "prompt/system_prompt.md"
        private const val FEW_SHOT_PATH = "prompt/few_shots.json"
        private const val FAQ_PATH = "knowledge/yanlab_faq.json"
        private const val DEFAULT_VERSION = "v1"
    }
}
