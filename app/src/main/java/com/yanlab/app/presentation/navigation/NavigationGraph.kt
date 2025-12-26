package com.yanlab.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.yanlab.app.presentation.ai.AIScreen
import com.yanlab.app.presentation.auth.LoginScreen
import com.yanlab.app.presentation.auth.RegisterScreen
import com.yanlab.app.presentation.entertainment.EntertainmentScreen
import com.yanlab.app.presentation.entertainment.moodwall.MoodWallScreen
import com.yanlab.app.presentation.plan.PlanScreen
import com.yanlab.app.presentation.settings.ResetPasswordScreen
import com.yanlab.app.presentation.settings.SettingsHelpScreen
import com.yanlab.app.presentation.settings.SettingsScreen
import com.yanlab.app.presentation.study.StudyModule
import com.yanlab.app.presentation.study.StudyScreen
import com.yanlab.app.presentation.study.exam.ExamScreen
import com.yanlab.app.presentation.study.exam.session.PracticeSessionScreen
import com.yanlab.app.presentation.study.learning.LearningScreen
import com.yanlab.app.presentation.study.learning.LessonDetailScreen
import com.yanlab.app.presentation.study.paper.PaperScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String,
    wallpaperResId: Int? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        composable(Route.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Route.Study.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = { navController.navigate(Route.Register.route) }
            )
        }

        composable(Route.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Route.Study.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Route.Study.route) {
            StudyScreen(
                onModuleSelected = { module ->
                    val targetRoute = when (module) {
                        StudyModule.PAPER -> Route.StudyPaper.route
                        StudyModule.LEARNING -> Route.StudyLearning.route
                        StudyModule.EXAM -> Route.StudyExam.route
                    }
                    navController.navigate(targetRoute)
                },
                onContinueLearning = {
                    navController.navigate(Route.Plan.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Route.Plan.route) {
            PlanScreen()
        }

        composable(Route.Fun.route) {
            EntertainmentScreen(
                onOpenMoodWall = { navController.navigate(Route.MoodWall.route) }
            )
        }

        composable(Route.AI.route) {
            AIScreen(
                wallpaperResId = wallpaperResId
            )
        }

        composable(Route.Settings.route) {
            SettingsScreen(
                onNavigateToResetPassword = { navController.navigate(Route.ResetPassword.route) },
                onNavigateToHelp = { navController.navigate(Route.SettingsHelp.route) },
                onLogoutSuccess = {
                    navController.navigate(Route.Login.route) {
                        // 清空整个后台堆栈，确保用户退出后不能通过返回键回到主应用
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.MoodWall.route) {
            MoodWallScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.StudyPaper.route) {
            PaperScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.StudyLearning.route) {
            LearningScreen(
                onBack = { navController.popBackStack() },
                onOpenLesson = { lessonId ->
                    navController.navigate(StudyDestinations.lessonDetail(lessonId))
                }
            )
        }

        composable(Route.StudyExam.route) {
            ExamScreen(
                onBack = { navController.popBackStack() },
                onOpenPracticeSession = { bankId ->
                    navController.navigate(StudyDestinations.practiceSession(bankId))
                }
            )
        }

        composable(
            route = StudyDestinations.PracticeSession,
            arguments = listOf(
                navArgument(StudyDestinations.Args.BankId) { defaultValue = ""; nullable = false }
            )
        ) {
            PracticeSessionScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = StudyDestinations.LessonDetail,
            arguments = listOf(
                navArgument(StudyDestinations.Args.LessonId) { defaultValue = ""; nullable = false }
            )
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString(StudyDestinations.Args.LessonId).orEmpty()
            LessonDetailScreen(
                lessonId = lessonId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.ResetPassword.route) {
            ResetPasswordScreen(onBack = { navController.popBackStack() })
        }

        composable(Route.SettingsHelp.route) {
            SettingsHelpScreen(onBack = { navController.popBackStack() })
        }
    }
}
