package com.sol.feature.receive.impl.di

import com.sol.feature.receive.impl.data.AddressRepositoryImpl
import com.sol.feature.receive.impl.domain.repository.AddressRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class ReceiveModule {
    @Binds
    abstract fun bindAddressRepository(impl: AddressRepositoryImpl): AddressRepository
}
