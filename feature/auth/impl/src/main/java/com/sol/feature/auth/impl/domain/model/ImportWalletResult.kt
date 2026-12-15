package com.sol.feature.auth.impl.domain.model

sealed interface ImportWalletResult {
    data object Success : ImportWalletResult
    data object InvalidMnemonic : ImportWalletResult
    data class Failed(val reason: String) : ImportWalletResult
}
