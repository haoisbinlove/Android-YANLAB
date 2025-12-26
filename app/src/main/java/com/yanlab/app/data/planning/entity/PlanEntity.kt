package com.yanlab.app.data.planning.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 计划实体（Room数据库表）
 * 
 * 表名：plans
 * 索引：plannedDate, createdAt
 */
@Entity(
    tableName = "plans",
    indices = [
        Index(value = ["ownerId", "plannedDate"], name = "index_plans_owner_date"),
        Index(value = ["plannedDate"], name = "index_plans_date"),
        Index(value = ["createdAt"], name = "index_plans_created")
    ]
)
data class PlanEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "ownerId")
    val ownerId: String,
     
    @ColumnInfo(name = "title")
    val title: String,
     
    @ColumnInfo(name = "targetFocusMinutes")
    val targetFocusMinutes: Int,
    
    @ColumnInfo(name = "plannedDate")
    val plannedDate: Long, // LocalDate 转为 Epoch Day
    
    @ColumnInfo(name = "note")
    val note: String? = null,
    
    @ColumnInfo(name = "createdAt")
    val createdAt: Long, // Instant 转为 Epoch Millis
    
    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long
)


