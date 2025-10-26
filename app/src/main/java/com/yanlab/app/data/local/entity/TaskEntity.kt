package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

//任务实体 —— 规划板块（计划/待办/专注任务）
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,            // 任务唯一id，主键
    val title: String,         // 任务标题
    val description: String?,  // 任务描述
    val priority: Int,         // 优先级 1-低, 2-中, 3-高
    val dueTime: Long?,        // 任务截止时间
    val startTime: Long?,      // 任务开始时间
    val endTime: Long?,        // 任务结束时间
    val estimatedDuration: Long?,  // 任务预计时长
    val actualDuration: Long?,     // 任务实际时长
    val isCompleted: Boolean = false,  // 是否完成
    val completedAt: Long?,        // 何时完成
    val categoryId: String?,       // 所属分类id
    val status: Int,               // 任务状态 1-未开始, 2-进行中, 3-已完成
    val createdAt: Long,           // 任务创建时间
    val updatedAt: Long            // 任务更新时间
)