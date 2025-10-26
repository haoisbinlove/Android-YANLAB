package com.yanlab.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yanlab.app.presentation.ai.AIScreen
import com.yanlab.app.presentation.`fun`.FunScreen
import com.yanlab.app.presentation.plan.PlanScreen
import com.yanlab.app.presentation.settings.SettingsScreen
import com.yanlab.app.presentation.study.StudyScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier, // 1. 添加 modifier 参数
    startDestination: String = Route.Study.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier // 2. 将 modifier 应用到 NavHost
    ) {
        // 主要标签页
        composable(Route.Study.route) {
            StudyScreen()
        }

        composable(Route.Plan.route) {
            PlanScreen()
        }

        composable(Route.Fun.route) {
            FunScreen()
        }

        composable(Route.AI.route) {
            AIScreen()
        }

        composable(Route.Settings.route) {
            SettingsScreen()
        }

        // TODO: 添加子页面路由
    }
}