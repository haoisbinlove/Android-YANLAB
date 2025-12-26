package com.yanlab.app.di

import com.yanlab.app.data.entertainment.EntertainmentRepositoryImpl
import com.yanlab.app.domain.entertainment.EntertainmentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EntertainmentModule {

    @Binds
    @Singleton
    abstract fun bindEntertainmentRepository(
        impl: EntertainmentRepositoryImpl
    ): EntertainmentRepository
}
