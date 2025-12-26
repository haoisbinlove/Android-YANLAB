package com.yanlab.app.presentation.entertainment.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import java.util.Locale

@Composable
fun MusicRecommendationsSection(
    tracks: List<RelaxTrack>,
    nowPlaying: RelaxTrack?,
    isPlaying: Boolean,
    playbackPositionMillis: Long,
    playbackDurationMillis: Long,
    isUserSeeking: Boolean,
    seekingTrackId: String?,
    seekingPositionMillis: Long,
    onTrackClick: (RelaxTrack) -> Unit,
    onFavoriteToggle: (RelaxTrack) -> Unit,
    onSeekPreview: (RelaxTrack, Long) -> Unit,
    onSeekCommit: (RelaxTrack, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        SectionHeader(
            title = "🎷 沉浸式纯音乐",
            subtitle = "精选 4 首轻缓曲目，让大脑进入放松模式"
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tracks, key = { it.id }) { track ->
                val playbackSnapshot = trackPlaybackSnapshot(
                    track = track,
                    nowPlaying = nowPlaying,
                    playbackPositionMillis = playbackPositionMillis,
                    playbackDurationMillis = playbackDurationMillis
                )
                val isCurrentTrack = nowPlaying?.id == track.id
                var displayDuration = playbackSnapshot.durationMillis.takeIf { it > 0L }
                    ?: track.durationMillis.takeIf { it > 0L } ?: 0L
                var displayPosition = playbackSnapshot.positionMillis
                val seekingActive = isUserSeeking && seekingTrackId == track.id
                if (seekingActive) {
                    val durationForSeek = if (displayDuration > 0L) displayDuration else track.durationMillis
                    val upper = if (durationForSeek > 0L) durationForSeek else Long.MAX_VALUE
                    displayPosition = seekingPositionMillis.coerceIn(0L, upper)
                    displayDuration = if (durationForSeek > 0L) durationForSeek else displayDuration
                }
                if (displayDuration <= 0L) {
                    displayDuration = track.durationMillis.takeIf { it > 0L } ?: displayDuration
                }
                val displayProgress = if (displayDuration > 0L) {
                    (displayPosition.coerceIn(0L, displayDuration).toFloat() / displayDuration.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                RelaxTrackCard(
                    track = track,
                    isCurrent = isCurrentTrack,
                    isPlaying = if (isCurrentTrack) isPlaying else false,
                    positionMillis = displayPosition,
                    durationMillis = displayDuration,
                    progress = displayProgress,
                    onPlayClick = { onTrackClick(track) },
                    onFavoriteToggle = { onFavoriteToggle(track) },
                    onSeekPreview = { target -> onSeekPreview(track, target) },
                    onSeekCommit = { target -> onSeekCommit(track, target) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelaxTrackCard(
    track: RelaxTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    positionMillis: Long,
    durationMillis: Long,
    progress: Float,
    onPlayClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onSeekPreview: (Long) -> Unit,
    onSeekCommit: (Long) -> Unit
) {
    val buttonIcon = remember(isCurrent, isPlaying) {
        if (isCurrent && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow
    }
    val buttonLabel = if (isCurrent && isPlaying) "暂停" else "播放"
    val totalDuration = durationMillis.takeIf { it > 0L } ?: track.durationMillis
    val displayMinutes = totalDuration / 60_000
    val displaySeconds = ((totalDuration / 1_000) % 60).toInt()

    Card(
        onClick = onPlayClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = Modifier
            .width(260.dp)
            .border(
                width = if (isCurrent) 1.5.dp else 0.dp,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                tonalElevation = if (isCurrent) 8.dp else 2.dp
            ) {
                Image(
                    painter = painterResource(id = track.coverResId),
                    contentDescription = track.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TrackTagsRow(tags = track.tags)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format("%d'%02d\"", displayMinutes, displaySeconds),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onFavoriteToggle) {
                        Icon(
                            imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (track.isFavorite) "取消收藏" else "收藏",
                            tint = if (track.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onPlayClick) {
                        Icon(
                            imageVector = buttonIcon,
                            contentDescription = buttonLabel,
                            tint = if (isCurrent && isPlaying) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }

            TrackProgressBar(
                positionMillis = positionMillis,
                durationMillis = durationMillis,
                progress = progress,
                isCurrent = isCurrent,
                onSeekPreview = onSeekPreview,
                onSeekCommit = onSeekCommit
            )
        }
    }
}

@Composable
private fun TrackProgressBar(
    positionMillis: Long,
    durationMillis: Long,
    progress: Float,
    isCurrent: Boolean,
    onSeekPreview: (Long) -> Unit,
    onSeekCommit: (Long) -> Unit
) {
    val indicatorProgress = progress.coerceIn(0f, 1f)
    val sliderColors = SliderDefaults.colors(
        activeTrackColor = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        thumbColor = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        disabledThumbColor = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        disabledActiveTrackColor = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        disabledInactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        var sliderFraction by remember { mutableFloatStateOf(indicatorProgress) }
        var isDragging by remember { mutableStateOf(false) }
        val seekEnabled = isCurrent && durationMillis > 0L

        LaunchedEffect(indicatorProgress) {
            if (!isDragging) {
                sliderFraction = indicatorProgress
            }
        }

        Slider(
            value = sliderFraction,
            onValueChange = { fraction ->
                if (!seekEnabled) return@Slider
                val clampedFraction = fraction.coerceIn(0f, 1f)
                sliderFraction = clampedFraction
                isDragging = true
                val targetMillis = (clampedFraction * durationMillis).toLong()
                onSeekPreview(targetMillis)
            },
            onValueChangeFinished = {
                if (!seekEnabled) return@Slider
                val targetMillis = (sliderFraction * durationMillis).toLong()
                isDragging = false
                onSeekCommit(targetMillis)
            },
            enabled = seekEnabled,
            valueRange = 0f..1f,
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
            colors = sliderColors
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatElapsed(positionMillis),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatDuration(durationMillis),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TrackTagsRow(tags: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tags.forEach { tag ->
            AssistChip(
                onClick = {},
                label = {
                    Text(
                        text = tag,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        }
    }
}

private data class TrackPlaybackSnapshot(
    val progress: Float,
    val positionMillis: Long,
    val durationMillis: Long
)

private fun trackPlaybackSnapshot(
    track: RelaxTrack,
    nowPlaying: RelaxTrack?,
    playbackPositionMillis: Long,
    playbackDurationMillis: Long
): TrackPlaybackSnapshot {
    val trackDuration = track.durationMillis.takeIf { it > 0L } ?: 0L
    if (nowPlaying?.id != track.id) {
        return TrackPlaybackSnapshot(
            progress = 0f,
            positionMillis = 0L,
            durationMillis = trackDuration
        )
    }

    val duration = when {
        playbackDurationMillis > 0L -> playbackDurationMillis
        trackDuration > 0L -> trackDuration
        else -> 0L
    }
    val position = if (duration > 0L) {
        playbackPositionMillis.coerceIn(0L, duration)
    } else {
        playbackPositionMillis.coerceAtLeast(0L)
    }
    val progress = if (duration > 0L) {
        (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else 0f

    return TrackPlaybackSnapshot(
        progress = progress,
        positionMillis = position,
        durationMillis = duration
    )
}

private fun formatElapsed(millis: Long): String {
    val safeMillis = millis.coerceAtLeast(0L)
    val totalSeconds = safeMillis / 1_000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}

private fun formatDuration(millis: Long): String {
    if (millis <= 0L) return "--:--"
    return formatElapsed(millis)
}
