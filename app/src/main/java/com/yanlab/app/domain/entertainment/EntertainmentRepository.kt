package com.yanlab.app.domain.entertainment

import com.yanlab.app.domain.entertainment.model.MoodPostPreview
import com.yanlab.app.domain.entertainment.model.RelaxSummary
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import com.yanlab.app.domain.entertainment.model.Wallpaper

interface EntertainmentRepository {
    suspend fun getRelaxSummary(): RelaxSummary
    suspend fun getFeaturedTracks(limit: Int = 4): List<RelaxTrack>
    suspend fun getMoodPreviews(limit: Int = 4): List<MoodPostPreview>
    suspend fun toggleMoodLike(moodId: String): MoodPostPreview
    suspend fun getWallpapers(limit: Int = 20): List<Wallpaper>
    suspend fun toggleTrackFavorite(trackId: String): List<RelaxTrack>
    suspend fun publishMood(content: String, limit: Int = 4): List<MoodPostPreview>
    suspend fun setSelectedWallpaper(wallpaperId: String): List<Wallpaper>
}
