package com.yanlab.app.data.ai.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val conversationId: String,
    val role: String,
    val content: String,
    val attachmentsJson: String,
    val provider: String,
    val createdAtMillis: Long,
    val traceId: String,
    val metadataJson: String
)
