package com.yanlab.app.presentation.study.exam

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.domain.study.model.ExamType
import com.yanlab.app.presentation.common.wallpaper.WallpaperBackground
import com.yanlab.app.presentation.common.wallpaper.WallpaperViewModel
import com.yanlab.app.presentation.study.exam.components.CheckInCalendar
import com.yanlab.app.presentation.study.exam.components.CheckInStreakBadge
import com.yanlab.app.presentation.study.exam.components.ExamTypeSwitcher
import com.yanlab.app.presentation.study.exam.components.QuestionBankCard

/**
 * 考公考公主界面，加入壁纸背景以统一视觉。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(
    viewModel: ExamViewModel = hiltViewModel(),
    wallpaperViewModel: WallpaperViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onOpenPracticeSession: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val wallpaperResId by wallpaperViewModel.wallpaperResId.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    if (uiState.showCheckInDialog) {
        CheckInDialog(
            onDismiss = viewModel::dismissCheckInDialog,
            onConfirm = { count, duration ->
                viewModel.checkIn(count, duration)
            }
        )
    }

    WallpaperBackground(
        wallpaperResId = wallpaperResId,
        overlayAlpha = 0.45f
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("考公考公") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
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
                                text = "加载失败：${uiState.error}",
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
                            onBankClick = onOpenPracticeSession
                         )
                     }
                 }
             }
        }
    }
}

@Composable
private fun ExamContent(
    uiState: ExamUiState,
    onSelectType: (ExamType) -> Unit,
    onCheckIn: () -> Unit,
    onBankClick: (String) -> Unit
) {
    var showCheckInCalendar by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.hasCheckedInToday) {
        showCheckInCalendar = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ExamTypeSwitcher(
                selectedType = uiState.selectedType,
                onSelectType = onSelectType
            )
        }

        item {
            CheckInStreakBadge(
                consecutiveDays = uiState.consecutiveDays,
                hasCheckedToday = uiState.hasCheckedInToday,
                onCheckIn = onCheckIn,
                onCheckedBadgeClick = { showCheckInCalendar = !showCheckInCalendar }
            )
        }

        if (uiState.hasCheckedInToday && showCheckInCalendar) {
            item {
                CheckInCalendar(
                    checkInRecords = uiState.checkInRecords
                )
            }
        }

        item {
            ExamStatsCard(uiState)
        }

        item {
            Text(
                text = "${uiState.selectedType.displayName}题库",
                style = MaterialTheme.typography.titleLarge
            )
        }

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
                label = "累计打卡",
                value = "${uiState.totalCheckInDays}",
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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

@Composable
private fun CheckInDialog(
    onDismiss: () -> Unit,
    onConfirm: (questionCount: Int, durationMinutes: Int) -> Unit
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
                    val minutes = duration.toIntOrNull() ?: 0
                    onConfirm(count, minutes * 60)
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
