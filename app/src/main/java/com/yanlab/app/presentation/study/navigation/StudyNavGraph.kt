package com.yanlab.app.presentation.study.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.yanlab.app.presentation.navigation.StudyDestinations
import com.yanlab.app.presentation.study.exam.ExamScreen
import com.yanlab.app.presentation.study.learning.LearningScreen
import com.yanlab.app.presentation.study.paper.PaperScreen

/**
 * 学习板块内部导航图
 * 
 * 为三个子模块提供独立路由，支持未来扩展：
 * - 论文详情页
 * - 课程详情页
 * - 刷题会话页
 */
@Composable
fun StudyNavHost(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = StudyDestinations.Paper,
        modifier = modifier
    ) {
        // 论文我超爱
        composable(
            route = StudyDestinations.Paper,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            }
        ) {
            PaperScreen(onBack = { /* 由外层处理 */ })
        }
        
        // 技术猛猛学
        composable(
            route = StudyDestinations.Learning,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            }
        ) {
            LearningScreen(onBack = { /* 由外层处理 */ })
        }
        
        // 考公考公！
        composable(
            route = StudyDestinations.Exam,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            }
        ) {
            ExamScreen(onBack = { /* 由外层处理 */ })
        }
        
        // 未来扩展路由（占位）
        // studyDetailRoutes(navController)
    }
}

/**
 * 学习板块详情页路由扩展（占位）
 * 
 * 未来可以添加：
 * - 课程详情：study/learning/{lessonId}
 * - 刷题会话：study/exam/{bankId}
 */
private fun NavGraphBuilder.studyDetailRoutes(navController: NavHostController) {
    // 课程详情（占位）
    composable(
        route = StudyDestinations.LessonDetail,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) { backStackEntry ->
        val lessonId = backStackEntry.arguments?.getString(StudyDestinations.Args.LessonId)
        // LessonDetailScreen(lessonId = lessonId, onBack = { navController.navigateUp() })
    }
    
    // 刷题会话（占位）
    composable(
        route = StudyDestinations.PracticeSession,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) { backStackEntry ->
        val bankId = backStackEntry.arguments?.getString(StudyDestinations.Args.BankId)
        // PracticeSessionScreen(bankId = bankId, onBack = { navController.navigateUp() })
    }
}

