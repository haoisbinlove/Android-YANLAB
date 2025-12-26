package com.yanlab.app.domain.ai.usecase

import com.yanlab.app.domain.ai.model.ReminderPayload
import com.yanlab.app.domain.ai.repository.AIRepository
import javax.inject.Inject

class TriggerReminderUseCase @Inject constructor(
    private val repository: AIRepository
) {
    suspend operator fun invoke(payload: ReminderPayload) {
        repository.saveReminder(payload)
    }

    suspend fun dismiss(reminderId: String) {
        repository.dismissReminder(reminderId)
    }
}
