package com.yanlab.app.presentation.entertainment.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.entertainment.model.Wallpaper

@Composable
fun WallpaperCarousel(
    wallpapers: List<Wallpaper>,
    onWallpaperClick: (Wallpaper) -> Unit,
    onSetWallpaper: (Wallpaper) -> Unit,
    onViewAllClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "🌅 壁纸精选",
            subtitle = "收藏喜欢的壁纸，让下一次学习也能被宁静包围",
            actionLabel = "查看全部",
            onActionClick = onViewAllClick
        )

        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(470.dp)
        ) {
            items(wallpapers, key = { it.id }) { wallpaper ->
                WallpaperCard(
                    wallpaper = wallpaper,
                    onPreview = { onWallpaperClick(wallpaper) },
                    onSet = { onSetWallpaper(wallpaper) }
                )
            }
        }
    }
}

@Composable
private fun WallpaperCard(
    wallpaper: Wallpaper,
    onPreview: () -> Unit,
    onSet: () -> Unit
) {
    val displayTitle = wallpaperTitleZh(wallpaper)
    val displayCategory = wallpaperCategoryZh(wallpaper.category)

    Card(
        onClick = onPreview,
        modifier = Modifier
            .width(180.dp)
            .height(220.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (wallpaper.isSelected) 1.5.dp else 0.dp,
                    color = if (wallpaper.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            Image(
                painter = painterResource(id = wallpaper.drawableResId),
                contentDescription = wallpaper.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.Photo,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = displayCategory,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = onSet,
                        enabled = !wallpaper.isSelected
                    ) {
                        Text(
                            text = if (wallpaper.isSelected) "√" else "应用",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private fun wallpaperTitleZh(wallpaper: Wallpaper): String {
    val separator = '·'
    val title = wallpaper.title
    val index = title.indexOf(separator)
    if (index < 0) return title

    val category = title.substring(0, index).trim()
    val suffix = title.substring(index + 1).trim()
    return "${wallpaperCategoryZh(category)}·${wallpaperSuffixZh(suffix)}"
}

private fun wallpaperCategoryZh(category: String): String = when (category.trim()) {
    "Forest" -> "森林"
    "Sky" -> "天空"
    "Minimal" -> "极简"
    "Warm" -> "暖色"
    else -> category
}

private fun wallpaperSuffixZh(suffix: String): String = when (suffix.trim()) {
    "Dawn" -> "黎明"
    "Glow" -> "微光"
    "Stars" -> "星辰"
    "Calm" -> "静谧"
    "Light" -> "柔光"
    else -> suffix
}
