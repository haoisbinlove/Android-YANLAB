package com.yanlab.app.service.ai

import com.yanlab.app.domain.ai.model.ReminderPayload
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class SmartReminderTrigger @Inject constructor() {

    private val reminderEvents = MutableSharedFlow<ReminderPayload>(extraBufferCapacity = 8)

    val reminders: SharedFlow<ReminderPayload> = reminderEvents.asSharedFlow()

    fun emitReminder(payload: ReminderPayload) {
        reminderEvents.tryEmit(payload)
    }
}
