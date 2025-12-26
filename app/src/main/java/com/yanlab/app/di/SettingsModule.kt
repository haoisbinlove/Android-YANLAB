package com.yanlab.app.di

import com.yanlab.app.data.settings.AccountRepositoryImpl
import com.yanlab.app.data.settings.AuthRepositoryImpl
import com.yanlab.app.domain.settings.repository.AccountRepository
import com.yanlab.app.domain.settings.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsModule {

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        impl: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}
