package com.yanlab.app.presentation.study.paper

import android.annotation.SuppressLint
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.model.ResourceType
import com.yanlab.app.presentation.common.rememberWindowSizeClass
import com.yanlab.app.presentation.common.isTablet
import kotlinx.coroutines.launch
import timber.log.Timber


@Composable
fun PaperScreen(
    viewModel: PaperViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val windowSizeClass = rememberWindowSizeClass()

    if (windowSizeClass.isTablet) {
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

        val rootResources = resources.filter { it.parentId == null }

        items(rootResources) { resource ->
            PaperNavigationItem(
                resource = resource,
                allResources = resources,
                selectedResourceId = selectedResource?.id,
                expandedGroups = expandedGroups,
                onSelectResource = onSelectResource,
                onToggleGroup = onToggleGroup,
                level = 0
            )
        }
    }
}

@Composable
private fun PaperNavigationItem(
    resource: PaperResource,
    allResources: List<PaperResource>,
    selectedResourceId: String?,
    expandedGroups: Set<String>,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    level: Int
) {
    val childResources = allResources.filter { it.parentId == resource.id }
    val hasChildren = childResources.isNotEmpty()
    val isSelected = resource.id == selectedResourceId
    val isExpanded = resource.id in expandedGroups

    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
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

    AnimatedVisibility(visible = isExpanded && hasChildren) {
        Column {
            childResources.forEach { childResource ->
                PaperNavigationItem(
                    resource = childResource,
                    allResources = allResources,
                    selectedResourceId = selectedResourceId,
                    expandedGroups = expandedGroups,
                    onSelectResource = onSelectResource,
                    onToggleGroup = onToggleGroup,
                    level = level + 1
                )
            }
        }
    }
}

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

    LaunchedEffect(selectedResource?.url) {
        selectedResource?.url?.let { url ->
            if (url.isNotBlank() && selectedResource.type == ResourceType.LINK) {
                webView.loadUrl(url)
            }
        }
    }

    var canGoBack by remember { mutableStateOf(false) }

    LaunchedEffect(webView) {
        canGoBack = webView.canGoBack()
    }

    BackHandler(enabled = canGoBack) {
        if (webView.canGoBack()) {
            webView.goBack()
        }
    }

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
                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize()
                )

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
