package com.yanlab.app.presentation.study.learning

import android.view.ViewGroup
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.yanlab.app.data.study.datasource.PracticeQuestionDto
import com.yanlab.app.domain.study.model.LearningItem
import com.yanlab.app.domain.study.model.LearningCategory
import com.yanlab.app.presentation.common.wallpaper.WallpaperBackground
import com.yanlab.app.presentation.common.wallpaper.WallpaperViewModel

/**
 * 课程详情（占位播放版）
 *
 * 仅展示章节列表和“占位视频”区域，不加载真实媒体。
 * 未来接入视频时，可在 VideoPlaceholder 区域替换为 ExoPlayer。
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LessonDetailScreen(
    lessonId: String,
    onBack: () -> Unit,
    viewModel: LearningDetailViewModel = hiltViewModel(),
    wallpaperViewModel: WallpaperViewModel = hiltViewModel()
)
{
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val wallpaperResId by wallpaperViewModel.wallpaperResId.collectAsState()

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    WallpaperBackground(
        wallpaperResId = wallpaperResId,
        overlayAlpha = 0.45f
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = uiState.lesson?.title ?: "课程详情",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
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
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(onClick = { /* 保持占位，不重试真实加载 */ }) {
                            Text("加载失败")
                        }
                    }
                }
                else -> {
                    LessonDetailContent(
                        lesson = uiState.lesson,
                        chapters = uiState.chapters,
                        currentIndex = uiState.currentChapterIndex,
                        onSelectChapter = viewModel::selectChapter,
                        demoQuestions = uiState.demoQuestions,
                        paddingValues = padding
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonDetailContent(
    lesson: LearningItem?,
    chapters: List<PlaceholderChapter>,
    currentIndex: Int,
    onSelectChapter: (Int) -> Unit,
    demoQuestions: List<PracticeQuestionDto>,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        when (lesson?.category) {
            LearningCategory.COURSE -> {
                VideoPreview(
                    lessonId = lesson.id,
                    title = lesson.title
                )
            }
            LearningCategory.PRACTICE,
            LearningCategory.EXAM -> {
                TechPracticeDemo(
                    lesson = lesson,
                    questions = demoQuestions
                )
            }
            else -> {
                VideoPlaceholder(
                    title = chapters.getOrNull(currentIndex)?.title ?: "",
                    status = chapters.getOrNull(currentIndex)?.status ?: ""
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (lesson?.category != LearningCategory.PRACTICE && lesson?.category != LearningCategory.EXAM) {
            LessonMeta(lesson)
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (lesson?.category == LearningCategory.COURSE) {
            ChapterList(
                chapters = chapters,
                currentIndex = currentIndex,
                onSelectChapter = onSelectChapter
            )
        }
    }
}

@Composable
private fun VideoPlaceholder(title: String, status: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 16.dp),
        tonalElevation = 4.dp,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "视频",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (status.isNotBlank()) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoPreview(
    lessonId: String,
    title: String
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    val latestTitle by rememberUpdatedState(title)

    val player = remember(lessonId) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.Builder()
                // 依赖 ./gradlew :app:syncTechLearningAssets 把素材同步到 assets/tech-learning/previews
                .setUri("asset:///tech-learning/previews/$lessonId.mp4")
                // “截取”演示：只播放前 90 秒（不改动原视频文件）
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(0)
                        .setEndPositionMs(90_000)
                        .build()
                )
                .build()
            setMediaItem(mediaItem)
            prepare()
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(playerError: PlaybackException) {
                error = playerError.message ?: "视频加载失败"
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(horizontal = 16.dp),
        tonalElevation = 4.dp,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        useController = true
                        this.player = player
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(10.dp)
                    .align(Alignment.TopStart)
            ) {
                Text(
                    text = latestTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (error != null) {
                    Text(
                        text = "提示：${error ?: ""}（请先运行 syncTechLearningAssets 同步素材）",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFCDD2)
                    )
                }
            }
        }
    }
}

@Composable
private fun TechPracticeDemo(
    lesson: LearningItem,
    questions: List<PracticeQuestionDto>
) {
    val totalCount = lesson.chapterCount.takeIf { it > 0 } ?: 0
    var index by remember(lesson.id) { mutableStateOf(0) }
    var selected by remember(lesson.id, index) { mutableStateOf<Int?>(null) }
    var submitted by remember(lesson.id, index) { mutableStateOf(false) }

    val current = questions.getOrNull(index)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "示例题 ${index + 1} / ${questions.size.coerceAtLeast(1)}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "说明：以下为示例题，用于验证“刷题流程”。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val question = current ?: run {
            Text(
                text = "暂无题目",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = question.stem, style = MaterialTheme.typography.bodyLarge)
                question.options.forEachIndexed { optionIndex, option ->
                    val isSelected = selected == optionIndex
                    val showResult = submitted
                    val isCorrectOption = optionIndex == question.correctIndex
                    val optionColor = when {
                        !showResult && isSelected -> MaterialTheme.colorScheme.primary
                        showResult && isCorrectOption -> Color(0xFF2E7D32)
                        showResult && isSelected && !isCorrectOption -> Color(0xFFC62828)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    OutlinedButton(
                        onClick = { selected = optionIndex },
                        enabled = !submitted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = option, color = optionColor)
                    }
                }
            }
        }

        if (submitted) {
            val ok = selected == question.correctIndex
            val correctText = if (ok) "回答正确" else "回答错误"
            val correctColor = if (ok) Color(0xFF2E7D32) else Color(0xFFC62828)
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
                onClick = { submitted = true },
                enabled = selected != null && !submitted,
                modifier = Modifier.weight(1f)
            ) {
                Text("提交")
            }

            val isLast = index >= questions.size - 1
            Button(
                onClick = {
                    if (isLast) {
                        index = 0
                        selected = null
                        submitted = false
                    } else {
                        index += 1
                        selected = null
                        submitted = false
                    }
                },
                enabled = submitted,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isLast) "完成" else "下一题")
            }
        }
    }
}

@Composable
private fun LessonMeta(lesson: LearningItem?) {
    if (lesson == null) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetaChip(label = lesson.category.displayName)
        MetaChip(label = lesson.difficulty.displayName)
        if (lesson.chapterCount > 0) {
            MetaChip(
                label = when (lesson.category) {
                    LearningCategory.COURSE -> "${lesson.chapterCount} 章节"
                    else -> "${lesson.chapterCount} 题"
                }
            )
        }
    }
}

@Composable
private fun MetaChip(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun ChapterList(
    chapters: List<PlaceholderChapter>,
    currentIndex: Int,
    onSelectChapter: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(chapters, key = { _, item -> item.id }) { index, chapter ->
            val isActive = index == currentIndex
            Surface(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSelectChapter(index) },
                color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = if (isActive) 2.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
