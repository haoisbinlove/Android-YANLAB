package com.yanlab.app.presentation.plan

import androidx.compose.runtime.Composable
import com.yanlab.app.presentation.planning.PlanningScreen

/**
 * 规划板块入口
 * 
 * 此文件作为导航层的入口点，实际内容由 planning 子包实现
 */
@Composable
fun PlanScreen() {
    // 调用新的规划模块主屏幕
    PlanningScreen()
}
