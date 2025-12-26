package com.yanlab.app.domain.ai.usecase

import com.yanlab.app.domain.ai.model.PromptExample
import com.yanlab.app.domain.ai.model.SystemPrompt
import com.yanlab.app.domain.ai.repository.AIRepository
import javax.inject.Inject

class LoadPromptUseCase @Inject constructor(
    private val repository: AIRepository
) {
    suspend operator fun invoke(): PromptBundle {
        val prompt = repository.loadSystemPrompt()
        val fewShots = repository.loadFewShotExamples()
        val recommended = repository.getRecommendedQuestions()
        return PromptBundle(
            systemPrompt = prompt,
            fewShotExamples = fewShots,
            recommendedQuestions = recommended
        )
    }
}

data class PromptBundle(
    val systemPrompt: SystemPrompt,
    val fewShotExamples: List<PromptExample>,
    val recommendedQuestions: List<String>
)
