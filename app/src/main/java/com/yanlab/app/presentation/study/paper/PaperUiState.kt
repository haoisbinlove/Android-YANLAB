package com.yanlab.app.presentation.study.paper

/**
 * 「论文我超爱」界面的 UI 状态。
 *
 * 新版交互以期刊目录为中心，仅需记住当前选中的目录类型、
 * 高亮学科以及搜索关键字即可重建界面。
 */
data class PaperUiState(
    val selectedCatalog: JournalCatalogType = JournalCatalogType.INTERNATIONAL,
    val activeDisciplineId: String? = JournalCatalogData.defaultDisciplineId(JournalCatalogType.INTERNATIONAL),
    val searchQuery: String = ""
)
