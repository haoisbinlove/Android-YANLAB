package com.yanlab.app.presentation.planning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.focus.FocusTimerController
import com.yanlab.app.domain.focus.model.FocusTimerEvent
import com.yanlab.app.domain.planning.model.*
import com.yanlab.app.domain.planning.repository.PlanningRepository
import com.yanlab.app.domain.planning.usecase.*
import com.yanlab.app.presentation.planning.PlanStatusUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * 规划模块ViewModel
 * 
 * 职责：
 * - 聚合多个数据流（计划、进度、统计）
 * - 处理用户操作（创建、启动、完成计划）
 * - 管理UI状态和事件
 * - 格式化数据供UI展示
 */
@HiltViewModel
class PlanningViewModel @Inject constructor(
    private val getTodayPlanningUseCase: GetTodayPlanningUseCase,
    private val getPlanningStatsUseCase: GetPlanningStatsUseCase,
    private val createPlanUseCase: CreatePlanUseCase,
    private val startPlanFocusUseCase: StartPlanFocusUseCase,
    private val completePlanUseCase: CompletePlanUseCase,
    private val autoMarkMissedPlansUseCase: AutoMarkMissedPlansUseCase,
    private val planningRepository: PlanningRepository,
    private val focusTimerController: FocusTimerController
) : ViewModel() {
    
    // UI状态
    private val _uiState = MutableStateFlow(PlanningUiState())
    val uiState: StateFlow<PlanningUiState> = _uiState.asStateFlow()
    
    // 单次事件
    private val _uiEvents = MutableSharedFlow<PlanningUiEvent>()
    val uiEvents: SharedFlow<PlanningUiEvent> = _uiEvents.asSharedFlow()
    
    // 月度汇总展开状态
    private val expandedDates = MutableStateFlow<Set<LocalDate>>(emptySet())

    // 记录已完成的计划，避免重复提示
    private val completedPlanIds = mutableSetOf<String>()

    private var currentTimerContext: TimerContext? = null
    private val syncPlanFocusMutex = Mutex()
     
    init {
            observeData()
            autoMarkMissedPlans()
        observeFocusTimerEvents()
        restoreFocusTimerStateIfNeeded()
    }
    
    /**
     * 监听番茄钟事件
     */
    private fun observeFocusTimerEvents() {
            viewModelScope.launch {
            focusTimerController.events.collect { event ->
                when (event) {
                    is FocusTimerEvent.Started -> {
                        Timber.d("Focus timer started: planId=${event.planId}")
                        val planId = event.planId ?: ""
                        val totalSeconds = event.durationMinutes * 60
                        val planTitle = getCurrentPlanTitle(event.planId)
                        val startProgress = planningRepository
                            .getProgress(planId, LocalDate.now())
                            ?.actualFocusMinutes ?: 0
                        _uiState.update {
                            it.copy(
                                focusTimerState = FocusTimerState.Running(
                                    planId = planId,
                                    planTitle = planTitle,
                                    remainingSeconds = totalSeconds,
                                    totalSeconds = totalSeconds
                                )
                            )
                        }
                        currentTimerContext = TimerContext(
                            planId = planId,
                            planTitle = planTitle,
                            totalSeconds = totalSeconds,
                            sessionStartMinutes = startProgress
                        )
                    }
                    
                    is FocusTimerEvent.Tick -> {
                        // 更新剩余时间
                        val currentState = _uiState.value.focusTimerState
                        if (currentState is FocusTimerState.Running) {
                            _uiState.update {
                                it.copy(
                                    focusTimerState = currentState.copy(
                                        remainingSeconds = event.remainingSeconds
                                    )
                                )
                            }
                        }
                        event.planId?.let { planId ->
                            val elapsedMinutes = event.elapsedSeconds / 60
                            if (elapsedMinutes > 0 && event.elapsedSeconds % 60 == 0) {
                                syncPlanFocus(planId, elapsedMinutes)
                            }
                        }
                    }
                    
                    is FocusTimerEvent.Paused -> {
                        Timber.d("Focus timer paused: planId=${event.planId}")
                        val context = currentTimerContext ?: buildTimerContext(
                            event.planId,
                            event.remainingSeconds
                        )
                        currentTimerContext = context
                        _uiState.update {
                            it.copy(
                                focusTimerState = FocusTimerState.Paused(
                                    planId = context.planId,
                                    planTitle = context.planTitle,
                                    remainingSeconds = event.remainingSeconds,
                                    totalSeconds = context.totalSeconds
                                )
                            )
                        }
                    }
                    
                    is FocusTimerEvent.Resumed -> {
                        Timber.d("Focus timer resumed: planId=${event.planId}")
                        val context = currentTimerContext ?: buildTimerContext(
                            event.planId,
                            event.remainingSeconds
                        )
                        currentTimerContext = context
                        _uiState.update {
                            it.copy(
                                focusTimerState = FocusTimerState.Running(
                                    planId = context.planId,
                                    planTitle = context.planTitle,
                                    remainingSeconds = event.remainingSeconds,
                                    totalSeconds = context.totalSeconds
                                )
                            )
                        }
                    }
                    
                    is FocusTimerEvent.Completed -> {
                        Timber.d("Focus timer completed: planId=${event.planId}, actualMinutes=${event.actualMinutes}")
                        // 调用完成计划的UseCase
                        event.planId?.let { planId ->
                            syncPlanFocus(planId, event.actualMinutes)
                        }
                        
                        // 更新UI状态为完成
                        _uiState.update {
                            it.copy(
                                focusTimerState = FocusTimerState.Completed(
                                    planId = event.planId ?: "",
                                    planTitle = getCurrentPlanTitle(event.planId),
                                    actualMinutes = event.actualMinutes
                                ),
                                snackbarMessage = "🎉 专注完成！已累计${event.actualMinutes}分钟"
                            )
                        }
                        
                        // 3秒后重置为空闲状态
                        kotlinx.coroutines.delay(3000)
                        _uiState.update { it.copy(focusTimerState = FocusTimerState.Idle) }
                    }
                    
                    is FocusTimerEvent.Cancelled -> {
                        Timber.d("Focus timer cancelled: planId=${event.planId}, actualMinutes=${event.actualMinutes}")
                        // 如果有实际时长，也更新进度
                        if (event.actualMinutes > 0) {
                            event.planId?.let { planId ->
                                syncPlanFocus(planId, event.actualMinutes)
                            }
                        }
                        
                        // 重置为空闲状态
                _uiState.update {
                    it.copy(
                                focusTimerState = FocusTimerState.Idle,
                                snackbarMessage = if (event.actualMinutes > 0) {
                                    "专注已停止，已累计${event.actualMinutes}分钟"
                                } else {
                                    "专注已取消"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    
    /**
     * 处理专注完成
     */
    private fun syncPlanFocus(planId: String, elapsedMinutes: Int) {
        if (elapsedMinutes <= 0) return
        viewModelScope.launch {
            syncPlanFocusMutex.withLock {
                val today = LocalDate.now()
                val progress = planningRepository.getProgress(planId, today)
                val currentTotal = progress?.actualFocusMinutes ?: 0

                val existingContext = currentTimerContext?.takeIf { it.planId == planId }
                val lastSyncedElapsed = existingContext?.lastSyncedElapsedMinutes ?: 0
                if (elapsedMinutes <= lastSyncedElapsed) return@withLock

                val sessionStart = existingContext?.sessionStartMinutes
                    ?: (currentTotal - elapsedMinutes).coerceAtLeast(0)

                if (existingContext == null) {
                    currentTimerContext = buildTimerContext(planId, remainingSeconds = 0).copy(
                        sessionStartMinutes = sessionStart,
                        lastSyncedElapsedMinutes = lastSyncedElapsed
                    )
                } else if (existingContext.sessionStartMinutes == 0 && sessionStart > 0) {
                    currentTimerContext = existingContext.copy(sessionStartMinutes = sessionStart)
                }

                val targetTotal = (sessionStart + elapsedMinutes).coerceAtLeast(currentTotal)
                val delta = targetTotal - currentTotal
                if (delta <= 0) {
                    currentTimerContext = currentTimerContext?.takeIf { it.planId == planId }
                        ?.copy(lastSyncedElapsedMinutes = elapsedMinutes)
                    return@withLock
                }

                completePlanUseCase(planId, delta, today).fold(
                    onSuccess = { isCompleted ->
                        Timber.d("Plan progress updated: target=$targetTotal, delta=$delta, isCompleted=$isCompleted")
                        currentTimerContext = currentTimerContext?.takeIf { it.planId == planId }
                            ?.copy(lastSyncedElapsedMinutes = elapsedMinutes)
                        if (isCompleted && completedPlanIds.add(planId)) {
                            _uiState.update {
                                it.copy(snackbarMessage = "🎉 计划已完成！")
                            }
                        }
                    },
                    onFailure = { error ->
                        Timber.e(error, "Failed to update plan progress")
                        _uiState.update {
                            it.copy(errorMessage = "更新进度失败: ${error.message}")
                        }
                    }
                )
            }
        }
    }
    
    /**
     * 获取当前计划标题
     */
    private fun getCurrentPlanTitle(planId: String?): String {
        if (planId == null) return "独立专注"
        return _uiState.value.todayPlans.find { it.id == planId }?.title ?: "专注时段"
    }
    
    /**
     * 观察并聚合所有数据流
     */
    private fun observeData() {
        viewModelScope.launch {
            try {
            val activePlanIdFlow = uiState
                .map { state ->
                    when (val timerState = state.focusTimerState) {
                        is FocusTimerState.Running -> timerState.planId
                        is FocusTimerState.Paused -> timerState.planId
                        else -> null
                    }
                }
                .distinctUntilChanged()

            // 合并所有数据流
            combine(
                getTodayPlanningUseCase(),
                planningRepository.observeTodayProgress(),
                getPlanningStatsUseCase.getTodayStats(),
                getPlanningStatsUseCase.getWeeklyStats(),
                getPlanningStatsUseCase.getMonthlySummary(),
                expandedDates,
                activePlanIdFlow
            ) { flows: Array<Any?> ->
                @Suppress("UNCHECKED_CAST")
                val plans = flows[0] as List<PlanItem>
                @Suppress("UNCHECKED_CAST")
                val progress = flows[1] as List<PlanProgress>
                @Suppress("UNCHECKED_CAST")
                val todayStats = flows[2] as TodayStats
                @Suppress("UNCHECKED_CAST")
                val weeklyStats = flows[3] as WeeklyStats
                @Suppress("UNCHECKED_CAST")
                val monthlySummary = flows[4] as List<DayStats>
                @Suppress("UNCHECKED_CAST")
                val expanded = flows[5] as Set<LocalDate>
                val activePlanId = flows[6] as String?
                
                // 转换今日计划
                val todayPlansUi = plans.map { plan ->
                    val prog = progress.find { it.planId == plan.id }
                    val actualMinutes = prog?.actualFocusMinutes ?: 0
                    val targetMinutes = plan.targetFocusMinutes
                    val status = when {
                        targetMinutes > 0 && actualMinutes >= targetMinutes -> PlanStatusUi.COMPLETED
                        actualMinutes > 0 -> PlanStatusUi.MISSED
                        else -> PlanStatusUi.NOT_STARTED
                    }
                    TodayPlanUiModel(
                        id = plan.id,
                        title = plan.title,
                        targetMinutes = targetMinutes,
                        actualMinutes = actualMinutes,
                        status = status,
                        note = plan.note,
                        completionRate = if (targetMinutes > 0) {
                            (actualMinutes.toFloat() / targetMinutes * 100)
                                .coerceIn(0f, 100f)
                        } else 0f,
                        isRunning = activePlanId != null && activePlanId == plan.id
                    )
                }
                
                // 转换今日统计
                val focusBreakdown = todayStats.planDetails
                    .filter { it.actualMinutes > 0 }
                    .map { FocusBreakdownItem(label = it.title, minutes = it.actualMinutes) }

                val todayStatsUi = TodayStatsUiModel(
                    totalPlans = todayStats.totalPlans,
                    completedPlans = todayStats.completedPlans,
                    totalFocusMinutes = todayStats.totalFocusMinutes,
                    averageCompletionRate = todayStats.averageCompletionRate,
                    completionRateText = "${todayStats.averageCompletionRate.toInt()}%",
                    totalTimeText = formatMinutes(todayStats.totalFocusMinutes),
                    focusBreakdown = focusBreakdown
                )
                
                // 转换本周统计
                val weeklyStatsUi = WeeklyStatsUiModel(
                    weekRange = "${formatDate(weeklyStats.startDate)} - ${formatDate(weeklyStats.endDate)}",
                    totalFocusMinutes = weeklyStats.totalFocusMinutes,
                    totalCompleted = weeklyStats.totalCompleted,
                    totalPlans = weeklyStats.totalPlans,
                    completionRate = weeklyStats.completionRate,
                    dailyData = weeklyStats.dailyData.map { toDayStatsUi(it) },
                    chartData = weeklyStats.dailyData.mapIndexed { index, day ->
                        ChartPoint(
                            x = index.toFloat(),
                            y = day.focusMinutes.toFloat(),
                            label = formatDateShort(day.date)
                        )
                    }
                )
                
                // 转换月度汇总
                val monthlyUi = monthlySummary.map { day ->
                    toDayStatsUi(day).copy(isExpanded = expanded.contains(day.date))
                }
                
                // 更新状态
                _uiState.value.copy(
                    todayPlans = todayPlansUi,
                    todaySummary = todayStatsUi,
                    weeklySummary = weeklyStatsUi,
                    monthlySummary = monthlyUi,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
            } catch (e: Exception) {
                Timber.e(e, "Failed to observe data")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "数据加载失败: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * 处理用户操作
     */
    /**
     * 当界面/VM被重建时，从FocusTimerController恢复专注计时状态（避免暂停后跳转回来计时器消失）。
     */
    private fun restoreFocusTimerStateIfNeeded() {
        viewModelScope.launch {
            val timerState = focusTimerController.getCurrentState()
            if (!timerState.isRunning || timerState.totalSeconds <= 0 || timerState.remainingSeconds <= 0) return@launch

            val planId = timerState.planId
            val planTitle = if (planId != null) {
                planningRepository.getPlanById(planId)?.title ?: getCurrentPlanTitle(planId)
            } else {
                getCurrentPlanTitle(null)
            }
            val resolvedPlanId = planId ?: ""

            val elapsedMinutes = (timerState.elapsedSeconds / 60).coerceAtLeast(0)
            val sessionStartMinutes = if (planId != null) {
                val currentTotal = planningRepository
                    .getProgress(resolvedPlanId, LocalDate.now())
                    ?.actualFocusMinutes ?: 0
                (currentTotal - elapsedMinutes).coerceAtLeast(0)
            } else {
                0
            }

            currentTimerContext = TimerContext(
                planId = resolvedPlanId,
                planTitle = planTitle,
                totalSeconds = timerState.totalSeconds,
                sessionStartMinutes = sessionStartMinutes,
                lastSyncedElapsedMinutes = elapsedMinutes
            )

            val restoredState = if (timerState.isPaused) {
                FocusTimerState.Paused(
                    planId = resolvedPlanId,
                    planTitle = planTitle,
                    remainingSeconds = timerState.remainingSeconds,
                    totalSeconds = timerState.totalSeconds
                )
            } else {
                FocusTimerState.Running(
                    planId = resolvedPlanId,
                    planTitle = planTitle,
                    remainingSeconds = timerState.remainingSeconds,
                    totalSeconds = timerState.totalSeconds
                )
            }

            _uiState.update { it.copy(focusTimerState = restoredState) }
        }
    }

    fun onIntent(intent: PlanningIntent) {
        when (intent) {
            is PlanningIntent.CreatePlan -> createPlan(intent.title, intent.targetMinutes, intent.note)
            is PlanningIntent.UpdatePlan -> updatePlan(intent.planId, intent.title, intent.targetMinutes, intent.note)
            is PlanningIntent.DeletePlan -> deletePlan(intent.planId)
            is PlanningIntent.StartPlanClick -> onPlanClicked(intent.planId)
            is PlanningIntent.ConfirmStartPlan -> startPlan(intent.planId)
            PlanningIntent.CancelStartPlan -> _uiState.update { it.copy(showStartConfirmDialog = false, selectedPlanId = null) }
            is PlanningIntent.MarkPlanCompleted -> markCompleted(intent.planId)
            is PlanningIntent.MarkPlanMissed -> markMissed(intent.planId)
            is PlanningIntent.ToggleDayExpansion -> toggleDayExpansion(intent.date)
            PlanningIntent.PauseFocusTimer -> pauseFocusTimer()
            PlanningIntent.ResumeFocusTimer -> resumeFocusTimer()
            PlanningIntent.StopFocusTimer -> stopFocusTimer()
            is PlanningIntent.OnFocusTimerTick -> updateTimerState(intent.remainingSeconds)
            is PlanningIntent.OnFocusTimerComplete -> onFocusComplete(intent.planId, intent.actualMinutes)
            PlanningIntent.ShowAddPlanDialog -> _uiState.update { it.copy(isAddingPlan = true) }
            PlanningIntent.HideAddPlanDialog -> _uiState.update { it.copy(isAddingPlan = false) }
            PlanningIntent.ClearError -> _uiState.update { it.copy(errorMessage = null) }
            PlanningIntent.ClearSnackbar -> _uiState.update { it.copy(snackbarMessage = null) }
        }
    }
    
    // ========== 私有处理方法 ==========
    
    /**
     * 创建新计划
     */
    private fun createPlan(title: String, targetMinutes: Int, note: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            createPlanUseCase(title, targetMinutes, note = note).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAddingPlan = false,
                            snackbarMessage = "计划创建成功"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "创建失败"
                        )
                    }
                }
            )
        }
    }
    
    /**
     * 更新计划
     */
    private fun updatePlan(planId: String, title: String, targetMinutes: Int, note: String?) {
        viewModelScope.launch {
            val plan = planningRepository.getPlanById(planId) ?: return@launch
            planningRepository.updatePlan(
                plan.copy(title = title, targetFocusMinutes = targetMinutes, note = note)
            ).fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "计划已更新") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }
    
    /**
     * 删除计划
     */
    private fun deletePlan(planId: String) {
        viewModelScope.launch {
            planningRepository.deletePlan(planId).fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "计划已删除") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }
    
    /**
     * 计划被点击（显示启动确认对话框）
     */
    private fun onPlanClicked(planId: String) {
        _uiState.update {
            it.copy(
                selectedPlanId = planId,
                showStartConfirmDialog = true
            )
        }
    }
    
    /**
     * 启动计划专注
     */
    private fun startPlan(planId: String) {
        viewModelScope.launch {
            startPlanFocusUseCase(planId).fold(
                onSuccess = { plan ->
                    // 关闭对话框
                    _uiState.update {
                        it.copy(
                            showStartConfirmDialog = false,
                            selectedPlanId = null
                        )
                    }
                    
                    // 启动番茄钟控制器（会自动发送Started事件）
                    focusTimerController.start(
                                planId = plan.id,
                        durationMinutes = plan.targetFocusMinutes,
                        title = plan.title
                    ).fold(
                        onSuccess = { sessionId ->
                            Timber.d("Focus timer started successfully: sessionId=$sessionId")
                        },
                        onFailure = { error ->
                            Timber.e(error, "Failed to start focus timer")
                            _uiState.update {
                                it.copy(errorMessage = "启动番茄钟失败: ${error.message}")
                            }
                        }
                    )
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            showStartConfirmDialog = false,
                            selectedPlanId = null,
                            errorMessage = error.message
                        )
                    }
                }
            )
        }
    }
    
    /**
     * 更新计时器状态
     */
    private fun updateTimerState(remainingSeconds: Int) {
        val currentState = _uiState.value.focusTimerState
        if (currentState is FocusTimerState.Running) {
            _uiState.update {
                it.copy(
                    focusTimerState = currentState.copy(remainingSeconds = remainingSeconds)
                )
            }
        }
    }
    
    /**
     * 专注完成
     */
    private fun onFocusComplete(planId: String, actualMinutes: Int) {
        viewModelScope.launch {
            completePlanUseCase(planId, actualMinutes).fold(
                onSuccess = { isCompleted ->
                    val plan = planningRepository.getPlanById(planId)
                    _uiState.update {
                        it.copy(
                            focusTimerState = FocusTimerState.Completed(
                                planId = planId,
                                planTitle = plan?.title ?: "",
                                actualMinutes = actualMinutes
                            ),
                            snackbarMessage = if (isCompleted) "🎉 计划已完成！" else "专注完成，继续加油！"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            focusTimerState = FocusTimerState.Idle,
                            errorMessage = error.message
                        )
                    }
                }
            )
        }
    }
    
    /**
     * 手动标记计划为已完成
     */
    private fun markCompleted(planId: String) {
        viewModelScope.launch {
            planningRepository.markPlanCompleted(planId, LocalDate.now()).fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "计划已标记完成") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }
    
    /**
     * 手动标记计划为未完成
     */
    private fun markMissed(planId: String) {
        viewModelScope.launch {
            planningRepository.markPlanMissed(planId, LocalDate.now()).fold(
                onSuccess = {
                    _uiState.update { it.copy(snackbarMessage = "计划已标记未完成") }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }
    
    /**
     * 切换日期展开/折叠状态
     */
    private fun toggleDayExpansion(date: LocalDate) {
        expandedDates.update { current ->
            if (current.contains(date)) {
                current - date
            } else {
                current + date
            }
        }
    }
    
    /**
     * 自动标记昨日未完成计划
     */
    private fun autoMarkMissedPlans() {
        viewModelScope.launch {
            autoMarkMissedPlansUseCase()
        }
    }
    
    // ========== 番茄钟控制方法 ==========
    
    /**
     * 暂停番茄钟
     */
    private fun pauseFocusTimer() {
        viewModelScope.launch {
            focusTimerController.pause().fold(
                onSuccess = {
                    Timber.d("Focus timer paused successfully")
                },
                onFailure = { error ->
                    Timber.e(error, "Failed to pause focus timer")
                    _uiState.update {
                        it.copy(errorMessage = "暂停失败: ${error.message}")
                    }
                }
            )
        }
    }
    
    /**
     * 恢复番茄钟
     */
    private fun resumeFocusTimer() {
        viewModelScope.launch {
            focusTimerController.resume().fold(
                onSuccess = {
                    Timber.d("Focus timer resumed successfully")
                },
                onFailure = { error ->
                    Timber.e(error, "Failed to resume focus timer")
                    _uiState.update {
                        it.copy(errorMessage = "恢复失败: ${error.message}")
                    }
                }
            )
        }
    }
    
    /**
     * 停止番茄钟
     */
    private fun stopFocusTimer() {
        viewModelScope.launch {
            val runningPlanId = when (val state = _uiState.value.focusTimerState) {
                is FocusTimerState.Running -> state.planId
                is FocusTimerState.Paused -> state.planId
                else -> currentTimerContext?.planId
            }
            focusTimerController.stop().fold(
                onSuccess = {
                    Timber.d("Focus timer stopped successfully")
                    if (runningPlanId != null) {
                        val finalStatus = markPlanCompletedInternal(runningPlanId)
                        _uiState.update { state ->
                            state.copy(
                                focusTimerState = FocusTimerState.Idle,
                                todayPlans = state.todayPlans.map { plan ->
                                    if (plan.id == runningPlanId) {
                                        plan.copy(
                                            status = finalStatus,
                                            isRunning = false
                                        )
                                    } else {
                                        plan.copy(isRunning = false)
                                    }
                                }
                            )
                        }
                    } else {
                        _uiState.update { it.copy(focusTimerState = FocusTimerState.Idle) }
                    }
                },
                onFailure = { error ->
                    Timber.e(error, "Failed to stop focus timer")
                    _uiState.update {
                        it.copy(errorMessage = "停止失败: ${error.message}")
                    }
                }
            )
        }
    }

    private suspend fun markPlanCompletedInternal(planId: String): PlanStatusUi {
        val plan = planningRepository.getPlanById(planId)
        val progress = plan?.plannedDate?.let { planningRepository.getProgress(planId, it) }
            ?: planningRepository.getProgress(planId, LocalDate.now())
        val progressDate = progress?.date ?: plan?.plannedDate ?: LocalDate.now()
        val targetMinutes = plan?.targetFocusMinutes ?: 0
        val currentMinutes = progress?.actualFocusMinutes ?: 0
        val hasCompleted = targetMinutes == 0 || currentMinutes >= targetMinutes

        return if (hasCompleted) {
            planningRepository.markPlanCompleted(planId, progressDate)
            PlanStatusUi.COMPLETED
        } else {
            if (progress != null) {
                planningRepository.updateProgress(
                    progress.copy(status = PlanDailyStatus.MISSED)
                )
            } else {
                planningRepository.markPlanMissed(planId, progressDate)
            }
            PlanStatusUi.MISSED
        }
    }

    private fun buildTimerContext(
        planId: String?,
        remainingSeconds: Int
    ): TimerContext {
        val current = _uiState.value.focusTimerState
        val totalSeconds = when (current) {
            is FocusTimerState.Running -> current.totalSeconds
            is FocusTimerState.Paused -> current.totalSeconds
            else -> remainingSeconds
        }
        val resolvedPlanId = planId ?: currentTimerContext?.planId ?: ""
        val planTitle = currentTimerContext?.planTitle ?: getCurrentPlanTitle(planId)
        return TimerContext(
            planId = resolvedPlanId,
            planTitle = planTitle,
            totalSeconds = totalSeconds,
            sessionStartMinutes = currentTimerContext?.sessionStartMinutes ?: 0,
            lastSyncedElapsedMinutes = currentTimerContext?.lastSyncedElapsedMinutes ?: 0
        )
    }
    
    // ========== 辅助格式化函数 ==========
    
    /**
     * 转换DayStats为UI Model
     */
    private fun toDayStatsUi(day: DayStats): DayStatsUiModel {
        return DayStatsUiModel(
            date = day.date,
            dateText = formatDate(day.date),
            totalPlans = day.totalPlans,
            completedPlans = day.completedPlans,
            focusMinutes = day.focusMinutes,
            completionRate = day.completionRate
        )
    }
    
    /**
     * 格式化日期（MM月dd日）
     */
    private fun formatDate(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofPattern("MM月dd日"))
    }
    
    /**
     * 格式化日期（短格式：MM/dd）
     */
    private fun formatDateShort(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofPattern("MM/dd"))
    }
    
    /**
     * 格式化分钟数为易读文本
     */
    private fun formatMinutes(minutes: Int): String {
        return when {
            minutes < 60 -> "${minutes}分钟"
            minutes % 60 == 0 -> "${minutes / 60}小时"
            else -> "${minutes / 60}小时${minutes % 60}分"
        }
    }
}


private data class TimerContext(
    val planId: String,
    val planTitle: String,
    val totalSeconds: Int,
    val sessionStartMinutes: Int = 0,
    val lastSyncedElapsedMinutes: Int = 0
)
