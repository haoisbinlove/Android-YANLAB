package com.yanlab.app.data.planning.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 计划进度实体（Room数据库表）
 * 
 * 表名：plan_progress
 * 索引：(planId, date) 唯一索引, date, status
 * 外键：planId -> plans(id) 级联删除
 */
@Entity(
    tableName = "plan_progress",
    indices = [
        Index(value = ["planId", "date"], unique = true, name = "index_progress_plan_date"),
        Index(value = ["date"], name = "index_progress_date"),
        Index(value = ["status"], name = "index_progress_status")
    ],
    foreignKeys = [
        ForeignKey(
            entity = PlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PlanProgressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "planId")
    val planId: String,
    
    @ColumnInfo(name = "date")
    val date: Long, // LocalDate 转为 Epoch Day
    
    @ColumnInfo(name = "actualFocusMinutes")
    val actualFocusMinutes: Int,
    
    @ColumnInfo(name = "status")
    val status: String, // NOT_STARTED, IN_PROGRESS, COMPLETED, MISSED
    
    @ColumnInfo(name = "completedAt")
    val completedAt: Long? = null,
    
    @ColumnInfo(name = "lastUpdateAt")
    val lastUpdateAt: Long
)



