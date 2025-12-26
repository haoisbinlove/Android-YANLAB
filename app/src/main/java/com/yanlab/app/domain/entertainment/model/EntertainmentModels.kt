package com.yanlab.app.domain.entertainment.model

/**
 * 娱乐板块首页仪表盘摘要
 */
data class RelaxSummary(
    val dailyMinutes: Int,
    val goalMinutes: Int,
    val attitudeMessage: String,
    val seasonalSentence: SeasonalSentence
) {
    val progress: Float
        get() = if (goalMinutes == 0) 0f else (dailyMinutes.coerceAtMost(goalMinutes)).toFloat() / goalMinutes
}

/**
 * 季节性舒缓语句
 */
data class SeasonalSentence(
    val season: Season,
    val content: String
)

enum class Season {
    SPRING, SUMMER, AUTUMN, WINTER
}

/**
 * 推荐曲目
 */
data class RelaxTrack(
    val id: String,
    val title: String,
    val description: String,
    val durationMillis: Long,
    val audioResId: Int,
    val coverResId: Int,
    val tags: List<String>,
    val isFavorite: Boolean = false
)

/**
 * 心情墙预览
 */
data class MoodPostPreview(
    val id: String,
    val content: String,
    val timeElapsedText: String,
    val likes: Int,
    val liked: Boolean = false,
    val comforts: Int
)

/**
 * 壁纸
 */
data class Wallpaper(
    val id: String,
    val title: String,
    val category: String,
    val drawableResId: Int,
    val isSelected: Boolean = false
)
