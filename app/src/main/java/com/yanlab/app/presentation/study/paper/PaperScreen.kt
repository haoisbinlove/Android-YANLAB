package com.yanlab.app.presentation.study.paper

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.study.paper.model.PaperResource
import com.yanlab.app.presentation.study.paper.model.ResourceType
import kotlinx.coroutines.launch
import timber.log.Timber


@Composable
fun PaperScreen(
    viewModel: PaperViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState = viewModel.uiState

    // 根据屏幕配置选择合适的布局
    // （这里用一个简化的方式判断，实际项目可以创建更完善的工具类）
    val configuration = LocalContext.current.resources.configuration
    val isTablet = configuration.screenWidthDp > 600

    if (isTablet) {
        TabletPaperLayout(
            uiState = uiState,
            onBack = onBack,
            onSelectResource = viewModel::selectResource,
            onToggleGroup = viewModel::toggleGroup,
            onWebViewProgress = viewModel::updateWebViewProgress,
            onWebViewError = viewModel::setWebViewError
        )
    } else {
        PhonePaperLayout(
            uiState = uiState,
            onBack = onBack,
            onSelectResource = viewModel::selectResource,
            onToggleGroup = viewModel::toggleGroup,
            onWebViewProgress = viewModel::updateWebViewProgress,
            onWebViewError = viewModel::setWebViewError
        )
    }
}

/**
 * 手机端布局 - 抽屉导航
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhonePaperLayout(
    uiState: PaperUiState,
    onBack: () -> Unit,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    onWebViewProgress: (Int) -> Unit,
    onWebViewError: (String?) -> Unit
) {
    val drawerState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                PaperNavigationList(
                    resources = uiState.paperResources,
                    selectedResource = uiState.selectedResource,
                    expandedGroups = uiState.expandedGroups,
                    onSelectResource = {
                        onSelectResource(it)
                        // 在手机端，选择后自动关闭抽屉
                        scope.launch { drawerState.close() }
                    },
                    onToggleGroup = onToggleGroup
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(uiState.selectedResource?.title ?: "论文") },
                    navigationIcon = {
                        // 汉堡菜单，点击打开抽屉
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "打开导航")
                        }
                    }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                PaperWebViewContent(
                    selectedResource = uiState.selectedResource,
                    isLoading = uiState.isWebViewLoading,
                    error = uiState.webViewError,
                    progress = uiState.webViewProgress,
                    onProgress = onWebViewProgress,
                    onError = onWebViewError
                )
            }
        }
    }
}

/**
 * 平板端布局 - Row 左右分屏（3:7）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabletPaperLayout(
    uiState: PaperUiState,
    onBack: () -> Unit,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    onWebViewProgress: (Int) -> Unit,
    onWebViewError: (String?) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("论文我超爱") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 左侧导航区域（30%）
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.3f),
                tonalElevation = 1.dp
            ) {
                PaperNavigationList(
                    resources = uiState.paperResources,
                    selectedResource = uiState.selectedResource,
                    expandedGroups = uiState.expandedGroups,
                    onSelectResource = onSelectResource,
                    onToggleGroup = onToggleGroup
                )
            }

            // 右侧 WebView 区域（70%）
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.7f)
            ) {
                PaperWebViewContent(
                    selectedResource = uiState.selectedResource,
                    isLoading = uiState.isWebViewLoading,
                    error = uiState.webViewError,
                    progress = uiState.webViewProgress,
                    onProgress = onWebViewProgress,
                    onError = onWebViewError
                )
            }
        }
    }
}

/**
 * 论文资源导航列表
 *
 * 支持折叠/展开的树形结构
 */
@Composable
private fun PaperNavigationList(
    resources: List<PaperResource>,
    selectedResource: PaperResource?,
    expandedGroups: Set<String>,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            Text(
                text = "📚 资源导航",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // 构建树形结构
        val rootResources = resources.filter { it.parentId == null }

        items(rootResources) { resource ->
            PaperNavigationItem(
                resource = resource,
                allResources = resources,
                selectedResource = selectedResource,
                expandedGroups = expandedGroups,
                onSelectResource = onSelectResource,
                onToggleGroup = onToggleGroup,
                level = 0
            )
        }
    }
}

