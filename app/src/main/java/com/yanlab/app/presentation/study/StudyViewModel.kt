package com.yanlab.app.presentation.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.study.repository.ExamRepository
import com.yanlab.app.domain.study.repository.LearningRepository
import com.yanlab.app.domain.study.repository.StudyPaperRepository
import com.yanlab.app.domain.study.usecase.GetPaperResourcesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * 学习板块根页面 ViewModel
 * 
 * 负责学习板块数据加载与状态管理
 * 验收目标：确保能从 Repository 成功获取 Mock 数据
 */
@HiltViewModel
class StudyViewModel @Inject constructor(
    private val paperRepository: StudyPaperRepository,
    private val learningRepository: LearningRepository,
    private val examRepository: ExamRepository,
    getPaperResourcesUseCase: GetPaperResourcesUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(StudyUiState())
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()
    
    init {
        Timber.d("StudyViewModel initialized")
        loadAllData()
    }
    
    /**
     * 加载所有学习板块数据
     * 
     * 验收检查点：
     * 1. 论文资源能否正常加载
     * 2. 学习项目能否正常加载
     * 3. 题库数据能否正常加载
     */
    fun loadAllData() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        
        viewModelScope.launch {
            try {
                // 并行加载三个模块的数据
                combine(
                    paperRepository.getPaperResources(),
                    learningRepository.getAllLearningItems(),
                    examRepository.getAllQuestionBanks()
                ) { papers, learning, exams ->
                    Triple(papers, learning, exams)
                }.catch { e ->
                    Timber.e(e, "Failed to load study data")
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "数据加载失败: ${e.message}"
                        ) 
                    }
                }.collect { (papers, learning, exams) ->
                    // 计算统计数据
                    val completedCount = learning.count { it.progress >= 1.0f }
                    val totalQuestions = exams.sumOf { it.totalQuestions }
                    
                    // 获取连续打卡天数
                    val checkInDays = examRepository.getConsecutiveCheckInDays()
                    
                    _uiState.update {
                        StudyUiState(
                            isLoading = false,
                            paperResources = papers,
                            learningItems = learning,
                            questionBanks = exams,
                            totalCourses = learning.size,
                            completedCourses = completedCount,
                            totalQuestions = totalQuestions,
                            consecutiveCheckInDays = checkInDays
                        )
                    }
                    
                    // 验收日志
                    Timber.d("✅ Phase 1 验收成功：")
                    Timber.d("  - 论文资源数量: ${papers.size}")
                    Timber.d("  - 学习项目数量: ${learning.size}")
                    Timber.d("  - 题库数量: ${exams.size}")
                    Timber.d("  - 完成课程: $completedCount / ${learning.size}")
                    Timber.d("  - 总题目数: $totalQuestions")
                    Timber.d("  - 连续打卡: $checkInDays 天")
                }
            } catch (e: Exception) {
                Timber.e(e, "Unexpected error in loadAllData")
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        error = "数据加载失败: ${e.message}"
                    ) 
                }
            }
        }
    }
    
    /**
     * 刷新数据
     */
    fun refresh() {
        loadAllData()
    }
}

