package com.yanlab.app.presentation.common.wallpaper

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.MaterialTheme

/**
 * 通用壁纸背景容器，用于在内容背后渲染当前选中的壁纸并加半透明蒙层。
 */
@Composable
fun WallpaperBackground(
    wallpaperResId: Int?,
    modifier: Modifier = Modifier,
    overlayAlpha: Float = 0.55f,
    imageAlpha: Float = 0.95f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (wallpaperResId != null && wallpaperResId != 0) {
            Image(
                painter = painterResource(id = wallpaperResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = imageAlpha
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.surface.copy(alpha = overlayAlpha)
                )
        )

        content()
    }
}
