package com.yanlab.app.di

import com.yanlab.app.data.ai.repository.AIRepositoryImpl
import com.yanlab.app.domain.ai.repository.AIRepository
import com.yanlab.app.service.ai.provider.AIProvider
import com.yanlab.app.service.ai.provider.GeminiProvider
import com.yanlab.app.service.ai.provider.LocalAIProvider
import com.yanlab.app.service.ai.provider.OpenAIProvider
import com.yanlab.app.service.ai.provider.QwenProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AIModule {

    @Provides
    @Singleton
    fun provideAiRepository(impl: AIRepositoryImpl): AIRepository = impl

    @Provides
    @Singleton
    fun provideAiProviders(
        local: LocalAIProvider,
        qwen: QwenProvider,
        openAI: OpenAIProvider,
        gemini: GeminiProvider
    ): List<AIProvider> = listOf(local, qwen, openAI, gemini)
}
