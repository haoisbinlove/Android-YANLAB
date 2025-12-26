package com.yanlab.app.data.entertainment

import android.content.Context
import com.yanlab.app.R
import com.yanlab.app.data.entertainment.api.CreateMoodRequest
import com.yanlab.app.data.entertainment.api.MoodPostDto
import com.yanlab.app.data.entertainment.api.MoodWallApi
import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.data.remote.interceptor.AuthInterceptor
import com.yanlab.app.domain.entertainment.EntertainmentRepository
import com.yanlab.app.domain.entertainment.model.MoodPostPreview
import com.yanlab.app.domain.entertainment.model.RelaxSummary
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import com.yanlab.app.domain.entertainment.model.Season
import com.yanlab.app.domain.entertainment.model.SeasonalSentence
import com.yanlab.app.domain.entertainment.model.Wallpaper
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedReader
import java.time.LocalDate
import java.time.Month
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import timber.log.Timber

@Singleton
class EntertainmentRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesManager: PreferencesManager,
    private val moodWallApi: MoodWallApi,
    private val authInterceptor: AuthInterceptor
) : EntertainmentRepository {

    // Relax/Wallpaper 仍使用本地静态数据
    private val trackCatalog: List<RelaxTrack> = listOf(
        RelaxTrack(
            id = "relax_track_01",
            title = "海岛雨声",
            description = "轻柔雨声配合钢琴，像坐在小木屋里听雨。",
            durationMillis = 46 * 60_000L + 37_000L,
            audioResId = R.raw.relax_track_01,
            coverResId = R.drawable.relax_track_01,
            tags = listOf("雨声", "钢琴", "助眠")
        ),
        RelaxTrack(
            id = "relax_track_02",
            title = "冬日雪声",
            description = "弦乐与雪景氛围，适合寒夜慢慢放松。",
            durationMillis = 53 * 60_000L + 33_000L,
            audioResId = R.raw.relax_track_02,
            coverResId = R.drawable.relax_track_02,
            tags = listOf("冬日", "室内", "放松")
        ),
        RelaxTrack(
            id = "relax_track_03",
            title = "松林雨声",
            description = "雨滴落在松针与木头上，自然白噪音更适合专注。",
            durationMillis = 46 * 60_000L + 7_000L,
            audioResId = R.raw.relax_track_03,
            coverResId = R.drawable.relax_track_03,
            tags = listOf("松林", "白噪音", "专注")
        ),
        RelaxTrack(
            id = "relax_track_04",
            title = "秋日微风",
            description = "轻古典与秋风氛围，适合慢慢写作与阅读。",
            durationMillis = 49 * 60_000L + 18_000L,
            audioResId = R.raw.relax_track_04,
            coverResId = R.drawable.relax_track_04,
            tags = listOf("古典", "午后", "舒缓")
        )
    )

    private val moodPreviewCache: MutableList<MoodPostPreview> = mutableListOf()

    private val wallpaperCatalog: List<Wallpaper> = run {
        val categories = listOf("Forest", "Sky", "Minimal", "Warm")
        val suffix = listOf("Dawn", "Glow", "Stars", "Calm", "Light")
        (1..20).map { index ->
            val drawableName = String.format("wallpaper_%02d", index)
            val resId = context.resources
                .getIdentifier(drawableName, "drawable", context.packageName)
                .takeIf { it != 0 }
                ?: R.drawable.wallpaper_01
            val category = categories[(index - 1) % categories.size]
            Wallpaper(
                id = "wallpaper_$index",
                title = "$category·${suffix[(index - 1) % suffix.size]}",
                category = category,
                drawableResId = resId
            )
        }
    }

    override suspend fun getRelaxSummary(): RelaxSummary = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        val season = today.toSeason()
        val sentences = readSentencesForSeason(season)
        val sentenceIndex = if (sentences.isNotEmpty()) today.dayOfYear % sentences.size else 0
        val sentence = sentences.getOrElse(sentenceIndex) { DEFAULT_SENTENCE }
        val goalMinutes = DEFAULT_RELAX_GOAL
        val baseMinutes = ((today.dayOfYear % 18) + 6).coerceAtMost(goalMinutes + 5)
        RelaxSummary(
            dailyMinutes = baseMinutes,
            goalMinutes = goalMinutes,
            attitudeMessage = buildAttitudeMessage(baseMinutes),
            seasonalSentence = SeasonalSentence(season, sentence)
        )
    }

    override suspend fun getFeaturedTracks(limit: Int): List<RelaxTrack> = withContext(Dispatchers.IO) {
        val favoriteIds = preferencesManager.entertainmentFavoriteTracks.first()
        applyFavoriteState(favoriteIds).take(limit.coerceAtMost(trackCatalog.size))
    }

    override suspend fun getMoodPreviews(limit: Int): List<MoodPostPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val feed = moodWallApi.fetchMoods(limit = limit)
            val mapped = feed.items.map { it.toDomain() }
            moodPreviewCache.clear()
            moodPreviewCache.addAll(mapped)
            mapped
        }.getOrElse { throwable ->
            Timber.w(throwable, "Failed to fetch mood feed, fallback to cache")
            moodPreviewCache.take(limit)
        }
    }

    override suspend fun toggleMoodLike(moodId: String): MoodPostPreview = withContext(Dispatchers.IO) {
        val token = preferencesManager.authToken.first()
        authInterceptor.setAuthToken(token)

        val currentLiked = moodPreviewCache.firstOrNull { it.id == moodId }?.liked ?: false
        val updated = if (currentLiked) {
            moodWallApi.unlike(moodId).toDomain()
        } else {
            moodWallApi.like(moodId).toDomain()
        }
        val index = moodPreviewCache.indexOfFirst { it.id == moodId }
        if (index >= 0) {
            moodPreviewCache[index] = updated
        }
        updated
    }

    override suspend fun getWallpapers(limit: Int): List<Wallpaper> = withContext(Dispatchers.IO) {
        val selectedId = preferencesManager.entertainmentSelectedWallpaperId.first()
        applyWallpaperSelection(selectedId)
            .distinctBy { it.drawableResId }
            .take(limit.coerceAtMost(wallpaperCatalog.size))
    }

    override suspend fun toggleTrackFavorite(trackId: String): List<RelaxTrack> = withContext(Dispatchers.IO) {
        val updated = preferencesManager.updateFavoriteTracks { current ->
            val next = current.toMutableSet()
            if (!next.add(trackId)) {
                next.remove(trackId)
            }
            next
        }
        applyFavoriteState(updated).take(DEFAULT_FEATURED_LIMIT)
    }

    override suspend fun publishMood(content: String, limit: Int): List<MoodPostPreview> = withContext(Dispatchers.IO) {
        val trimmed = content.trim()
        if (trimmed.isBlank()) return@withContext moodPreviewCache.take(limit)

        val token = preferencesManager.authToken.first()
        authInterceptor.setAuthToken(token)

        runCatching {
            val created = moodWallApi.createMood(CreateMoodRequest(content = trimmed))
            val newPost = created.toDomain()
            moodPreviewCache.add(0, newPost)
            if (moodPreviewCache.size > MOOD_CACHE_LIMIT) {
                moodPreviewCache.removeAt(moodPreviewCache.lastIndex)
            }
            // 再拉取一次保证顺序和服务器一致
            getMoodPreviews(limit)
        }.getOrElse { throwable ->
            Timber.w(throwable, "Publish mood failed, keep cache")
            moodPreviewCache.take(limit)
        }
    }

    override suspend fun setSelectedWallpaper(wallpaperId: String): List<Wallpaper> = withContext(Dispatchers.IO) {
        preferencesManager.setSelectedWallpaperId(wallpaperId)
        val fullList = applyWallpaperSelection(wallpaperId)
        val deduped = fullList.distinctBy { it.drawableResId }
        val updated = deduped.take(DEFAULT_WALLPAPER_LIMIT.coerceAtMost(deduped.size))
        val selected = deduped.find { it.id == wallpaperId }
        preferencesManager.setSelectedWallpaperResId(selected?.drawableResId)
        updated
    }

    private fun buildAttitudeMessage(minutes: Int): String = when {
        minutes <= 5 -> "忙里偷闲也是效率的一部分，来个深呼吸吧。"
        minutes <= 15 -> "节奏刚好，适度放松让学习更持久。"
        else -> "学习之余也要注意休息哦~"
    }

    private fun LocalDate.toSeason(): Season = when (this.month) {
        Month.MARCH, Month.APRIL, Month.MAY -> Season.SPRING
        Month.JUNE, Month.JULY, Month.AUGUST -> Season.SUMMER
        Month.SEPTEMBER, Month.OCTOBER, Month.NOVEMBER -> Season.AUTUMN
        else -> Season.WINTER
    }

    private fun readSentencesForSeason(season: Season): List<String> {
        val resId = when (season) {
            Season.SPRING -> R.raw.relax_sentences_spring
            Season.SUMMER -> R.raw.relax_sentences_summer
            Season.AUTUMN -> R.raw.relax_sentences_autumn
            Season.WINTER -> R.raw.relax_sentences_winter
        }
        return context.resources.openRawResource(resId).use { inputStream ->
            BufferedReader(inputStream.reader(StandardCharsets.UTF_8))
                .readLines()
                .map { line -> line.trim().trimEnd('\uFEFF', '\uFFFD') }
                .filter { it.isNotBlank() }
        }
    }

    private fun applyFavoriteState(favorites: Set<String>): List<RelaxTrack> =
        trackCatalog.map { track ->
            track.copy(isFavorite = favorites.contains(track.id))
        }

    private fun applyWallpaperSelection(selectedId: String?): List<Wallpaper> =
        wallpaperCatalog.map { wallpaper ->
            wallpaper.copy(isSelected = wallpaper.id == selectedId)
        }

    private fun MoodPostDto.toDomain(): MoodPostPreview =
        MoodPostPreview(
            id = id,
            content = content,
            timeElapsedText = createdAt, // 可按需格式化相对时间
            likes = likeCount,
            liked = liked,
            comforts = commentCount
        )

    companion object {
        private const val DEFAULT_RELAX_GOAL = 30
        private const val DEFAULT_FEATURED_LIMIT = 4
        private const val DEFAULT_WALLPAPER_LIMIT = 20
        private const val MOOD_CACHE_LIMIT = 60
        private const val DEFAULT_SENTENCE = "深呼吸，让思绪跟着舒缓的节奏慢下来。"
    }
}
