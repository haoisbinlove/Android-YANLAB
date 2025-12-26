package com.yanlab.app.data.entertainment

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber

@Singleton
class EntertainmentPlayer @Inject constructor(
    @ApplicationContext context: Context
) {

    private val player: ExoPlayer = ExoPlayer.Builder(context).build()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    startProgressUpdates()
                } else {
                    stopProgressUpdates()
                    updatePosition()
                }
                _playbackState.update { state ->
                    state.copy(isPlaying = isPlaying)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_ENDED -> {
                        player.seekTo(0)
                        player.pause()
                        stopProgressUpdates()
                        _playbackState.update { state ->
                            state.copy(isPlaying = false, positionMillis = 0L)
                        }
                    }

                    Player.STATE_READY -> {
                        val duration = player.duration
                        if (duration != C.TIME_UNSET) {
                            _playbackState.update { state ->
                                state.copy(durationMillis = duration)
                            }
                        }
                        updatePosition()
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Timber.e(error, "EntertainmentPlayer playback error")
                stopProgressUpdates()
                _playbackState.update { state -> state.copy(isPlaying = false) }
            }
        })
    }

    fun play(track: RelaxTrack) {
        val currentTrack = _playbackState.value.currentTrack
        if (currentTrack?.id != track.id) {
            val mediaItem = MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(RawResourceDataSource.buildRawResourceUri(track.audioResId))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setDescription(track.description)
                        .build()
                )
                .build()
            player.setMediaItem(mediaItem)
            player.prepare()
        }
        _playbackState.value = PlaybackState(
            currentTrack = track,
            isPlaying = true,
            positionMillis = 0L,
            durationMillis = track.durationMillis
        )
        player.playWhenReady = true
        player.play()
        startProgressUpdates()
    }

    fun togglePlayPause() {
        if (_playbackState.value.currentTrack == null) return
        if (player.isPlaying) {
            player.pause()
            stopProgressUpdates()
            updatePosition()
        } else {
            player.playWhenReady = true
            player.play()
            startProgressUpdates()
            _playbackState.update { it.copy(isPlaying = true) }
        }
    }

    fun pause() {
        if (player.isPlaying) {
            player.pause()
            stopProgressUpdates()
            updatePosition()
            _playbackState.update { it.copy(isPlaying = false) }
        }
    }

    fun stop() {
        player.stop()
        stopProgressUpdates()
        _playbackState.value = PlaybackState()
    }

    fun seekTo(positionMillis: Long) {
        val currentTrack = _playbackState.value.currentTrack ?: return
        val target = positionMillis.coerceAtLeast(0L)
        player.seekTo(target)
        _playbackState.update {
            it.copy(
                currentTrack = currentTrack,
                positionMillis = target
            )
        }
        if (_playbackState.value.isPlaying) {
            startProgressUpdates()
        } else {
            updatePosition()
        }
    }

    fun updateTrackMetadata(track: RelaxTrack) {
        val current = _playbackState.value.currentTrack
        if (current?.id == track.id) {
            _playbackState.update {
                it.copy(
                    currentTrack = track,
                    durationMillis = track.durationMillis.takeIf { value -> value > 0 } ?: it.durationMillis
                )
            }
        }
    }

    fun release() {
        player.release()
        stopProgressUpdates()
        scope.cancel()
    }

    private fun startProgressUpdates() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                updatePosition()
                delay(PROGRESS_UPDATE_INTERVAL_MS)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun updatePosition() {
        val position = player.currentPosition.coerceAtLeast(0L)
        val duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: _playbackState.value.durationMillis
        _playbackState.update { state ->
            if (state.currentTrack == null) {
                state
            } else {
                state.copy(
                    positionMillis = position,
                    durationMillis = duration
                )
            }
        }
    }

    data class PlaybackState(
        val currentTrack: RelaxTrack? = null,
        val isPlaying: Boolean = false,
        val positionMillis: Long = 0L,
        val durationMillis: Long = 0L
    )

    private companion object {
        private const val PROGRESS_UPDATE_INTERVAL_MS = 500L
    }
}
