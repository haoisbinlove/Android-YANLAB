package com.yanlab.app.presentation.study.paper

import com.yanlab.app.domain.study.model.PaperResource
import com.yanlab.app.domain.study.model.ResourceType
import com.yanlab.app.domain.study.usecase.GetPaperResourcesUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * PaperViewModel 单元测试
 * 
 * 测试要点：
 * - 初始化加载资源
 * - 选择资源
 * - 切换分组展开状态
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PaperViewModelTest {
    
    private lateinit var getPaperResourcesUseCase: GetPaperResourcesUseCase
    private lateinit var viewModel: PaperViewModel
    
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getPaperResourcesUseCase = mockk()
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `初始化时加载论文资源`() = runTest {
        // Given
        val mockResources = listOf(
            PaperResource("1", "Google Scholar", "https://scholar.google.com", ResourceType.LINK, null),
            PaperResource("2", "分类", "", ResourceType.GROUP, null)
        )
        coEvery { getPaperResourcesUseCase() } returns flowOf(mockResources)
        
        // When
        viewModel = PaperViewModel(getPaperResourcesUseCase)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertFalse(uiState.isLoading)
        assertEquals(2, uiState.paperResources.size)
        assertEquals("Google Scholar", uiState.selectedResource?.title)
    }
    
    @Test
    fun `选择资源更新UI状态`() = runTest {
        // Given
        val mockResources = listOf(
            PaperResource("1", "Google Scholar", "https://scholar.google.com", ResourceType.LINK, null),
            PaperResource("2", "arXiv", "https://arxiv.org", ResourceType.LINK, null)
        )
        coEvery { getPaperResourcesUseCase() } returns flowOf(mockResources)
        viewModel = PaperViewModel(getPaperResourcesUseCase)
        advanceUntilIdle()
        
        val arXiv = mockResources[1]
        
        // When
        viewModel.selectResource(arXiv)
        
        // Then
        val uiState = viewModel.uiState.value
        assertEquals("arXiv", uiState.selectedResource?.title)
    }
    
    @Test
    fun `切换分组展开状态`() = runTest {
        // Given
        val mockResources = listOf(
            PaperResource("1", "Google Scholar", "https://scholar.google.com", ResourceType.LINK, null),
            PaperResource("group1", "分类", "", ResourceType.GROUP, null)
        )
        coEvery { getPaperResourcesUseCase() } returns flowOf(mockResources)
        viewModel = PaperViewModel(getPaperResourcesUseCase)
        advanceUntilIdle()
        
        // Then - 初始化后，分组默认已展开
        assertTrue(viewModel.uiState.value.expandedGroups.contains("group1"))
        
        // When - 切换，收起分组
        viewModel.toggleGroup("group1")
        
        // Then - 分组不应该在展开列表中
        assertFalse(viewModel.uiState.value.expandedGroups.contains("group1"))
        
        // When - 再次切换，重新展开
        viewModel.toggleGroup("group1")
        
        // Then - 分组应该回到展开列表中
        assertTrue(viewModel.uiState.value.expandedGroups.contains("group1"))
    }
}

