package com.sol.feature.auth.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sol.feature.auth.impl.domain.model.CreateWalletResult
import com.sol.feature.auth.impl.domain.model.ImportWalletResult
import com.sol.feature.auth.impl.domain.usecase.CreateWalletUseCase
import com.sol.feature.auth.impl.domain.usecase.ImportWalletUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val createWalletUseCase: CreateWalletUseCase,
    private val importWalletUseCase: ImportWalletUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthScreenUiState())
    val state: StateFlow<AuthScreenUiState> = _state.asStateFlow()

    private val _events = Channel<Unit>(capacity = Channel.BUFFERED)
    val authenticated = _events.receiveAsFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.ChangeImportText -> _state.update { it.copy(importText = intent.value) }
            AuthIntent.CreateWallet -> createWallet()
            AuthIntent.ImportWallet -> importWallet()
            AuthIntent.ConfirmMnemonicSaved -> confirmMnemonicSaved()
            AuthIntent.ClearError -> _state.update { it.copy(error = null) }
        }
    }

    private fun createWallet() {
        viewModelScope.launch {
            when (val result = createWalletUseCase()) {
                is CreateWalletResult.Success ->
                    _state.update { it.copy(mnemonic = result.mnemonic, error = null) }
                is CreateWalletResult.Failed ->
                    _state.update { it.copy(error = AuthError.Plain(result.reason)) }
            }
        }
    }

    private fun confirmMnemonicSaved() {
        _state.update { it.copy(mnemonic = null) }
        _events.trySend(Unit)
    }

    private fun importWallet() {
        val text = _state.value.importText
        viewModelScope.launch {
            when (val result = importWalletUseCase(text)) {
                ImportWalletResult.Success -> {
                    _state.update { it.copy(importText = "", error = null) }
                    _events.trySend(Unit)
                }
                ImportWalletResult.InvalidMnemonic ->
                    _state.update { it.copy(error = AuthError.InvalidMnemonic) }
                is ImportWalletResult.Failed ->
                    _state.update { it.copy(error = AuthError.Plain(result.reason)) }
            }
        }
    }
}
