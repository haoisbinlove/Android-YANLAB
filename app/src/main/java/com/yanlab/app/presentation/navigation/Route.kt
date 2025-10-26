package com.yanlab.app.presentation.navigation

sealed class Route(val route: String) {
    // 主要标签页
    object Study : Route("study")
    object Plan : Route("plan")
    object Fun : Route("fun")
    object AI : Route("ai")
    object Settings : Route("settings")

    // 学习板块子页面
    object CourseDetail : Route("course/{courseId}") {
        fun createRoute(courseId: String) = "course/$courseId"
    }

    object VideoPlayer : Route("video/{courseId}/{videoId}") {
        fun createRoute(courseId: String, videoId: String) = "video/$courseId/$videoId"
    }

    // 规划板块子页面
    object TaskDetail : Route("task/{taskId}") {
        fun createRoute(taskId: String) = "task/$taskId"
    }

    object FocusTimer : Route("focus")

    // AI板块子页面
    object ChatHistory : Route("chat_history")

    // 设置子页面
    object Profile : Route("profile")
    object ThemeSettings : Route("theme_settings")
    object About : Route("about")
}