package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// 学习课程 —— 学习板块（存储课程类学习内容的元数据）
@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,    // 课程唯一id，主键
    val title: String,       // 课程标题
    val description: String, // 课程简介
    val coverUrl: String?,   // 封面图链接
    val instructor: String,  // 授课教师名
    val duration: Long,      // 持续时间
    val progress: Float = 0f, // 用户学习进度
    val isFavorite: Boolean = false,  // 是否收藏
    val isDownloaded: Boolean = false, // 是否下载
    val lastAccessedTime: Long = 0,   // 截止时间
    val createdAt: Long,              // 添加到数据库的时间
    val updatedAt: Long               // 更新时间
)