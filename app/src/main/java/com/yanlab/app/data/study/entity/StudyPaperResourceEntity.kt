package com.yanlab.app.data.study.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 论文资源 Room Entity
 * 
 * 数据库表：study_paper_resources
 * 用于存储学术论文链接和分类信息
 */
@Entity(tableName = "study_paper_resources")
data class StudyPaperResourceEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val url: String,
    val type: String,  // "LINK" or "GROUP"
    val parentId: String? = null
)

