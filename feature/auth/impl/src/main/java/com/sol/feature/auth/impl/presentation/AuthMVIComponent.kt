package com.sol.feature.auth.impl.presentation

data class AuthScreenUiState(
    val importText: String = "",
    val mnemonic: List<String>? = null,
    val error: AuthError? = null,
)

sealed interface AuthError {
    data object InvalidMnemonic : AuthError
    data class Plain(val text: String) : AuthError
}

sealed class AuthIntent {
    data class ChangeImportText(val value: String) : AuthIntent()
    data object CreateWallet : AuthIntent()
    data object ImportWallet : AuthIntent()
    data object ConfirmMnemonicSaved : AuthIntent()
    data object ClearError : AuthIntent()
}
