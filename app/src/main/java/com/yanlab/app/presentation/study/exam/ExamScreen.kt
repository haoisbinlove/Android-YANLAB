package com.yanlab.app.presentation.study.exam

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.study.exam.components.*

/**
 * 考公考公！- 主屏幕
 * 
 * 显示题库列表、打卡功能
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(
    viewModel: ExamViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 显示 Snackbar
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }
    
    // 打卡对话框
    if (uiState.showCheckInDialog) {
        CheckInDialog(
            onDismiss = viewModel::dismissCheckInDialog,
            onConfirm = { questionCount, duration ->
                viewModel.checkIn(questionCount, duration)
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("考公考公！") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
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
                        Button(onClick = viewModel::refresh) {
                            Text("重试")
                        }
                    }
                }
                
                else -> {
                    ExamContent(
                        uiState = uiState,
                        onSelectType = viewModel::selectExamType,
                        onCheckIn = viewModel::showCheckInDialog,
                        onBankClick = { /* TODO: 导航到刷题页面 */ }
                    )
                }
            }
        }
    }
}

/**
 * 考试内容区域
 */
@Composable
private fun ExamContent(
    uiState: ExamUiState,
    onSelectType: (com.yanlab.app.domain.study.model.ExamType) -> Unit,
    onCheckIn: () -> Unit,
    onBankClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 考试类型切换器
        item {
            ExamTypeSwitcher(
                selectedType = uiState.selectedType,
                onSelectType = onSelectType
            )
        }
        
        // 连续打卡徽章
        item {
            CheckInStreakBadge(
                consecutiveDays = uiState.consecutiveDays,
                hasCheckedToday = uiState.hasCheckedInToday,
                onCheckIn = onCheckIn
            )
        }
        
        // 打卡日历
        if (uiState.checkInRecords.isNotEmpty()) {
            item {
                CheckInCalendar(
                    checkInRecords = uiState.checkInRecords
                )
            }
        }
        
        // 统计信息
        item {
            ExamStatsCard(uiState)
        }
        
        // 题库列表标题
        item {
            Text(
                text = "${uiState.selectedType.displayName}题库",
                style = MaterialTheme.typography.titleLarge
            )
        }
        
        // 题库列表
        if (uiState.filteredBanks.isEmpty()) {
            item {
                EmptyBanksState()
            }
        } else {
            items(
                items = uiState.filteredBanks,
                key = { it.id }
            ) { bank ->
                QuestionBankCard(
                    bank = bank,
                    onClick = { onBankClick(bank.id) }
                )
            }
        }
    }
}

/**
 * 统计信息卡片
 */
@Composable
private fun ExamStatsCard(uiState: ExamUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem(
                label = "题库数",
                value = "${uiState.totalBanks}",
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            Divider(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.3f)
            )
            
            StatItem(
                label = "题目总数",
                value = "${uiState.totalQuestions}",
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            Divider(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.3f)
            )
            
            StatItem(
                label = "打卡天数",
                value = "${uiState.totalCheckInDays}",
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

/**
 * 统计项
 */
@Composable
private fun StatItem(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = color.copy(alpha = 0.7f)
        )
    }
}

/**
 * 空状态
 */
@Composable
private fun EmptyBanksState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📭",
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "暂无题库",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 打卡对话框
 */
@Composable
private fun CheckInDialog(
    onDismiss: () -> Unit,
    onConfirm: (questionCount: Int, duration: Int) -> Unit
) {
    var questionCount by remember { mutableStateOf("0") }
    var duration by remember { mutableStateOf("0") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("今日打卡") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = questionCount,
                    onValueChange = { questionCount = it },
                    label = { Text("刷题数量") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("用时（分钟）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val count = questionCount.toIntOrNull() ?: 0
                    val time = (duration.toIntOrNull() ?: 0) * 60  // 转换为秒
                    onConfirm(count, time)
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

