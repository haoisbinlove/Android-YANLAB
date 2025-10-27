package com.yanlab.app.presentation.study

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.study.paper.PaperScreen
import com.yanlab.app.presentation.study.learning.LearningScreen
import com.yanlab.app.presentation.study.exam.ExamScreen

/**
 * 学习板块根页面 - 新版本
 * 
 * 特性：
 * - 默认显示概览页面（三个模块入口卡片）
 * - 点击后进入对应模块的详细页面
 * - Material 3 动画切换
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    viewModel: StudyViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 当前选中的模块（null 表示显示概览页）
    var selectedModule by remember { mutableStateOf<StudyModule?>(null) }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        AnimatedContent(
            targetState = selectedModule,
            transitionSpec = {
                if (targetState == null) {
                    // 返回概览页
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                } else {
                    // 进入详情页
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                }
            },
            label = "study_navigation"
        ) { module ->
            if (module == null) {
                // 显示概览页
                StudyOverviewScreen(
                    onModuleClick = { selectedModule = it },
                    modifier = Modifier.padding(padding)
                )
            } else {
                // 显示详情页
                when (module) {
                    StudyModule.PAPER -> PaperScreen(onBack = { selectedModule = null })
                    StudyModule.LEARNING -> LearningScreen(onBack = { selectedModule = null })
                    StudyModule.EXAM -> ExamScreen(onBack = { selectedModule = null })
                }
            }
        }
    }
}

/**
 * 学习板块子模块枚举
 */
enum class StudyModule(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val gradient: List<Color>
) {
    PAPER(
        title = "论文我超爱",
        subtitle = "探索前沿学术资源",
        icon = Icons.Default.Article,
        gradient = listOf(
            Color(0xFFE3F2FD),  // 浅蓝
            Color(0xFFBBDEFB)   // 淡蓝
        )
    ),
    LEARNING(
        title = "技术猛猛学",
        subtitle = "系统化学习路径",
        icon = Icons.Default.School,
        gradient = listOf(
            Color(0xFFFFF3E0),  // 浅橙
            Color(0xFFFFE0B2)   // 淡橙
        )
    ),
    EXAM(
        title = "考公考公！",
        subtitle = "每日刷题打卡",
        icon = Icons.Default.Quiz,
        gradient = listOf(
            Color(0xFFF3E5F5),  // 浅紫
            Color(0xFFE1BEE7)   // 淡紫
        )
    )
}

/**
 * 学习板块概览页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudyOverviewScreen(
    onModuleClick: (StudyModule) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🌸 学习时光") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 今日学习进度卡片
            item {
                StudyProgressCard(
                    totalTasks = 5,
                    completedTasks = 3,
                    totalMinutes = 120,
                    completedMinutes = 65
                )
            }
            
            // 模块入口卡片
            item {
                Text(
                    text = "📚 学习板块",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            StudyModule.values().forEach { module ->
                item {
                    ModuleEntryCard(
                        module = module,
                        onClick = { onModuleClick(module) }
                    )
                }
            }
        }
    }
}

/**
 * 今日学习进度卡片
 */
@Composable
private fun StudyProgressCard(
    totalTasks: Int,
    completedTasks: Int,
    totalMinutes: Int,
    completedMinutes: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "今日学习进度",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 任务完成度
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val progress = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(80.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxSize(),
                            strokeWidth = 8.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "已完成任务: $completedTasks/$totalTasks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // 学习时长
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "$completedMinutes",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "分钟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = if (totalMinutes > 0) completedMinutes.toFloat() / totalMinutes else 0f,
                        modifier = Modifier.width(100.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "学习时长: $totalMinutes 分钟",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 继续学习按钮
            Button(
                onClick = { /* TODO: 跳转到上次学习位置 */ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("继续学习")
            }
        }
    }
}

/**
 * 模块入口卡片
 */
@Composable
private fun ModuleEntryCard(
    module: StudyModule,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    Modifier.drawWithContent {
                        drawRect(
                            brush = Brush.horizontalGradient(module.gradient)
                        )
                        drawContent()
                    }
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 图标
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = module.icon,
                            contentDescription = module.title,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 标题和副标题
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = module.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                
                // 箭头
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "进入",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}
