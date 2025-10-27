package com.yanlab.app.presentation.study.paper

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.R
import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.model.ResourceType
import kotlinx.coroutines.launch

/**
 * 论文我超爱 - 学术资源页面
 * 
 * 功能特点：
 * 1. 左上角：返回按钮
 * 2. 右上角：折叠资源导航菜单
 * 3. 点击资源：显示静态页面（Logo + 链接 + 提示文字）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperScreen(
    viewModel: PaperViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // 菜单展开状态
    var menuExpanded by remember { mutableStateOf(false) }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("论文我超爱") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    // 右上角菜单按钮
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "资源导航"
                            )
                        }
                        
                        // 下拉菜单显示资源导航
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier
                                .heightIn(max = 500.dp) // 限制最大高度
                                .width(280.dp) // 设置菜单宽度
                        ) {
                            // 添加滚动容器
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 8.dp)
                            ) {
                                PaperNavigationMenu(
                                    resources = uiState.paperResources,
                                    selectedResourceId = uiState.selectedResource?.id,
                                    expandedGroups = uiState.expandedGroups,
                                    onSelectResource = {
                                        viewModel.selectResource(it)
                                        menuExpanded = false
                                    },
                                    onToggleGroup = viewModel::toggleGroup
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.selectedResource != null) {
                // 显示静态资源详情页
                ResourceDetailPage(
                    resource = uiState.selectedResource!!,
                    onCopyLink = { link ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("资源链接", link)
                        clipboard.setPrimaryClip(clip)
                        
                        scope.launch {
                            snackbarHostState.showSnackbar("链接已复制到剪贴板")
                        }
                    }
                )
            } else {
                // 未选择资源时显示提示
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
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
                        text = "点击右上角菜单选择资源",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 资源导航菜单（递归显示）
 */
@Composable
private fun PaperNavigationMenu(
    resources: List<PaperResource>,
    selectedResourceId: String?,
    expandedGroups: Set<String>,
    onSelectResource: (PaperResource) -> Unit,
    onToggleGroup: (String) -> Unit,
    level: Int = 0
) {
    val rootResources = if (level == 0) {
        resources.filter { it.parentId == null }
    } else {
        resources
    }
    
    rootResources.forEach { resource ->
        val childResources = resources.filter { it.parentId == resource.id }
        val hasChildren = childResources.isNotEmpty()
        val isExpanded = resource.id in expandedGroups
        
        DropdownMenuItem(
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 缩进
                    Spacer(modifier = Modifier.width((level * 16).dp))
                    
                    // 图标
                    Icon(
                        imageVector = if (resource.type == ResourceType.GROUP) {
                            if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight
                        } else {
                            Icons.Default.Link
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (resource.id == selectedResourceId) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // 文字
                    Text(
                        text = resource.title,
                        style = if (resource.type == ResourceType.GROUP) {
                            MaterialTheme.typography.titleSmall
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = if (resource.id == selectedResourceId) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            },
            onClick = {
                if (resource.type == ResourceType.GROUP) {
                    onToggleGroup(resource.id)
                } else {
                    onSelectResource(resource)
                }
            }
        )
        
        // 递归显示子项
        if (isExpanded && hasChildren) {
            PaperNavigationMenu(
                resources = childResources,
                selectedResourceId = selectedResourceId,
                expandedGroups = expandedGroups,
                onSelectResource = onSelectResource,
                onToggleGroup = onToggleGroup,
                level = level + 1
            )
        }
    }
}

/**
 * 资源详情静态页面
 * 
 * 显示：Logo + 链接 + 提示文字
 */
@Composable
private fun ResourceDetailPage(
    resource: PaperResource,
    onCopyLink: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        // Logo 卡片
        Card(
            modifier = Modifier
                .size(120.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "资源图标",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 资源标题
        Text(
            text = resource.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // 链接卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "链接",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = "资源链接",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 链接文本
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = resource.url,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 复制按钮
                TextButton(
                    onClick = { onCopyLink(resource.url) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "复制",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("复制链接")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 提示文字
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💡",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(end = 12.dp)
                )
                
                Text(
                    text = "为了您能更好更方便地使用服务，请您复制链接到浏览器中打开（害羞）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Start
                )
            }
        }
        
        // 底部留白，确保内容可以完整滚动
        Spacer(modifier = Modifier.height(32.dp))
    }
}
