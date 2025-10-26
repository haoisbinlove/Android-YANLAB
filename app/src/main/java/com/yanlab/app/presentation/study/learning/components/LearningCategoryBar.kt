package com.yanlab.app.presentation.study.learning.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.study.model.LearningCategory

/**
 * 学习内容类别筛选栏
 * 
 * 使用 FilterChip 实现类别切换
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningCategoryBar(
    selectedCategory: LearningCategory?,
    showOnlyFavorites: Boolean,
    onSelectCategory: (LearningCategory?) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 全部
        item {
            FilterChip(
                selected = selectedCategory == null && !showOnlyFavorites,
                onClick = { onSelectCategory(null) },
                label = { Text("全部") },
                leadingIcon = if (selectedCategory == null && !showOnlyFavorites) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null
            )
        }
        
        // 各个类别
        items(LearningCategory.values().toList()) { category ->
            FilterChip(
                selected = selectedCategory == category && !showOnlyFavorites,
                onClick = { onSelectCategory(category) },
                label = { Text(category.displayName) },
                leadingIcon = if (selectedCategory == category && !showOnlyFavorites) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null
            )
        }
        
        // 收藏筛选
        item {
            FilterChip(
                selected = showOnlyFavorites,
                onClick = onToggleFavoritesFilter,
                label = { Text("我的收藏") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (showOnlyFavorites) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            )
        }
    }
}

