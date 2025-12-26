package com.yanlab.app.presentation.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.planning.repository.PlanningRepository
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
    private val planningRepository: PlanningRepository,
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
                    examRepository.getAllQuestionBanks(),
                    planningRepository.observeTodayPlans(),
                    planningRepository.observeTodayProgress()
                ) { papers, learning, exams, todayPlans, todayProgress ->
                    TodayCombinedData(
                        papers = papers,
                        learning = learning,
                        exams = exams,
                        todayPlans = todayPlans,
                        todayProgress = todayProgress
                    )
                }.catch { e ->
                    Timber.e(e, "Failed to load study data")
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "数据加载失败: ${e.message}"
                        ) 
                    }
                }.collect { combined ->
                    // 计算统计数据
                    val completedCount = combined.learning.count { it.progress >= 1.0f }
                    val totalQuestions = combined.exams.sumOf { it.totalQuestions }
                    
                    // 获取连续打卡天数
                    val checkInDays = examRepository.getConsecutiveCheckInDays()

                    val todayPlanIds = combined.todayPlans.map { it.id }.toSet()
                    val progressForTodayPlans = combined.todayProgress.filter { it.planId in todayPlanIds }

                    val todayTotalPlans = combined.todayPlans.size
                    val todayCompletedPlans = progressForTodayPlans.count {
                        it.status == com.yanlab.app.domain.planning.model.PlanDailyStatus.COMPLETED
                    }
                    val todayFocusedMinutes = progressForTodayPlans.sumOf { it.actualFocusMinutes }
                    val todayTargetMinutes = combined.todayPlans.sumOf { it.targetFocusMinutes }
                    
                    _uiState.update {
                        StudyUiState(
                            isLoading = false,
                            paperResources = combined.papers,
                            learningItems = combined.learning,
                            questionBanks = combined.exams,
                            totalCourses = combined.learning.size,
                            completedCourses = completedCount,
                            totalQuestions = totalQuestions,
                            consecutiveCheckInDays = checkInDays,
                            todayTotalPlans = todayTotalPlans,
                            todayCompletedPlans = todayCompletedPlans,
                            todayFocusedMinutes = todayFocusedMinutes,
                            todayTargetMinutes = todayTargetMinutes
                        )
                    }
                    
                    // 验收日志
                    Timber.d("✅ Phase 1 验收成功：")
                    Timber.d("  - 论文资源数量: ${combined.papers.size}")
                    Timber.d("  - 学习项目数量: ${combined.learning.size}")
                    Timber.d("  - 题库数量: ${combined.exams.size}")
                    Timber.d("  - 完成课程: $completedCount / ${combined.learning.size}")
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

private data class TodayCombinedData(
    val papers: List<com.yanlab.app.domain.study.model.PaperResource>,
    val learning: List<com.yanlab.app.domain.study.model.LearningItem>,
    val exams: List<com.yanlab.app.domain.study.model.QuestionBank>,
    val todayPlans: List<com.yanlab.app.domain.planning.model.PlanItem>,
    val todayProgress: List<com.yanlab.app.domain.planning.model.PlanProgress>
)
