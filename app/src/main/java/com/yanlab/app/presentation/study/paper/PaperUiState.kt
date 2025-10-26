package com.yanlab.app.presentation.study.paper

import com.yanlab.app.domain.study.model.PaperResource

/**
 * 论文我超爱 UI 状态
 * 
 * 管理导航列表和 WebView 显示状态
 */
data class PaperUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    
    // 论文资源列表（树形结构）
    val paperResources: List<PaperResource> = emptyList(),
    
    // 当前选中的资源
    val selectedResource: PaperResource? = null,
    
    // 展开的导航分组（用于折叠列表）
    val expandedGroups: Set<String> = emptySet(),
    
    // WebView 状态
    val isWebViewLoading: Boolean = false,
    val webViewError: String? = null,
    val webViewProgress: Int = 0,
    
    // 抽屉状态（移动端）
    val isDrawerOpen: Boolean = false
)

