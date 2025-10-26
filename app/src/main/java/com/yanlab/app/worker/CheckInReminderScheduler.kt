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
 * 打卡提醒调度器
 * 
 * 负责调度每日 20:00 的打卡提醒
 */
@Singleton
class CheckInReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    /**
     * 启动每日打卡提醒
     * 
     * 设置为每天晚上 20:00 执行
     */
    fun scheduleDaily() {
        // 计算到今天 20:00 的延迟时间
        val currentTime = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        // 如果今天 20:00 已过，设置为明天 20:00
        if (currentTime.after(targetTime)) {
            targetTime.add(Calendar.DAY_OF_YEAR, 1)
        }
        
        val delay = targetTime.timeInMillis - currentTime.timeInMillis
        
        Timber.d("Scheduling check-in reminder with delay: ${delay / 1000}s")
        
        // 创建约束条件
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)  // 不要求电量充足（避免漏发通知）
            .build()
        
        // 创建周期性工作请求（每天执行一次）
        val workRequest = PeriodicWorkRequestBuilder<CheckInReminderWorker>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .addTag(CheckInReminderWorker.WORKER_TAG)
            .build()
        
        // 调度工作（使用 KEEP 策略，避免重复调度）
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            CheckInReminderWorker.WORKER_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
        
        Timber.d("Check-in reminder scheduled successfully")
    }
    
    /**
     * 取消打卡提醒
     */
    fun cancel() {
        WorkManager.getInstance(context)
            .cancelUniqueWork(CheckInReminderWorker.WORKER_TAG)
        Timber.d("Check-in reminder cancelled")
    }
    
    /**
     * 检查是否已调度
     */
    fun isScheduled(): Boolean {
        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosByTag(CheckInReminderWorker.WORKER_TAG)
            .get()
        
        return workInfos.any { !it.state.isFinished }
    }
}

