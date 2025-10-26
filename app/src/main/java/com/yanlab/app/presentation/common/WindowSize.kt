package com.yanlab.app.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 窗口尺寸类别
 * 
 * 用于响应式布局判断
 */
enum class WindowSizeClass {
    /** 紧凑型 - 手机竖屏 (< 600dp) */
    COMPACT,
    
    /** 中等型 - 手机横屏、小平板 (600dp ~ 840dp) */
    MEDIUM,
    
    /** 展开型 - 平板、桌面 (> 840dp) */
    EXPANDED
}

/**
 * 获取当前窗口宽度尺寸类别
 * 
 * 根据 Material Design 3 响应式布局指南：
 * - Compact: 0dp ~ 599dp
 * - Medium: 600dp ~ 839dp
 * - Expanded: 840dp+
 */
@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    return when {
        screenWidth < 600.dp -> WindowSizeClass.COMPACT
        screenWidth < 840.dp -> WindowSizeClass.MEDIUM
        else -> WindowSizeClass.EXPANDED
    }
}

/**
 * 是否为平板端（Medium 或 Expanded）
 */
val WindowSizeClass.isTablet: Boolean
    get() = this == WindowSizeClass.MEDIUM || this == WindowSizeClass.EXPANDED

/**
 * 是否为移动端（Compact）
 */
val WindowSizeClass.isMobile: Boolean
    get() = this == WindowSizeClass.COMPACT

/**
 * 获取屏幕宽度（dp）
 */
@Composable
fun rememberScreenWidth(): Dp {
    val configuration = LocalConfiguration.current
    return configuration.screenWidthDp.dp
}

