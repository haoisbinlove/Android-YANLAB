package com.yanlab.app.di

import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.study.dao.StudyCheckInDao
import com.yanlab.app.data.study.dao.StudyExamDao
import com.yanlab.app.data.study.dao.StudyLearningDao
import com.yanlab.app.data.study.dao.StudyPaperDao
import com.yanlab.app.data.study.datasource.AssetDataSource
import com.yanlab.app.data.study.repository.ExamRepositoryImpl
import com.yanlab.app.data.study.repository.LearningRepositoryImpl
import com.yanlab.app.data.study.repository.StudyPaperRepositoryImpl
import com.yanlab.app.domain.study.repository.ExamRepository
import com.yanlab.app.domain.study.repository.LearningRepository
import com.yanlab.app.domain.study.repository.StudyPaperRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 学习板块依赖注入模块
 * 
 * 统一管理学习板块（论文/技术/考公）的所有依赖
 * 遵循 Hilt Module 优化建议，避免重复模块声明
 */
@Module
@InstallIn(SingletonComponent::class)
object StudyModule {
    
    // ========== DAO 提供 ==========
    
    @Provides
    @Singleton
    fun provideStudyPaperDao(database: YANLABDatabase): StudyPaperDao {
        return database.studyPaperDao()
    }
    
    @Provides
    @Singleton
    fun provideStudyLearningDao(database: YANLABDatabase): StudyLearningDao {
        return database.studyLearningDao()
    }
    
    @Provides
    @Singleton
    fun provideStudyExamDao(database: YANLABDatabase): StudyExamDao {
        return database.studyExamDao()
    }
    
    @Provides
    @Singleton
    fun provideStudyCheckInDao(database: YANLABDatabase): StudyCheckInDao {
        return database.studyCheckInDao()
    }
    
    // ========== Repository 提供 ==========
    
    @Provides
    @Singleton
    fun provideStudyPaperRepository(
        paperDao: StudyPaperDao,
        assetDataSource: AssetDataSource
    ): StudyPaperRepository {
        return StudyPaperRepositoryImpl(paperDao, assetDataSource)
    }
    
    @Provides
    @Singleton
    fun provideLearningRepository(
        learningDao: StudyLearningDao,
        assetDataSource: AssetDataSource
    ): LearningRepository {
        return LearningRepositoryImpl(learningDao, assetDataSource)
    }
    
    @Provides
    @Singleton
    fun provideExamRepository(
        examDao: StudyExamDao,
        checkInDao: StudyCheckInDao,
        assetDataSource: AssetDataSource
    ): ExamRepository {
        return ExamRepositoryImpl(examDao, checkInDao, assetDataSource)
    }
}

