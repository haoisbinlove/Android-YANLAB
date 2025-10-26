package com.yanlab.app.presentation.study

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.study.paper.PaperScreen
import com.yanlab.app.presentation.study.learning.LearningScreen
import com.yanlab.app.presentation.study.exam.ExamScreen

/**
 * 学习板块根页面
 * 
 * Phase 1 验收页面：显示从 Mock 数据加载的学习板块内容
 * Phase 2: 添加子模块导航（论文我超爱）
 * Phase 3: 添加子模块导航（技术猛猛学）
 * Phase 4: 添加子模块导航（考公考公！）
 */
@Composable
fun StudyScreen(
    viewModel: StudyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // 导航状态管理
    var currentModule by remember { mutableStateOf<StudyModule?>(null) }
    
    when (currentModule) {
        StudyModule.PAPER -> {
            PaperScreen(
                onBack = { currentModule = null }
            )
        }
        StudyModule.LEARNING -> {
            LearningScreen(
                onBack = { currentModule = null }
            )
        }
        StudyModule.EXAM -> {
            ExamScreen(
                onBack = { currentModule = null }
            )
        }
        null -> {
            StudyContent(
                uiState = uiState,
                onRefresh = viewModel::refresh,
                onNavigateToModule = { module -> currentModule = module }
            )
        }
    }
}

/**
 * 学习板块子模块枚举
 */
enum class StudyModule {
    PAPER,      // 论文我超爱
    LEARNING,   // 技术猛猛学
    EXAM        // 考公考公！
}

@Composable
private fun StudyContent(
    uiState: StudyUiState,
    onRefresh: () -> Unit,
    onNavigateToModule: (StudyModule) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            uiState.error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "❌ ${uiState.error}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRefresh) {
                        Text("重试")
                    }
                }
            }
            
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 标题
                    item {
                        Text(
                            text = "📚 学习板块",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    
                    // 统计卡片
                    item {
                        StatsCard(uiState)
                    }
                    
                    // 论文资源
                    item {
                        ModuleSection(
                            title = "论文我超爱",
                            count = uiState.paperResources.size,
                            icon = "📄",
                            onClick = { onNavigateToModule(StudyModule.PAPER) }
                        )
                    }
                    
                    // 学习项目
                    item {
                        ModuleSection(
                            title = "技术猛猛学",
                            count = uiState.learningItems.size,
                            icon = "💡",
                            onClick = { onNavigateToModule(StudyModule.LEARNING) }
                        )
                    }
                    
                    // 题库
                    item {
                        ModuleSection(
                            title = "考公考公！",
                            count = uiState.questionBanks.size,
                            icon = "📝",
                            onClick = { onNavigateToModule(StudyModule.EXAM) }
                        )
                    }
                    
                    // Phase 1 验收标记
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "✅ Phase 1 验收成功",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "基础设施搭建完成：\n" +
                                            "• Clean Architecture 分层 ✓\n" +
                                            "• Room 数据库集成 ✓\n" +
                                            "• Hilt 依赖注入 ✓\n" +
                                            "• Mock 数据加载 ✓",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsCard(uiState: StudyUiState) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "学习统计",
                style = MaterialTheme.typography.titleMedium
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    label = "课程进度",
                    value = "${uiState.completedCourses}/${uiState.totalCourses}"
                )
                StatItem(
                    label = "题库题目",
                    value = "${uiState.totalQuestions}"
                )
                StatItem(
                    label = "连续打卡",
                    value = "${uiState.consecutiveCheckInDays}天"
                )
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ModuleSection(
    title: String, 
    count: Int, 
    icon: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = icon,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "$count 项",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}