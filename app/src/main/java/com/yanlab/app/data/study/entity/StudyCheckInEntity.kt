package com.yanlab.app.data.study.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 打卡记录 Room Entity
 * 
 * 数据库表：study_check_in_records
 * 用于存储用户每日刷题打卡记录
 */
@Entity(tableName = "study_check_in_records")
data class StudyCheckInEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,  // 日期时间戳（只保留日期部分）
    val questionCount: Int,  // 当日刷题数量
    val duration: Int  // 用时（秒）
)

