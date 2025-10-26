package com.yanlab.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class YANLABApplication : Application(){

    override fun onCreate() {
        super.onCreate()
        // 初始化 Timber 日志
        if (BuildConfig.DEBUG){
            Timber.plant(Timber.DebugTree())
        }
        Timber.d("YABLAB Application Created!")
    }
}