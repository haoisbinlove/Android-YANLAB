package com.yanlab.app.presentation.study.paper

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.model.ResourceType
import com.yanlab.app.presentation.common.WindowSizeClass
import com.yanlab.app.presentation.common.isMobile
import com.yanlab.app.presentation.common.rememberWindowSizeClass
import timber.log.Timber

/**
 * 论文我超爱 - 主屏幕
 * 
 * 响应式布局：
 * - 移动端（< 600dp）：ModalNavigationDrawer + TopBar 汉堡菜单
 * - 平板端（≥ 600dp）：Row 左右分屏（3:7 比例）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperScreen(
    viewModel: PaperViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val windowSizeClass = rememberWindowSizeClass()
    
    // 响应式布局选择
    if (windowSizeClass.isMobile) {
        MobilePaperLayout(
            uiState = uiState,
            onBack = onBack,
            onSelectResource = viewModel::selectResource,
            onToggleGroup = viewModel::toggleGroup,
            onToggleDrawer = viewModel::toggleDrawer,
            onCloseDrawer = viewModel::closeDrawer,
            onWebViewProgress = viewModel::updateWebViewProgress,
            onWebViewError = viewModel::setWebViewError
        )
    } else {
        TabletPaperLayout(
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
 * 移动端布局 - ModalNavigationDrawer
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MobilePaperLayout(
    uiState: PaperUiState,
    onBack: () -> Unit,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    onToggleDrawer: () -> Unit,
    onCloseDrawer: () -> Unit,
    onWebViewProgress: (Int) -> Unit,
    onWebViewError: (String?) -> Unit
) {
    val drawerState = rememberDrawerState(
        initialValue = if (uiState.isDrawerOpen) DrawerValue.Open else DrawerValue.Closed
    )
    
    // 同步抽屉状态
    LaunchedEffect(uiState.isDrawerOpen) {
        if (uiState.isDrawerOpen) {
            drawerState.open()
        } else {
            drawerState.close()
        }
    }
    
    LaunchedEffect(drawerState.currentValue) {
        if (drawerState.currentValue == DrawerValue.Closed && uiState.isDrawerOpen) {
            onCloseDrawer()
        }
    }
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp)
            ) {
                PaperNavigationList(
                    resources = uiState.paperResources,
                    selectedResource = uiState.selectedResource,
                    expandedGroups = uiState.expandedGroups,
                    onSelectResource = onSelectResource,
                    onToggleGroup = onToggleGroup
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            text = uiState.selectedResource?.title ?: "论文我超爱",
                            maxLines = 1
                        ) 
                    },
                    navigationIcon = {
                        IconButton(onClick = onToggleDrawer) {
                            Icon(Icons.Default.Menu, contentDescription = "打开导航")
                        }
                    },
                    actions = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.Close, contentDescription = "关闭")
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
                isSelected = resource.id == selectedResource?.id,
                isExpanded = resource.id in expandedGroups,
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
    isSelected: Boolean,
    isExpanded: Boolean,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    level: Int
) {
    val childResources = allResources.filter { it.parentId == resource.id }
    val hasChildren = childResources.isNotEmpty()
    
    // 主项
    Surface(
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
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
                    imageVector = if (isExpanded) {
                        Icons.Default.ExpandMore
                    } else {
                        Icons.Default.ChevronRight
                    },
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
                PaperNavigationItem(
                    resource = childResource,
                    allResources = allResources,
                    isSelected = childResource.id == resource.id,
                    isExpanded = childResource.id in emptySet(), // 子项展开状态需要从父级传递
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
                        progress = progress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}

