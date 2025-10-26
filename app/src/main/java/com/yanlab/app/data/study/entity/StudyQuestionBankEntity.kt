package com.yanlab.app.data.study.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 题库 Room Entity
 * 
 * 数据库表：study_question_banks
 * 用于存储考试题库信息
 */
@Entity(tableName = "study_question_banks")
data class StudyQuestionBankEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val type: String,  // "CivilService", "Institution"
    val description: String,
    val totalQuestions: Int,
    val difficulty: String,  // "入门", "进阶", "高级"
    val tags: String,  // JSON字符串，存储标签列表
    val lastUpdated: Long,  // 时间戳
    val completedQuestions: Int = 0,
    val correctRate: Float = 0.0f  // 0.0 ~ 1.0
)

