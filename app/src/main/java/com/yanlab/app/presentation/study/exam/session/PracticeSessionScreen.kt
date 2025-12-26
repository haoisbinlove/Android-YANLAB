package com.yanlab.app.presentation.study.exam.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.common.wallpaper.WallpaperBackground
import com.yanlab.app.presentation.common.wallpaper.WallpaperViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeSessionScreen(
    onBack: () -> Unit,
    viewModel: PracticeSessionViewModel = hiltViewModel(),
    wallpaperViewModel: WallpaperViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val wallpaperResId by wallpaperViewModel.wallpaperResId.collectAsState()

    WallpaperBackground(
        wallpaperResId = wallpaperResId,
        overlayAlpha = 0.45f
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                TopAppBar(
                    title = { Text(uiState.bankTitle.ifBlank { "刷题" }) },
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
            }
        ) { padding ->
            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    }
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.errorMessage ?: "",
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(onClick = viewModel::restart) {
                            Text("重试/重置")
                        }
                        OutlinedButton(onClick = onBack) {
                            Text("返回题库列表")
                        }
                    }
                }

                else -> {
                    PracticeContent(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        uiState = uiState,
                        onSelectOption = viewModel::selectOption,
                        onSubmit = viewModel::submitAnswer,
                        onNext = viewModel::nextQuestion,
                        onBack = onBack
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeContent(
    uiState: PracticeSessionUiState,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val question = uiState.currentQuestion ?: run {
        Column(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("暂无题目")
            OutlinedButton(onClick = onBack) { Text("返回") }
        }
        return
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "示例题 ${uiState.currentIndex + 1} / ${uiState.totalDemoQuestions}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "说明：以下为演示题（自编），用于验证“刷题流程”与统计更新。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = question.stem, style = MaterialTheme.typography.bodyLarge)
                question.options.forEachIndexed { index, option ->
                    val isSelected = uiState.selectedOptionIndex == index
                    val showResult = uiState.hasSubmitted
                    val isCorrectOption = index == question.correctIndex
                    val optionColor = when {
                        !showResult && isSelected -> MaterialTheme.colorScheme.primary
                        showResult && isCorrectOption -> Color(0xFF2E7D32)
                        showResult && isSelected && !isCorrectOption -> Color(0xFFC62828)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    OutlinedButton(
                        onClick = { onSelectOption(index) },
                        enabled = !uiState.hasSubmitted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = option, color = optionColor)
                    }
                }
            }
        }

        if (uiState.hasSubmitted) {
            val correctText = if (uiState.isCorrect == true) "回答正确" else "回答错误"
            val correctColor = if (uiState.isCorrect == true) Color(0xFF2E7D32) else Color(0xFFC62828)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(correctText, color = correctColor, style = MaterialTheme.typography.titleMedium)
                    if (question.explanation.isNotBlank()) {
                        Text(text = "解析：${question.explanation}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = "来源：${question.source}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onSubmit,
                enabled = uiState.selectedOptionIndex != null && !uiState.hasSubmitted,
                modifier = Modifier.weight(1f)
            ) {
                Text("提交")
            }

            val isLast = uiState.currentIndex >= uiState.totalDemoQuestions - 1
            Button(
                onClick = { if (isLast) onBack() else onNext() },
                enabled = uiState.hasSubmitted,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isLast) "完成" else "下一题")
            }
        }
    }
}
