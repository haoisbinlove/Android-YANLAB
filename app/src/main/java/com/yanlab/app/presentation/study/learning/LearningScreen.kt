package com.yanlab.app.presentation.study.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.presentation.common.WindowSizeClass
import com.yanlab.app.presentation.common.rememberWindowSizeClass
import com.yanlab.app.presentation.common.wallpaper.WallpaperBackground
import com.yanlab.app.presentation.common.wallpaper.WallpaperViewModel
import com.yanlab.app.presentation.study.learning.components.LearningCard
import com.yanlab.app.presentation.study.learning.components.LearningCategoryBar

/**
 * 技术猛猛学主屏，展示学习项目与统计信息。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(
    viewModel: LearningViewModel = hiltViewModel(),
    wallpaperViewModel: WallpaperViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onOpenLesson: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val windowSizeClass = rememberWindowSizeClass()
    val snackbarHostState = remember { SnackbarHostState() }
    val wallpaperResId by wallpaperViewModel.wallpaperResId.collectAsState()

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    WallpaperBackground(
        wallpaperResId = wallpaperResId,
        overlayAlpha = 0.45f
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("技术猛猛学") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    uiState.error != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "加载失败：${uiState.error}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = viewModel::refresh) {
                                Text("重试")
                            }
                        }
                    }

                    else -> {
                        LearningContent(
                            uiState = uiState,
                            windowSizeClass = windowSizeClass,
                            onSelectCategory = viewModel::selectCategory,
                            onToggleFavoritesFilter = viewModel::toggleShowOnlyFavorites,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onItemClick = onOpenLesson
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningContent(
    uiState: LearningUiState,
    windowSizeClass: WindowSizeClass,
    onSelectCategory: (LearningCategory?) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onItemClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LearningCategoryBar(
            selectedCategory = uiState.selectedCategory,
            showOnlyFavorites = uiState.showOnlyFavorites,
            onSelectCategory = onSelectCategory,
            onToggleFavoritesFilter = onToggleFavoritesFilter
        )

        LearningStatsBar(uiState)

        if (uiState.filteredItems.isEmpty()) {
            EmptyState(
                showOnlyFavorites = uiState.showOnlyFavorites,
                selectedCategory = uiState.selectedCategory
            )
        } else {
            val columns = when (windowSizeClass) {
                WindowSizeClass.COMPACT -> 1
                WindowSizeClass.MEDIUM -> 2
                WindowSizeClass.EXPANDED -> 3
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = uiState.filteredItems,
                    key = { it.id }
                ) { item ->
                    LearningCard(
                        item = item,
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        onClick = { onItemClick(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LearningStatsBar(uiState: LearningUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem(
                label = "总计",
                value = "${uiState.totalItems}",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Divider(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
            )

            StatItem(
                label = "已完成",
                value = "${uiState.completedItems}",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Divider(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
            )

            StatItem(
                label = "总体进度",
                value = "${(uiState.totalProgress * 100).toInt()}%",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = color.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun EmptyState(
    showOnlyFavorites: Boolean,
    selectedCategory: LearningCategory?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📭",
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        val message = when {
            showOnlyFavorites -> "还没有收藏的内容"
            selectedCategory != null -> "该类别暂无内容"
            else -> "暂无学习内容"
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
