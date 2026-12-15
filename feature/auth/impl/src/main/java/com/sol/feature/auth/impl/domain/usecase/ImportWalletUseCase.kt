package com.sol.feature.auth.impl.domain.usecase

import com.sol.feature.auth.impl.domain.model.ImportWalletResult
import com.sol.feature.auth.impl.domain.repository.WalletRepository
import javax.inject.Inject

class ImportWalletUseCase @Inject constructor(
    private val repository: WalletRepository,
) {
    suspend operator fun invoke(text: String): ImportWalletResult {
        val words = text.trim().split(WHITESPACE).filter { it.isNotEmpty() }
        return repository.importWallet(words)
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}
