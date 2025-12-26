package com.yanlab.app.di

import com.yanlab.app.data.focus.FocusTimerRepositoryImpl
import com.yanlab.app.data.local.dao.FocusSessionDao
import com.yanlab.app.domain.focus.FocusTimerController
import com.yanlab.app.domain.focus.FocusTimerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 番茄钟模块依赖注入配置
 * 
 * 提供：
 * - FocusTimerRepository实现
 * - FocusTimerController单例
 */
@Module
@InstallIn(SingletonComponent::class)
object FocusModule {
    
    @Provides
    @Singleton
    fun provideFocusTimerRepository(
        focusSessionDao: FocusSessionDao
    ): FocusTimerRepository {
        return FocusTimerRepositoryImpl(focusSessionDao)
    }
    
    @Provides
    @Singleton
    fun provideFocusTimerController(
        focusRepository: FocusTimerRepository
    ): FocusTimerController {
        return FocusTimerController(focusRepository)
    }
}








