package com.sol.feature.receive.impl.presentation

// Интентов и сообщений нет: у ViewModel нет действий, копирование — UI-эффект в ReceiveScreen
data class ReceiveScreenUiState(
    val publicKey: String = "",
)
