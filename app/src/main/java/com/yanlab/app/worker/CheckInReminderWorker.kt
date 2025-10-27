package com.yanlab.app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yanlab.app.R
import com.yanlab.app.domain.study.repository.ExamRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * 打卡提醒 Worker
 * 
 * 每天晚上 20:00 检查是否打卡，未打卡则发送通知
 */
@HiltWorker
class CheckInReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val examRepository: ExamRepository
) : CoroutineWorker(context, params) {
    
    companion object {
        const val WORKER_TAG = "check_in_reminder"
        const val NOTIFICATION_CHANNEL_ID = "check_in_channel"
        const val NOTIFICATION_ID = 1001
    }
    
    override suspend fun doWork(): Result {
        return try {
            Timber.d("CheckInReminderWorker: Checking if user has checked in today")
            
            // 检查今天是否已打卡
            val hasCheckedIn = examRepository.hasCheckedInToday()
            
            if (!hasCheckedIn) {
                Timber.d("CheckInReminderWorker: User has not checked in, sending notification")
                sendCheckInReminder()
            } else {
                Timber.d("CheckInReminderWorker: User has already checked in today")
            }
            
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "CheckInReminderWorker: Failed to check check-in status")
            Result.failure()
        }
    }
    
    /**
     * 发送打卡提醒通知
     */
    private fun sendCheckInReminder() {
        val context = applicationContext
        
        // 检查通知权限（Android 13+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Timber.w("CheckInReminderWorker: POST_NOTIFICATIONS permission not granted")
                return
            }
        }
        
        // 创建通知渠道（Android 8.0+）
        createNotificationChannel(context)
        
        // 创建通知点击 Intent（TODO: 实际应该跳转到刷题页面）
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        intent?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            // TODO: 添加 DeepLink 参数，跳转到考公模块
            // putExtra("destination", "study/exam")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // 构建通知
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)  // TODO: 替换为实际图标
            .setContentTitle("今日还未打卡")
            .setContentText("坚持每日刷题，保持学习连续性 🔥")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("坚持每日刷题，保持学习连续性 🔥\n点击开始今日刷题")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        // 发送通知
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        
        Timber.d("CheckInReminderWorker: Notification sent")
    }
    
    /**
     * 创建通知渠道
     */
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "打卡提醒"
            val descriptionText = "每日打卡提醒通知"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

