package com.sol.feature.receive.impl.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sol.feature.receive.impl.domain.usecase.ObservePublicKeyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ReceiveViewModel @Inject constructor(
    observePublicKey: ObservePublicKeyUseCase,
) : ViewModel() {

    // Eagerly: сессия — StateFlow в памяти, сбор начинается в конструкторе,
    // и первый кадр уже показывает адрес, а не пустую строку
    val state: StateFlow<ReceiveScreenUiState> = observePublicKey()
        .map(::ReceiveScreenUiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ReceiveScreenUiState(),
        )
}
