package com.yanlab.app.data.study.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 学习项目 Room Entity
 * 
 * 数据库表：study_learning_items
 * 用于存储课程、练习、试卷等学习内容及其进度
 */
@Entity(tableName = "study_learning_items")
data class StudyLearningItemEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val category: String,  // "课程", "练习", "试卷"
    val tags: String,  // JSON字符串，存储标签列表
    val difficulty: String,  // "入门", "进阶", "高级"
    val progress: Float = 0.0f,  // 0.0 ~ 1.0
    val isFavorite: Boolean = false,
    val coverUrl: String = "",
    val totalDuration: Int = 0,  // 秒
    val chapterCount: Int = 0,
    // 资源清单路径（assets 内，例如 study/resources/android-basic.json）
    val resourceManifest: String? = null
)
