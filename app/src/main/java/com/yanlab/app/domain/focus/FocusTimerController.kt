package com.yanlab.app.domain.focus

import com.yanlab.app.domain.focus.model.FocusTimerEvent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import timber.log.Timber
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 番茄钟控制器
 * 
 * 职责：
 * - 管理番茄钟倒计时逻辑
 * - 支持启动、暂停、恢复、停止操作
 * - 通过SharedFlow发送事件通知外部模块
 * - 单例模式确保全局只有一个计时器实例
 * 
 * 特性：
 * - 支持关联计划ID（planId）
 * - 支持后台计时（使用协程）
 * - 每秒发送Tick事件
 * - 自动保存专注记录到数据库
 */
@Singleton
class FocusTimerController @Inject constructor(
    private val focusRepository: FocusTimerRepository
) {
    
    // 事件流（对外暴露）
    private val _events = MutableSharedFlow<FocusTimerEvent>(
        replay = 0,
        extraBufferCapacity = 10
    )
    val events: SharedFlow<FocusTimerEvent> = _events.asSharedFlow()
    
    // 计时器协程作用域
    private val timerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    
    // 当前计时任务
    private var timerJob: Job? = null
    
    // 当前状态
    private var currentPlanId: String? = null
    private var currentSessionId: String? = null
    private var totalSeconds: Int = 0
    private var remainingSeconds: Int = 0
    private var elapsedSeconds: Int = 0
    private var isPaused: Boolean = false
    private var startTime: Long = 0L
    private var pauseStartTime: Long = 0L
    private var totalPausedDuration: Long = 0L
    
    /**
     * 启动番茄钟
     * 
     * @param planId 关联的计划ID（可为空，表示不关联计划的独立专注）
     * @param durationMinutes 目标专注时长（分钟）
     * @param title 专注标题（可选）
     * @return 成功返回sessionId，失败返回null
     */
    suspend fun start(
        planId: String? = null,
        durationMinutes: Int,
        title: String = "专注时段"
    ): Result<String> {
        return try {
            // 如果已有运行中的计时器，先停止
            if (timerJob?.isActive == true) {
                stop()
            }
            
            // 初始化状态
            currentPlanId = planId
            totalSeconds = durationMinutes * 60
            remainingSeconds = totalSeconds
            elapsedSeconds = 0
            isPaused = false
            startTime = System.currentTimeMillis()
            totalPausedDuration = 0L
            
            // 创建专注记录
            val sessionId = focusRepository.createFocusSession(
                planId = planId,
                title = title,
                durationMinutes = durationMinutes
            )
            currentSessionId = sessionId
            
            Timber.d("FocusTimer started: sessionId=$sessionId, planId=$planId, duration=${durationMinutes}min")
            
            // 发送启动事件
            _events.emit(
                FocusTimerEvent.Started(
                    sessionId = sessionId,
                    planId = planId,
                    durationMinutes = durationMinutes,
                    startTime = Instant.ofEpochMilli(startTime)
                )
            )
            
            // 启动计时器协程
            timerJob = timerScope.launch {
                startTicking()
            }
            
            Result.success(sessionId)
        } catch (e: Exception) {
            Timber.e(e, "Failed to start focus timer")
            Result.failure(e)
        }
    }
    
    /**
     * 暂停番茄钟
     */
    suspend fun pause(): Result<Unit> {
        return try {
            if (!isPaused && timerJob?.isActive == true) {
                isPaused = true
                pauseStartTime = System.currentTimeMillis()
                
                Timber.d("FocusTimer paused: remainingSeconds=$remainingSeconds")
                
                // 发送暂停事件
                _events.emit(FocusTimerEvent.Paused(currentPlanId, remainingSeconds))
                
                Result.success(Unit)
            } else {
                Result.failure(Exception("计时器未运行或已暂停"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to pause focus timer")
            Result.failure(e)
        }
    }
    
    /**
     * 恢复番茄钟
     */
    suspend fun resume(): Result<Unit> {
        return try {
            if (isPaused && timerJob?.isActive == true) {
                // 累计暂停时长
                val pauseDuration = System.currentTimeMillis() - pauseStartTime
                totalPausedDuration += pauseDuration
                
                isPaused = false
                
                Timber.d("FocusTimer resumed: pauseDuration=${pauseDuration}ms")
                
                // 发送恢复事件
                _events.emit(
                    FocusTimerEvent.Resumed(
                        planId = currentPlanId,
                        remainingSeconds = remainingSeconds
                    )
                )
                
                Result.success(Unit)
            } else {
                Result.failure(Exception("计时器未暂停"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to resume focus timer")
            Result.failure(e)
        }
    }
    
    /**
     * 停止番茄钟（提前结束）
     */
    suspend fun stop(): Result<Unit> {
        return try {
            if (timerJob?.isActive == true) {
                timerJob?.cancel()
                timerJob = null
                
                val actualMinutes = (elapsedSeconds / 60).coerceAtLeast(1)
                
                Timber.d("FocusTimer stopped: actualMinutes=$actualMinutes")
                
                // 更新数据库记录
                val endTime = System.currentTimeMillis()
                currentSessionId?.let { sessionId ->
                    focusRepository.updateFocusSession(
                        sessionId = sessionId,
                        endTime = endTime,
                        actualDuration = elapsedSeconds.toLong(),
                        isCompleted = false
                    )
                }
                
                // 发送取消事件
                _events.emit(
                    FocusTimerEvent.Cancelled(
                        planId = currentPlanId,
                        actualMinutes = actualMinutes,
                        endTime = Instant.ofEpochMilli(endTime)
                    )
                )
                
                // 重置状态
                reset()
                
                Result.success(Unit)
            } else {
                Result.failure(Exception("计时器未运行"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to stop focus timer")
            Result.failure(e)
        }
    }
    
    /**
     * 计时器Tick逻辑（每秒执行一次）
     */
    private suspend fun startTicking() {
        try {
            while (remainingSeconds > 0 && timerJob?.isActive == true) {
                delay(1000L) // 每秒更新一次
                
                if (!isPaused) {
                    remainingSeconds--
                    elapsedSeconds++
                    
                    // 发送Tick事件
                    _events.emit(
                        FocusTimerEvent.Tick(
                            planId = currentPlanId,
                            remainingSeconds = remainingSeconds,
                            elapsedSeconds = elapsedSeconds
                        )
                    )
                }
            }
            
            // 倒计时完成
            if (remainingSeconds <= 0) {
                onTimerCompleted()
            }
        } catch (e: CancellationException) {
            Timber.d("FocusTimer ticking cancelled")
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error in focus timer ticking")
        }
    }
    
    /**
     * 计时器完成处理
     */
    private suspend fun onTimerCompleted() {
        val actualMinutes = totalSeconds / 60
        
        Timber.d("FocusTimer completed: actualMinutes=$actualMinutes")
        
        // 更新数据库记录
        val endTime = System.currentTimeMillis()
        currentSessionId?.let { sessionId ->
            focusRepository.updateFocusSession(
                sessionId = sessionId,
                endTime = endTime,
                actualDuration = totalSeconds.toLong(),
                isCompleted = true
            )
        }
        
        // 发送完成事件
        _events.emit(
            FocusTimerEvent.Completed(
                planId = currentPlanId,
                actualMinutes = actualMinutes,
                endTime = Instant.ofEpochMilli(endTime)
            )
        )
        
        // 重置状态
        reset()
    }
    
    /**
     * 重置状态
     */
    private fun reset() {
        currentPlanId = null
        currentSessionId = null
        totalSeconds = 0
        remainingSeconds = 0
        elapsedSeconds = 0
        isPaused = false
        startTime = 0L
        pauseStartTime = 0L
        totalPausedDuration = 0L
    }
    
    /**
     * 获取当前状态
     */
    fun getCurrentState(): TimerState {
        return TimerState(
            isRunning = timerJob?.isActive == true,
            isPaused = isPaused,
            planId = currentPlanId,
            remainingSeconds = remainingSeconds,
            elapsedSeconds = elapsedSeconds,
            totalSeconds = totalSeconds
        )
    }
    
    /**
     * 清理资源
     */
    fun cleanup() {
        timerJob?.cancel()
        timerScope.cancel()
    }
}

/**
 * 计时器状态数据类
 */
data class TimerState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val planId: String? = null,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val totalSeconds: Int = 0
)

