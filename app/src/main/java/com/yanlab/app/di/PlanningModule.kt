package com.yanlab.app.di

import com.yanlab.app.data.planning.dao.PlanDao
import com.yanlab.app.data.planning.dao.PlanProgressDao
import com.yanlab.app.data.planning.mapper.PlanningMapper
import com.yanlab.app.data.planning.repository.PlanningRepositoryImpl
import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.domain.planning.repository.PlanningRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 规划模块依赖注入配置
 * 
 * 提供：
 * - Mapper
 * - Repository 实现
 */
@Module
@InstallIn(SingletonComponent::class)
object PlanningModule {
    
    @Provides
    @Singleton
    fun providePlanningMapper(): PlanningMapper {
        return PlanningMapper()
    }
    
    @Provides
    @Singleton
    fun providePlanningRepository(
        planDao: PlanDao,
        progressDao: PlanProgressDao,
        mapper: PlanningMapper,
        preferencesManager: PreferencesManager
    ): PlanningRepository {
        return PlanningRepositoryImpl(planDao, progressDao, mapper, preferencesManager)
    }
}


