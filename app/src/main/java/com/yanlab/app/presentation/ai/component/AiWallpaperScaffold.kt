package com.yanlab.app.presentation.ai.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yanlab.app.presentation.common.wallpaper.WallpaperBackground

@Composable
fun AiWallpaperScaffold(
    wallpaperResId: Int?,
    modifier: Modifier = Modifier,
    overlayAlpha: Float = 0.55f,
    imageAlpha: Float = 0.95f,
    content: @Composable BoxScope.() -> Unit
) {
    WallpaperBackground(
        wallpaperResId = wallpaperResId,
        modifier = modifier,
        overlayAlpha = overlayAlpha,
        imageAlpha = imageAlpha,
        content = content
    )
}
