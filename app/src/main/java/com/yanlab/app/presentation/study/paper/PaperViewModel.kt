package com.yanlab.app.presentation.study.paper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.usecase.GetPaperResourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * 论文我超爱 ViewModel
 * 
 * 负责论文资源导航、WebView 状态管理
 */
@HiltViewModel
class PaperViewModel @Inject constructor(
    private val getPaperResourcesUseCase: GetPaperResourcesUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PaperUiState())
    val uiState: StateFlow<PaperUiState> = _uiState.asStateFlow()
    
    init {
        Timber.d("PaperViewModel initialized")
        loadPaperResources()
    }
    
    /**
     * 加载论文资源列表
     */
    private fun loadPaperResources() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            getPaperResourcesUseCase()
                .catch { e ->
                    Timber.e(e, "Failed to load paper resources")
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "加载失败: ${e.message}"
                        ) 
                    }
                }
                .collect { resources ->
                    Timber.d("Loaded ${resources.size} paper resources")
                    
                    // 默认选中第一个叶子节点（非分组节点）
                    val firstLeaf = resources.firstOrNull { it.type.isLeaf }
                    
                    // 获取所有分组ID，默认全部展开
                    val allGroupIds = resources
                        .filter { !it.type.isLeaf }
                        .map { it.id }
                        .toSet()
                    
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            paperResources = resources,
                            selectedResource = firstLeaf,
                            expandedGroups = allGroupIds  // 默认展开所有分组
                        )
                    }
                }
        }
    }
    
    /**
     * 选择论文资源
     */
    fun selectResource(resource: PaperResource) {
        Timber.d("Selected resource: ${resource.title}")
        _uiState.update { 
            it.copy(
                selectedResource = resource,
                isDrawerOpen = false  // 移动端选中后自动关闭抽屉
            ) 
        }
    }
    
    /**
     * 切换分组展开状态
     */
    fun toggleGroup(groupId: String) {
        _uiState.update {
            val newExpandedGroups = if (groupId in it.expandedGroups) {
                it.expandedGroups - groupId
            } else {
                it.expandedGroups + groupId
            }
            it.copy(expandedGroups = newExpandedGroups)
        }
    }
    
    /**
     * 更新 WebView 加载进度
     */
    fun updateWebViewProgress(progress: Int) {
        _uiState.update { 
            it.copy(
                webViewProgress = progress,
                isWebViewLoading = progress < 100
            ) 
        }
    }
    
    /**
     * 设置 WebView 错误
     */
    fun setWebViewError(error: String?) {
        _uiState.update { 
            it.copy(
                webViewError = error,
                isWebViewLoading = false
            ) 
        }
    }
    
    /**
     * 切换抽屉状态（移动端）
     */
    fun toggleDrawer() {
        _uiState.update { 
            it.copy(isDrawerOpen = !it.isDrawerOpen) 
        }
    }
    
    /**
     * 关闭抽屉
     */
    fun closeDrawer() {
        _uiState.update { 
            it.copy(isDrawerOpen = false) 
        }
    }
    
    /**
     * 刷新数据
     */
    fun refresh() {
        loadPaperResources()
    }
}

