package com.yanlab.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yanlab.app.domain.planning.usecase.AutoMarkMissedPlansUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * 未完成计划自动标记Worker
 * 
 * 职责：
 * - 每日00:01自动执行
 * - 将昨日未完成的计划标记为MISSED
 * - 使用WorkManager的PeriodicWorkRequest实现定时任务
 * 
 * 执行逻辑：
 * 1. 调用AutoMarkMissedPlansUseCase
 * 2. 查询昨日状态为NOT_STARTED或IN_PROGRESS的计划
 * 3. 将这些计划的状态更新为MISSED
 * 4. 记录执行结果到日志
 */
@HiltWorker
class MissedPlanWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val autoMarkMissedPlansUseCase: AutoMarkMissedPlansUseCase
) : CoroutineWorker(appContext, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            Timber.d("MissedPlanWorker: Starting to mark missed plans")
            
            // 调用UseCase标记未完成计划
            val result = autoMarkMissedPlansUseCase()
            
            result.fold(
                onSuccess = { markedCount ->
                    Timber.i("MissedPlanWorker: Successfully marked $markedCount plans as MISSED")
                    
                    // 返回成功，并携带标记数量
                    Result.success(
                        androidx.work.workDataOf(
                            KEY_MARKED_COUNT to markedCount
                        )
                    )
                },
                onFailure = { error ->
                    Timber.e(error, "MissedPlanWorker: Failed to mark missed plans")
                    
                    // 返回重试（最多重试3次）
                    if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                        Result.retry()
                    } else {
                        Result.failure(
                            androidx.work.workDataOf(
                                KEY_ERROR_MESSAGE to (error.message ?: "Unknown error")
                            )
                        )
                    }
                }
            )
        } catch (e: Exception) {
            Timber.e(e, "MissedPlanWorker: Unexpected error occurred")
            
            // 发生异常时重试
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                Result.retry()
            } else {
                Result.failure(
                    androidx.work.workDataOf(
                        KEY_ERROR_MESSAGE to (e.message ?: "Unexpected error")
                    )
                )
            }
        }
    }
    
    companion object {
        // Worker的唯一标识
        const val WORKER_NAME = "MissedPlanWorker"
        const val WORKER_TAG = "missed_plan_worker"
        
        // WorkData的Key
        const val KEY_MARKED_COUNT = "marked_count"
        const val KEY_ERROR_MESSAGE = "error_message"
        
        // 最大重试次数
        private const val MAX_RETRY_ATTEMPTS = 3
    }
}







