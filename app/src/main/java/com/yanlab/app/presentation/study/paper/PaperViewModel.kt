package com.yanlab.app.presentation.study.paper

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * 论文我超爱 ViewModel（目录模式）。
 *
 * 负责维护筛选条件与可见学科，高性能部分交给 Compose 端计算。
 */
@HiltViewModel
class PaperViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PaperUiState())
    val uiState: StateFlow<PaperUiState> = _uiState.asStateFlow()

    /** 切换国际/中文目录。 */
    fun onCatalogSelected(catalogType: JournalCatalogType) {
        _uiState.update { state ->
            if (state.selectedCatalog == catalogType) {
                val defaultId = JournalCatalogData.defaultDisciplineId(catalogType)
                state.copy(activeDisciplineId = defaultId)
            } else {
                val defaultId = JournalCatalogData.defaultDisciplineId(catalogType)
                state.copy(
                    selectedCatalog = catalogType,
                    activeDisciplineId = defaultId,
                    searchQuery = ""
                )
            }
        }
    }

    /** 主动选择学科（来自 Chip 点击或空态回退）。 */
    fun onDisciplineSelected(id: String?) {
        _uiState.update { it.copy(activeDisciplineId = id) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSelection() {
        _uiState.update { it.copy(activeDisciplineId = null) }
    }
}
