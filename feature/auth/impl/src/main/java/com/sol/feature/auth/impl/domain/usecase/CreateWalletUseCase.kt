package com.sol.feature.auth.impl.domain.usecase

import com.sol.feature.auth.impl.domain.model.CreateWalletResult
import com.sol.feature.auth.impl.domain.repository.WalletRepository
import javax.inject.Inject

class CreateWalletUseCase @Inject constructor(
    private val repository: WalletRepository,
) {
    suspend operator fun invoke(): CreateWalletResult =
        repository.createWallet().fold(
            onSuccess = { CreateWalletResult.Success(it) },
            onFailure = { CreateWalletResult.Failed(it.message ?: it.javaClass.simpleName) },
        )
}
