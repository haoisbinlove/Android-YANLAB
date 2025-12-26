package com.yanlab.app.presentation.entertainment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.domain.entertainment.model.RelaxTrack
import com.yanlab.app.domain.entertainment.model.Wallpaper
import com.yanlab.app.presentation.entertainment.components.MoodPublishDialog
import com.yanlab.app.presentation.entertainment.components.MoodWallPreviewSection
import com.yanlab.app.presentation.entertainment.components.MusicRecommendationsSection
import com.yanlab.app.presentation.entertainment.components.RelaxDashboardCard
import com.yanlab.app.presentation.entertainment.components.WallpaperCarousel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntertainmentScreen(
    onOpenMoodWall: () -> Unit,
    viewModel: EntertainmentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "🌙 娱乐放松",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshDashboard() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "刷新娱乐内容"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                            .align(Alignment.TopCenter)
                    )
                }

                uiState.relaxSummary != null -> {
                    EntertainmentContent(
                        state = uiState,
                        onTrackClick = viewModel::onTrackSelected,
                        onFavoriteToggle = viewModel::onToggleFavorite,
                        onSeekPreview = viewModel::onSeekPositionPreview,
                        onSeekCommit = viewModel::onSeekPositionCommit,
                        onWallpaperClick = { viewModel.onSetWallpaper(it) },
                        onSetWallpaper = viewModel::onSetWallpaper,
                        onToggleMoodLike = viewModel::toggleMoodLike,
                        onPublishMood = viewModel::onShowMoodDialog,
                        onViewAllMoods = onOpenMoodWall,
                        onViewAllWallpapers = viewModel::onViewAllWallpapers
                    )
                }

                else -> {
                    Text(
                        text = "暂无放松内容，稍后再试试～",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        MoodPublishDialog(
            visible = uiState.showMoodDialog,
            isPublishing = uiState.isPublishingMood,
            onDismiss = viewModel::onDismissMoodDialog,
            onPublish = viewModel::publishMood
        )
    }
}

@Composable
private fun EntertainmentContent(
    state: EntertainmentUiState,
    onTrackClick: (RelaxTrack) -> Unit,
    onFavoriteToggle: (RelaxTrack) -> Unit,
    onSeekPreview: (RelaxTrack, Long) -> Unit,
    onSeekCommit: (RelaxTrack, Long) -> Unit,
    onWallpaperClick: (Wallpaper) -> Unit,
    onSetWallpaper: (Wallpaper) -> Unit,
    onToggleMoodLike: (String) -> Unit,
    onPublishMood: () -> Unit,
    onViewAllMoods: () -> Unit,
    onViewAllWallpapers: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            state.relaxSummary?.let {
                RelaxDashboardCard(summary = it)
            }
        }

        item {
            MusicRecommendationsSection(
                tracks = state.featuredTracks,
                nowPlaying = state.nowPlaying,
                isPlaying = state.isPlaying,
                playbackPositionMillis = state.playbackPositionMillis,
                playbackDurationMillis = state.playbackDurationMillis,
                isUserSeeking = state.isUserSeeking,
                seekingTrackId = state.seekingTrackId,
                seekingPositionMillis = state.seekingPositionMillis,
                onTrackClick = onTrackClick,
                onFavoriteToggle = onFavoriteToggle,
                onSeekPreview = onSeekPreview,
                onSeekCommit = onSeekCommit
            )
        }

        item {
            MoodWallPreviewSection(
                moodPosts = state.moodPosts,
                onPublishClick = onPublishMood,
                onViewAllClick = onViewAllMoods,
                onToggleLike = onToggleMoodLike
            )
        }

        item {
            WallpaperCarousel(
                wallpapers = state.wallpapers,
                onWallpaperClick = onWallpaperClick,
                onSetWallpaper = onSetWallpaper,
                onViewAllClick = onViewAllWallpapers
            )
        }
    }
}
