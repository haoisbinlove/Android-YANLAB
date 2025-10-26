package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// 专注计时
@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey
    val id: String,       // 唯一标识符
    val title: String,    // 标题
    val taskId: String?,  // 关联的任务ID
    val startTime: Long,  // 开始时间
    val endTime: Long?,   // 结束时间
    val duration: Long,   // 持续时间
    val isPaused: Boolean = false,  // 是否暂停
    val pausedDuration: Long = 0,   // 暂停期间的持续时间
    val createdAt: Long             // 创建时间
)