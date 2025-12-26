package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yanlab.app.data.planning.entity.PlanEntity

// 专注计时
// 版本3：添加planId字段，支持与规划模块联动
@Entity(
    tableName = "focus_sessions",
    indices = [
        Index(value = ["planId"], name = "index_focus_plan")
    ],
    foreignKeys = [
        ForeignKey(
            entity = PlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class FocusSessionEntity(
    @PrimaryKey
    val id: String,       // 唯一标识符
    val title: String,    // 标题
    val taskId: String?,  // 关联的任务ID
    val planId: String? = null,  // 关联的计划ID（版本3新增）
    val startTime: Long,  // 开始时间
    val endTime: Long?,   // 结束时间
    val duration: Long,   // 持续时间
    val isPaused: Boolean = false,  // 是否暂停
    val pausedDuration: Long = 0,   // 暂停期间的持续时间
    val createdAt: Long             // 创建时间
)