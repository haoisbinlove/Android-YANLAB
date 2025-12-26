package com.yanlab.app.worker

import android.content.Context
import androidx.work.*
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 未完成计划标记调度器
 * 
 * 职责：
 * - 在应用启动时注册定时任务
 * - 设置每日00:01执行MissedPlanWorker
 * - 使用WorkManager的PeriodicWorkRequest实现
 * 
 * 特性：
 * - 使用KEEP策略避免重复注册
 * - 设置约束条件（电量、网络等）
 * - 支持取消任务
 */
@Singleton
class MissedPlanScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val workManager = WorkManager.getInstance(context)
    
    /**
     * 启动每日自动标记任务
     * 
     * 执行时间：每天00:01
     * 重复间隔：24小时
     */
    fun scheduleDaily() {
        // 计算到今天00:01的延迟时间
        val currentTime = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        // 如果今天00:01已过，设置为明天00:01
        if (currentTime.after(targetTime)) {
            targetTime.add(Calendar.DAY_OF_YEAR, 1)
        }
        
        val initialDelay = targetTime.timeInMillis - currentTime.timeInMillis
        
        Timber.d("MissedPlanScheduler: Scheduling daily task with initial delay: ${initialDelay / 1000}s (${initialDelay / 3600000}h)")
        
        // 创建约束条件
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)  // 不要求电量充足（确保任务执行）
            .setRequiresCharging(false)       // 不要求充电中
            .setRequiresDeviceIdle(false)     // 不要求设备空闲
            .build()
        
        // 创建周期性工作请求（每24小时执行一次）
        val workRequest = PeriodicWorkRequestBuilder<MissedPlanWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .addTag(MissedPlanWorker.WORKER_TAG)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()
        
        // 使用KEEP策略注册任务（避免重复注册）
        workManager.enqueueUniquePeriodicWork(
            MissedPlanWorker.WORKER_NAME,
            ExistingPeriodicWorkPolicy.KEEP,  // 如果已存在则保留现有任务
            workRequest
        )
        
        Timber.i("MissedPlanScheduler: Daily task scheduled successfully")
    }
    
    /**
     * 立即执行一次标记任务（用于测试）
     */
    fun executeNow() {
        Timber.d("MissedPlanScheduler: Executing task immediately")
        
        val workRequest = OneTimeWorkRequestBuilder<MissedPlanWorker>()
            .addTag(MissedPlanWorker.WORKER_TAG)
            .build()
        
        workManager.enqueue(workRequest)
    }
    
    /**
     * 取消定时任务
     */
    fun cancel() {
        Timber.d("MissedPlanScheduler: Cancelling daily task")
        workManager.cancelUniqueWork(MissedPlanWorker.WORKER_NAME)
    }
    
    /**
     * 获取任务状态
     */
    fun getWorkInfo() = workManager.getWorkInfosForUniqueWorkLiveData(MissedPlanWorker.WORKER_NAME)
}







