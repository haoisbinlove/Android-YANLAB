package com.yanlab.app.presentation.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yanlab.app.presentation.ai.component.AiWallpaperScaffold
import com.yanlab.app.presentation.ai.component.ChatBubble
import com.yanlab.app.presentation.ai.component.ChatInputBar
import com.yanlab.app.presentation.ai.component.PromptSuggestions
import com.yanlab.app.presentation.ai.component.ReminderCard
import com.yanlab.app.presentation.ai.component.SmartAssistant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIScreen(
    wallpaperResId: Int? = null,
    viewModel: AiViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.toastMessage) {
        val toast = uiState.toastMessage
        if (!toast.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toast)
            viewModel.dismissToast()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val error = uiState.errorMessage
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.dismissError()
        }
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    val resolvedWallpaper = wallpaperResId ?: uiState.wallpaperResId

    AiWallpaperScaffold(wallpaperResId = resolvedWallpaper) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "🤗 YanYan AI 小助手",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "有什么问题可以尽情问我哦~",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 12.dp),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            uiState.activeReminder?.let { reminder ->
                                ReminderCard(
                                    reminder = reminder,
                                    onConfirm = viewModel::acknowledgeReminder
                                )
                            }
                        }

                        items(uiState.messages, key = { it.id }) { message ->
                            ChatBubble(message = message)
                        }

                        if (!uiState.typingPreview.isNullOrBlank()) {
                            item("typing") {
                                Text(
                                    text = "YanYan 正在输入… ${uiState.typingPreview}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    PromptSuggestions(
                        prompts = uiState.recommendedQuestions,
                        modifier = Modifier.padding(vertical = 8.dp),
                        onPromptSelected = viewModel::applyRecommendation
                    )

                    ChatInputBar(
                        value = uiState.inputText,
                        enabled = !uiState.isStreaming,
                        placeholder = "说点什么，比如“帮我排今天的番茄钟”",
                        onValueChange = viewModel::updateInput,
                        onSend = viewModel::sendText,
                    )
                }

                SmartAssistant(
                    state = uiState.assistantState,
                    position = uiState.assistantPosition,
                    modifier = Modifier.fillMaxSize(),
                    onPositionChange = viewModel::updateAssistantPosition,
                    onClick = { viewModel.applyRecommendation("帮我制定专属学习提醒") }
                )
            }
        }
    }
}