/**
 * 单个导航项（支持递归渲染子项）
 */
@Composable
private fun PaperNavigationItem(
    resource: PaperResource,
    allResources: List<PaperResource>,
    selectedResource: PaperResource?,
    expandedGroups: Set<String>,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    level: Int
) {
    val childResources = allResources.filter { it.parentId == resource.id }
    val hasChildren = childResources.isNotEmpty()

    // 从传入的参数中计算当前项的状态
    val isSelected = resource.id == selectedResource?.id
    val isExpanded = resource.id in expandedGroups

    // 主项
    Surface(
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent // 使用透明背景，依赖父 Surface 的颜色
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable { 
                    if (resource.type == ResourceType.GROUP) {
                        onToggleGroup(resource.id)
                    } else {
                        onSelectResource(resource)
                    }
                }
                .padding(
                    start = (16 + level * 16).dp,
                    top = 12.dp,
                    bottom = 12.dp,
                    end = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            if (resource.type == ResourceType.GROUP) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 标题
            Text(
                text = resource.title,
                style = if (resource.type == ResourceType.GROUP) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // 子项（递归）
    AnimatedVisibility(visible = isExpanded && hasChildren) {
        Column {
            childResources.forEach { childResource ->
                // 递归调用，并正确传递状态
                PaperNavigationItem(
                    resource = childResource,
                    allResources = allResources,
                    selectedResource = selectedResource,
                    expandedGroups = expandedGroups,
                    onSelectResource = onSelectResource,
                    onToggleGroup = onToggleGroup,
                    level = level + 1
                )
            }
        }
    }
}


/**
 * WebView 内容区域
 *
 * 使用 DisposableEffect 防止内存泄漏
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PaperWebViewContent(
    selectedResource: PaperResource?,
    isLoading: Boolean,
    error: String?,
    progress: Int,
    onProgress: (Int) -> Unit,
    onError: (String?) -> Unit
) {
    val context = LocalContext.current

    // 创建 WebView 实例（只创建一次）
    val webView = remember {
        WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
            }
        }
    }

    // 配置 WebViewClient
    LaunchedEffect(webView) {
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                onProgress(0)
                onError(null)
                Timber.d("WebView loading: $url")
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                onProgress(100)
                Timber.d("WebView loaded: $url")
            }

            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                onError("加载失败: $description")
                Timber.e("WebView error: $description at $failingUrl")
            }
        }
    }

    // 加载 URL
    LaunchedEffect(selectedResource?.url) {
        selectedResource?.url?.let { url ->
            if (url.isNotBlank() && selectedResource.type == ResourceType.LINK) {
                webView.loadUrl(url)
            }
        }
    }

    // 处理返回栈
    var canGoBack by remember { mutableStateOf(false) }

    LaunchedEffect(webView) {
        // 监听 WebView 返回栈状态（简化实现，实际应该监听 URL 变化）
        canGoBack = webView.canGoBack()
    }

    BackHandler(enabled = canGoBack) {
        if (webView.canGoBack()) {
            webView.goBack()
        }
    }

    // DisposableEffect 防止内存泄漏
    DisposableEffect(webView) {
        onDispose {
            Timber.d("WebView disposing")
            webView.stopLoading()
            webView.clearCache(true)
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            selectedResource == null -> {
                // 未选中任何资源
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "请从左侧选择资源",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            error != null -> {
                // 加载错误
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { webView.reload() }) {
                        Text("重新加载")
                    }
                }
            }

            else -> {
                // 显示 WebView
                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize()
                )

                // 加载进度条
                if (isLoading && progress < 100) {
                    LinearProgressIndicator(
                        progress = progress / 100f, // 修正：直接传递 Float
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}
