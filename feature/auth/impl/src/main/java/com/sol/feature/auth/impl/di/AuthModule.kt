package com.sol.feature.auth.impl.di

import com.sol.feature.auth.impl.data.WalletRepositoryImpl
import com.sol.feature.auth.impl.domain.repository.WalletRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class AuthModule {
    @Binds
    abstract fun bindWalletRepository(impl: WalletRepositoryImpl): WalletRepository
}
