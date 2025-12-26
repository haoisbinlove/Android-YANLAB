package com.yanlab.app.presentation.entertainment

import com.yanlab.app.domain.entertainment.model.MoodPostPreview
import com.yanlab.app.domain.entertainment.model.RelaxSummary
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import com.yanlab.app.domain.entertainment.model.Wallpaper

data class EntertainmentUiState(
    val isLoading: Boolean = true,
    val relaxSummary: RelaxSummary? = null,
    val featuredTracks: List<RelaxTrack> = emptyList(),
    val moodPosts: List<MoodPostPreview> = emptyList(),
    val wallpapers: List<Wallpaper> = emptyList(),
    val nowPlaying: RelaxTrack? = null,
    val isPlaying: Boolean = false,
    val playbackPositionMillis: Long = 0L,
    val playbackDurationMillis: Long = 0L,
    val isUserSeeking: Boolean = false,
    val seekingTrackId: String? = null,
    val seekingPositionMillis: Long = 0L,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val showMoodDialog: Boolean = false,
    val isPublishingMood: Boolean = false
)
