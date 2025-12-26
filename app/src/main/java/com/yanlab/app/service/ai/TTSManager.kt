package com.yanlab.app.service.ai

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Singleton
class TTSManager @Inject constructor() {

    private val scope = CoroutineScope(Dispatchers.Default)
    private val speakingState = MutableStateFlow(false)

    val isSpeaking: StateFlow<Boolean> = speakingState

    fun speak(text: String) {
        speakingState.value = true
        scope.launch {
            delay(minOf(2000L, text.length * 40L))
            speakingState.value = false
        }
    }

    fun stop() {
        speakingState.value = false
    }
}
