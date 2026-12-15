package com.sol.feature.auth.impl.data

import com.sol.core.wallet.ImportResult
import com.sol.core.wallet.WalletSessionManager
import com.sol.feature.auth.impl.domain.model.ImportWalletResult
import com.sol.feature.auth.impl.domain.repository.WalletRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val sessionManager: WalletSessionManager,
) : WalletRepository {

    // createWallet не suspend, поэтому runCatching здесь не глотает отмену
    override suspend fun createWallet(): Result<List<String>> =
        withContext(Dispatchers.Default) { runCatching { sessionManager.createWallet() } }

    override suspend fun importWallet(words: List<String>): ImportWalletResult =
        withContext(Dispatchers.Default) {
            when (val result = sessionManager.importWallet(words)) {
                ImportResult.Success -> ImportWalletResult.Success
                ImportResult.InvalidMnemonic -> ImportWalletResult.InvalidMnemonic
                is ImportResult.Error -> ImportWalletResult.Failed(result.message)
            }
        }
}
