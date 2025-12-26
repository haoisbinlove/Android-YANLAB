package com.yanlab.app.data.ai.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aiPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_preferences"
)

@Singleton
class AIPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore = context.aiPreferencesDataStore

    private object Keys {
        val ASSISTANT_X = floatPreferencesKey("assistant_x")
        val ASSISTANT_Y = floatPreferencesKey("assistant_y")
        val PREF_PROVIDER = stringPreferencesKey("preferred_provider")
        val PREF_LANGUAGE = stringPreferencesKey("preferred_language")
        val LAST_CONVERSATION = stringPreferencesKey("last_conversation_id")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
    }

    val assistantPosition: Flow<Pair<Float, Float>> = dataStore.data.map { prefs ->
        val x = prefs[Keys.ASSISTANT_X] ?: 0.82f
        val y = prefs[Keys.ASSISTANT_Y] ?: 0.78f
        x to y
    }

    suspend fun setAssistantPosition(x: Float, y: Float) {
        dataStore.edit { prefs ->
            prefs[Keys.ASSISTANT_X] = x
            prefs[Keys.ASSISTANT_Y] = y
        }
    }

    val preferredProvider: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.PREF_PROVIDER] ?: DEFAULT_PROVIDER_ID
    }

    suspend fun setPreferredProvider(providerId: String) {
        dataStore.edit { it[Keys.PREF_PROVIDER] = providerId }
    }

    val preferredLanguage: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.PREF_LANGUAGE] ?: "zh-CN"
    }

    suspend fun setPreferredLanguage(language: String) {
        dataStore.edit { it[Keys.PREF_LANGUAGE] = language }
    }

    val lastConversationId: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.LAST_CONVERSATION] ?: DEFAULT_CONVERSATION_ID
    }

    suspend fun setLastConversationId(conversationId: String) {
        dataStore.edit { it[Keys.LAST_CONVERSATION] = conversationId }
    }

    val voiceEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.VOICE_ENABLED] ?: false
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    companion object {
        const val DEFAULT_CONVERSATION_ID = "default"
        const val DEFAULT_PROVIDER_ID = "qwen"
    }
}
