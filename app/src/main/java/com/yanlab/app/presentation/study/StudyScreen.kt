package com.yanlab.app.presentation.study

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.common.WindowSizeClass
import com.yanlab.app.presentation.common.rememberWindowSizeClass
import com.yanlab.app.presentation.study.paper.PaperScreen
import com.yanlab.app.presentation.study.learning.LearningScreen
import com.yanlab.app.presentation.study.exam.ExamScreen

/**
 * 学习板块根页面 - Phase 5 整合版本
 * 
 * 特性：
 * - 响应式设计：手机使用 ScrollableTabRow，平板使用 NavigationRail
 * - Material 3 动画切换
 * - 统一的 SnackbarHost
 * - 三大模块无缝集成
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    viewModel: StudyViewModel = hiltViewModel()
) {
    val windowSizeClass = rememberWindowSizeClass()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 当前选中的模块
    var selectedModule by remember { mutableStateOf(StudyModule.PAPER) }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (windowSizeClass) {
            WindowSizeClass.COMPACT -> {
                // 手机：顶部 Tab 导航
                PhoneLayout(
                    selectedModule = selectedModule,
                    onModuleSelected = { selectedModule = it },
                    modifier = Modifier.padding(padding)
                )
            }
            WindowSizeClass.MEDIUM, WindowSizeClass.EXPANDED -> {
                // 平板/桌面：侧边 Rail 导航
                TabletLayout(
                    selectedModule = selectedModule,
                    onModuleSelected = { selectedModule = it },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

/**
 * 学习板块子模块枚举
 */
enum class StudyModule(
    val title: String,
    val icon: ImageVector
) {
    PAPER("论文我超爱", Icons.Default.Article),
    LEARNING("技术猛猛学", Icons.Default.School),
    EXAM("考公考公！", Icons.Default.Quiz)
}

/**
 * 手机布局：顶部 ScrollableTabRow
 */
@Composable
private fun PhoneLayout(
    selectedModule: StudyModule,
    onModuleSelected: (StudyModule) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // 顶部 Tab 导航
        ScrollableTabRow(
            selectedTabIndex = selectedModule.ordinal,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            StudyModule.values().forEach { module ->
                Tab(
                    selected = selectedModule == module,
                    onClick = { onModuleSelected(module) },
                    text = { Text(module.title) },
                    icon = { Icon(module.icon, contentDescription = module.title) }
                )
            }
        }
        
        // 内容区域（带动画切换）
        AnimatedContent(
            targetState = selectedModule,
            transitionSpec = {
                slideInHorizontally { width -> width } + fadeIn() togetherWith
                        slideOutHorizontally { width -> -width } + fadeOut()
            },
            label = "study_module_animation"
        ) { module ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (module) {
                    StudyModule.PAPER -> PaperScreen(onBack = {})
                    StudyModule.LEARNING -> LearningScreen(onBack = {})
                    StudyModule.EXAM -> ExamScreen(onBack = {})
                }
            }
        }
    }
}

/**
 * 平板布局：左侧 NavigationRail
 */
@Composable
private fun TabletLayout(
    selectedModule: StudyModule,
    onModuleSelected: (StudyModule) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        // 左侧 NavigationRail
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            StudyModule.values().forEach { module ->
                NavigationRailItem(
                    selected = selectedModule == module,
                    onClick = { onModuleSelected(module) },
                    icon = { Icon(module.icon, contentDescription = module.title) },
                    label = { Text(module.title) }
                )
            }
        }
        
        // 右侧内容区域（带动画切换）
        AnimatedContent(
            targetState = selectedModule,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "study_module_animation_tablet",
            modifier = Modifier.weight(1f)
        ) { module ->
            when (module) {
                StudyModule.PAPER -> PaperScreen(onBack = {})
                StudyModule.LEARNING -> LearningScreen(onBack = {})
                StudyModule.EXAM -> ExamScreen(onBack = {})
            }
        }
    }
}
