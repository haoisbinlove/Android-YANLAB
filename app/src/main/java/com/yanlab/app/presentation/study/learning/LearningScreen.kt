package com.yanlab.app.presentation.study.learning

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.common.WindowSizeClass
import com.yanlab.app.presentation.common.rememberWindowSizeClass
import com.yanlab.app.presentation.study.learning.components.LearningCard
import com.yanlab.app.presentation.study.learning.components.LearningCategoryBar

/**
 * 技术猛猛学 - 主屏幕
 * 
 * 显示学习内容列表，支持类别筛选和收藏
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(
    viewModel: LearningViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val windowSizeClass = rememberWindowSizeClass()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 显示 Snackbar
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("技术猛猛学") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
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
                            text = "❌ ${uiState.error}",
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
                        onItemClick = { /* TODO: 导航到详情页 */ }
                    )
                }
            }
        }
    }
}

/**
 * 学习内容区域
 */
@Composable
private fun LearningContent(
    uiState: LearningUiState,
    windowSizeClass: WindowSizeClass,
    onSelectCategory: (com.yanlab.app.domain.study.model.LearningCategory?) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onItemClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 类别筛选栏
        LearningCategoryBar(
            selectedCategory = uiState.selectedCategory,
            showOnlyFavorites = uiState.showOnlyFavorites,
            onSelectCategory = onSelectCategory,
            onToggleFavoritesFilter = onToggleFavoritesFilter
        )
        
        // 统计信息
        LearningStatsBar(uiState)
        
        // 学习内容网格
        if (uiState.filteredItems.isEmpty()) {
            // 空状态
            EmptyState(
                showOnlyFavorites = uiState.showOnlyFavorites,
                selectedCategory = uiState.selectedCategory
            )
        } else {
            // 根据屏幕尺寸决定列数
            val columns = when (windowSizeClass) {
                WindowSizeClass.COMPACT -> 1      // 手机：1列
                WindowSizeClass.MEDIUM -> 2       // 小平板：2列
                WindowSizeClass.EXPANDED -> 3     // 大平板/桌面：3列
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

/**
 * 学习统计栏
 */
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

/**
 * 统计项
 */
@Composable
private fun StatItem(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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

/**
 * 空状态提示
 */
@Composable
private fun EmptyState(
    showOnlyFavorites: Boolean,
    selectedCategory: com.yanlab.app.domain.study.model.LearningCategory?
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

