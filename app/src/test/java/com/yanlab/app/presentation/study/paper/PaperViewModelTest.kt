package com.yanlab.app.presentation.study.paper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaperViewModelTest {

    private val viewModel = PaperViewModel()

    @Test
    fun `默认选中国际目录体系结构`() {
        val uiState = viewModel.uiState.value
        assertEquals(JournalCatalogType.INTERNATIONAL, uiState.selectedCatalog)
        assertEquals("arch", uiState.activeDisciplineId)
    }

    @Test
    fun `切换目录会自动选择对应默认项`() {
        viewModel.onSearchQueryChange("AI")
        viewModel.onCatalogSelected(JournalCatalogType.CHINESE)

        val state = viewModel.uiState.value
        assertEquals(JournalCatalogType.CHINESE, state.selectedCatalog)
        assertEquals("", state.searchQuery)
        assertEquals("cn_bdma", state.activeDisciplineId)
    }

    @Test
    fun `重新选择目录时更新学科`() {
        viewModel.onCatalogSelected(JournalCatalogType.CHINESE)
        viewModel.onDisciplineSelected("cn_scis")
        assertEquals("cn_scis", viewModel.uiState.value.activeDisciplineId)

        viewModel.onCatalogSelected(JournalCatalogType.INTERNATIONAL)
        assertEquals("arch", viewModel.uiState.value.activeDisciplineId)
    }
}
