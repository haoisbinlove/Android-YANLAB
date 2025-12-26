package com.yanlab.app.domain.study.model

/**
 * 学习项目 Domain 模型
 * 
 * 代表课程、练习或试卷等学习内容
 */
data class LearningItem(
    val id: String,
    val title: String,
    val description: String,
    val category: LearningCategory,
    val tags: List<String>,
    val difficulty: Difficulty,
    val progress: Float,  // 0.0 ~ 1.0
    val isFavorite: Boolean,
    val coverUrl: String = "",
    val totalDuration: Int = 0,  // 秒
    val chapterCount: Int = 0,
    // 资源清单（assets 内文件路径或远程 URL），用于播放真实课程
    val resourceManifest: String? = null
)

/**
 * 学习类别枚举
 */
enum class LearningCategory(val displayName: String) {
    COURSE("课程"),
    PRACTICE("练习"),
    EXAM("试卷");
    
    companion object {
        fun fromString(value: String): LearningCategory {
            return when (value) {
                "课程" -> COURSE
                "练习" -> PRACTICE
                "试卷" -> EXAM
                else -> COURSE
            }
        }
    }
}

/**
 * 难度级别枚举
 */
enum class Difficulty(val displayName: String) {
    BEGINNER("入门"),
    INTERMEDIATE("进阶"),
    ADVANCED("高级");
    
    companion object {
        fun fromString(value: String): Difficulty {
            return when (value) {
                "入门" -> BEGINNER
                "进阶" -> INTERMEDIATE
                "高级" -> ADVANCED
                else -> BEGINNER
            }
        }
    }
}

