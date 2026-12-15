package com.sol.feature.auth.impl.domain.model

sealed interface CreateWalletResult {
    data class Success(val mnemonic: List<String>) : CreateWalletResult
    data class Failed(val reason: String) : CreateWalletResult
}
