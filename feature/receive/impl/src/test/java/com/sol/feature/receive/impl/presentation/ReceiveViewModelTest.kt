package com.sol.feature.receive.impl.presentation

import app.cash.turbine.test
import com.sol.feature.receive.impl.MainDispatcherRule
import com.sol.feature.receive.impl.domain.usecase.ObservePublicKeyUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ReceiveViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val publicKey = "PubKey1111111111111111111111111111111111111"

    private fun viewModelWith(key: MutableStateFlow<String>): ReceiveViewModel {
        val observePublicKey = mockk<ObservePublicKeyUseCase>()
        every { observePublicKey() } returns key
        return ReceiveViewModel(observePublicKey)
    }

    @Test
    fun `state initial value reflects the use case`() {
        val viewModel = viewModelWith(MutableStateFlow(publicKey))

        assertEquals(publicKey, viewModel.state.value.publicKey)
    }

    @Test
    fun `state has empty publicKey when use case emits empty key`() {
        val viewModel = viewModelWith(MutableStateFlow(""))

        assertEquals("", viewModel.state.value.publicKey)
    }

    @Test
    fun `state emits updates from the use case`() = runBlocking {
        val key = MutableStateFlow("")
        val viewModel = viewModelWith(key)

        viewModel.state.test {
            assertEquals("", awaitItem().publicKey)
            key.value = publicKey
            assertEquals(publicKey, awaitItem().publicKey)
        }
    }
}
