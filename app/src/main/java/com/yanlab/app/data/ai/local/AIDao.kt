package com.yanlab.app.data.ai.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yanlab.app.data.ai.local.entity.AiMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AIDao {
    @Query(
        "SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY createdAtMillis DESC LIMIT :limit"
    )
    fun observeMessages(conversationId: String, limit: Int): Flow<List<AiMessageEntity>>

    @Query(
        "SELECT * FROM ai_messages WHERE conversationId = :conversationId ORDER BY createdAtMillis DESC LIMIT :limit"
    )
    suspend fun loadMessages(conversationId: String, limit: Int): List<AiMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(entity: AiMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(entities: List<AiMessageEntity>)

    @Query("DELETE FROM ai_messages WHERE conversationId = :conversationId")
    suspend fun clearConversation(conversationId: String)
}
