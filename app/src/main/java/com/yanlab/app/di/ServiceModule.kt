package com.yanlab.app.di

import com.yanlab.app.service.DataManager
import com.yanlab.app.service.DefaultDataManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ServiceModule {

    @Binds
    @Singleton
    abstract fun bindDataManager(
        impl: DefaultDataManager
    ): DataManager
}
