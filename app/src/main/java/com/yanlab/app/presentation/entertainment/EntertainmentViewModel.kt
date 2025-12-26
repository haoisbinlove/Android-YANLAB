package com.yanlab.app.presentation.entertainment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.data.entertainment.EntertainmentPlayer
import com.yanlab.app.domain.entertainment.EntertainmentRepository
import com.yanlab.app.domain.entertainment.model.MoodPostPreview
import com.yanlab.app.domain.entertainment.model.RelaxSummary
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import com.yanlab.app.domain.entertainment.model.Wallpaper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

@HiltViewModel
class EntertainmentViewModel @Inject constructor(
    private val repository: EntertainmentRepository,
    private val player: EntertainmentPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntertainmentUiState())
    val uiState: StateFlow<EntertainmentUiState> = _uiState.asStateFlow()

    init {
        observePlayback()
        refreshDashboard()
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            runCatching {
                coroutineScope {
                    val summaryDeferred = async { repository.getRelaxSummary() }
                    val tracksDeferred = async { repository.getFeaturedTracks() }
                    val moodsDeferred = async { repository.getMoodPreviews() }
                    val wallpapersDeferred = async { repository.getWallpapers() }

                    EntertainmentSnapshot(
                        relaxSummary = summaryDeferred.await(),
                        tracks = tracksDeferred.await(),
                        moodPosts = moodsDeferred.await(),
                        wallpapers = wallpapersDeferred.await()
                    )
                }
            }.onSuccess { snapshot ->
                val playbackState = player.playbackState.value
                val playingId = playbackState.currentTrack?.id
                val resolvedPlaying = playingId?.let { id ->
                    snapshot.tracks.find { it.id == id }
                }
                resolvedPlaying?.let(player::updateTrackMetadata)

                val previousId = _uiState.value.nowPlaying?.id
                val fallbackTrack = previousId?.let { id ->
                    snapshot.tracks.find { it.id == id }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        relaxSummary = snapshot.relaxSummary,
                        featuredTracks = snapshot.tracks,
                        moodPosts = snapshot.moodPosts,
                        wallpapers = snapshot.wallpapers,
                        nowPlaying = resolvedPlaying ?: fallbackTrack ?: snapshot.tracks.firstOrNull(),
                        isPlaying = if (resolvedPlaying != null) playbackState.isPlaying else false,
                        playbackPositionMillis = if (playbackState.currentTrack != null) playbackState.positionMillis else 0L,
                        playbackDurationMillis = if (playbackState.currentTrack != null) playbackState.durationMillis else 0L,
                        isUserSeeking = false,
                        seekingTrackId = null,
                        seekingPositionMillis = 0L
                    )
                }

                Timber.d(
                    "Entertainment dashboard loaded: tracks=${snapshot.tracks.size}, moods=${snapshot.moodPosts.size}, wallpapers=${snapshot.wallpapers.size}"
                )
            }.onFailure { throwable ->
                Timber.e(throwable, "Failed to load entertainment dashboard")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "娱乐板块数据加载失败"
                    )
                }
            }
        }
    }

    fun onTrackSelected(track: RelaxTrack) {
        viewModelScope.launch {
            val currentId = player.playbackState.value.currentTrack?.id
            if (currentId == track.id) {
                player.togglePlayPause()
            } else {
                player.play(track)
            }
            _uiState.update {
                it.copy(
                    isUserSeeking = false,
                    seekingTrackId = null,
                    seekingPositionMillis = 0L
                )
            }
        }
    }

    fun onToggleFavorite(track: RelaxTrack) {
        viewModelScope.launch {
            runCatching {
                repository.toggleTrackFavorite(track.id)
            }.onSuccess { updatedTracks ->
                val updatedTrack = updatedTracks.find { it.id == track.id }
                val isFavorite = updatedTrack?.isFavorite == true
                val playingId = player.playbackState.value.currentTrack?.id
                val updatedNowPlaying = playingId?.let { id ->
                    updatedTracks.find { it.id == id }
                }
                updatedNowPlaying?.let(player::updateTrackMetadata)

                _uiState.update {
                    it.copy(
                        featuredTracks = updatedTracks,
                        nowPlaying = updatedNowPlaying ?: it.nowPlaying,
                        snackbarMessage = if (isFavorite) {
                            "已收藏《${track.title}》"
                        } else {
                            "已取消收藏《${track.title}》"
                        }
                    )
                }
            }.onFailure { error ->
                Timber.e(error, "Toggle favorite failed")
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "收藏操作失败")
                }
            }
        }
    }

    fun onSetWallpaper(wallpaper: Wallpaper) {
        viewModelScope.launch {
            runCatching {
                repository.setSelectedWallpaper(wallpaper.id)
            }.onSuccess { wallpapers ->
                val applied = wallpapers.find { it.id == wallpaper.id }
                _uiState.update {
                    it.copy(
                        wallpapers = wallpapers,
                        snackbarMessage = applied?.let { item ->
                            "已将《${item.title}》设为应用背景"
                        } ?: "壁纸已更新"
                    )
                }
            }.onFailure { error ->
                Timber.e(error, "Set wallpaper failed")
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "壁纸设置失败")
                }
            }
        }
    }

    fun onShowMoodDialog() {
        _uiState.update { it.copy(showMoodDialog = true) }
    }

    fun onDismissMoodDialog() {
        _uiState.update { it.copy(showMoodDialog = false) }
    }

    fun publishMood(content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "请先写点想法呀～") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingMood = true) }
            runCatching {
                repository.publishMood(trimmed)
            }.onSuccess { updatedPosts ->
                _uiState.update {
                    it.copy(
                        moodPosts = updatedPosts,
                        showMoodDialog = false,
                        isPublishingMood = false,
                        snackbarMessage = "心情已发布"
                    )
                }
            }.onFailure { error ->
                Timber.e(error, "Publish mood failed")
                _uiState.update {
                    it.copy(
                        isPublishingMood = false,
                        errorMessage = error.message ?: "发布失败，请稍后再试"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun toggleMoodLike(moodId: String) {
        viewModelScope.launch {
            runCatching { repository.toggleMoodLike(moodId) }
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            moodPosts = state.moodPosts.map { post ->
                                if (post.id == updated.id) updated else post
                            }
                        )
                    }
                }
                .onFailure { error ->
                    Timber.e(error, "Toggle mood like failed")
                    _uiState.update { it.copy(errorMessage = error.message ?: "点赞失败，请稍后再试") }
                }
        }
    }

    fun onViewAllWallpapers() {
        _uiState.update {
            it.copy(snackbarMessage = "壁纸精选列表即将上线，敬请期待～")
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun stopPlayback() {
        player.pause()
    }

    fun onSeekPositionPreview(track: RelaxTrack, positionMillis: Long) {
        val currentState = _uiState.value
        val nowPlaying = currentState.nowPlaying ?: return
        if (nowPlaying.id != track.id) return
        val duration = currentState.playbackDurationMillis.takeIf { it > 0 }
            ?: track.durationMillis.takeIf { it > 0 }
            ?: player.playbackState.value.durationMillis.takeIf { it > 0 }
            ?: 0L
        val upperBound = if (duration > 0) duration else Long.MAX_VALUE
        val clamped = positionMillis.coerceIn(0L, upperBound)
        _uiState.update {
            it.copy(
                isUserSeeking = true,
                seekingTrackId = track.id,
                seekingPositionMillis = clamped
            )
        }
    }

    fun onSeekPositionCommit(track: RelaxTrack, positionMillis: Long) {
        val currentState = _uiState.value
        val nowPlaying = currentState.nowPlaying ?: return
        if (nowPlaying.id != track.id) return
        val duration = currentState.playbackDurationMillis.takeIf { it > 0 }
            ?: track.durationMillis.takeIf { it > 0 }
            ?: player.playbackState.value.durationMillis.takeIf { it > 0 }
            ?: 0L
        val upperBound = if (duration > 0) duration else Long.MAX_VALUE
        val clamped = positionMillis.coerceIn(0L, upperBound)
        player.seekTo(clamped)
        _uiState.update {
            it.copy(
                playbackPositionMillis = clamped,
                playbackDurationMillis = if (duration > 0) duration else it.playbackDurationMillis,
                isUserSeeking = false,
                seekingTrackId = null,
                seekingPositionMillis = 0L
            )
        }
    }

    private fun observePlayback() {
        viewModelScope.launch {
            player.playbackState.collect { playback ->
                var resolvedTrack: RelaxTrack? = null
                _uiState.update { state ->
                    val trackFromList = playback.currentTrack?.let { current ->
                        state.featuredTracks.find { it.id == current.id }
                    }
                    resolvedTrack = trackFromList ?: playback.currentTrack
                    val seekingActive = state.isUserSeeking && state.seekingTrackId == resolvedTrack?.id
                    val duration = playback.durationMillis.takeIf { it > 0 } ?: state.playbackDurationMillis
                    state.copy(
                        nowPlaying = resolvedTrack,
                        isPlaying = playback.isPlaying,
                        playbackPositionMillis = if (seekingActive) state.seekingPositionMillis else playback.positionMillis,
                        playbackDurationMillis = duration,
                        isUserSeeking = if (seekingActive) state.isUserSeeking else false,
                        seekingTrackId = if (seekingActive) state.seekingTrackId else null,
                        seekingPositionMillis = if (seekingActive) state.seekingPositionMillis else 0L
                    )
                }
                val current = playback.currentTrack
                val resolved = resolvedTrack
                if (current != null && resolved != null && current != resolved) {
                    player.updateTrackMetadata(resolved)
                }
            }
        }
    }
}

private data class EntertainmentSnapshot(
    val relaxSummary: RelaxSummary,
    val tracks: List<RelaxTrack>,
    val moodPosts: List<MoodPostPreview>,
    val wallpapers: List<Wallpaper>
)
