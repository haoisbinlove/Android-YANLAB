package com.yanlab.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

/**
 * YANLAB 应用程序入口类
 * 
 * @HiltAndroidApp: 启用 Hilt 依赖注入
 * Configuration.Provider: 为 WorkManager 提供自定义 HiltWorkerFactory 配置
 */
@HiltAndroidApp
class YANLABApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        
        // 初始化 Timber 日志
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        Timber.d("YANLAB Application Created!")
    }

    /**
     * 提供 WorkManager 配置，使用 Hilt 注入的 WorkerFactory
     * 这样 @HiltWorker 注解的 Worker 才能正常工作
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}

