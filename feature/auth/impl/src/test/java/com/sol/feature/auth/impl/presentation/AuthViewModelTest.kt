package com.sol.feature.auth.impl.presentation

import app.cash.turbine.test
import com.sol.feature.auth.impl.MainDispatcherRule
import com.sol.feature.auth.impl.domain.model.CreateWalletResult
import com.sol.feature.auth.impl.domain.model.ImportWalletResult
import com.sol.feature.auth.impl.domain.usecase.CreateWalletUseCase
import com.sol.feature.auth.impl.domain.usecase.ImportWalletUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val createWallet: CreateWalletUseCase = mockk()
    private val importWallet: ImportWalletUseCase = mockk()
    private val viewModel = AuthViewModel(createWallet, importWallet)

    @Test
    fun `ChangeImportText updates state`() {
        viewModel.onIntent(AuthIntent.ChangeImportText("word1 word2"))
        assertEquals("word1 word2", viewModel.state.value.importText)
    }

    @Test
    fun `ClearError resets error`() = runTest {
        coEvery { importWallet(any()) } returns ImportWalletResult.InvalidMnemonic
        viewModel.onIntent(AuthIntent.ChangeImportText("bad"))
        viewModel.onIntent(AuthIntent.ImportWallet)
        assertEquals(AuthError.InvalidMnemonic, viewModel.state.value.error)

        viewModel.onIntent(AuthIntent.ClearError)

        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `CreateWallet success exposes generated mnemonic`() = runTest {
        val mnemonic = listOf("alpha", "beta", "gamma")
        coEvery { createWallet() } returns CreateWalletResult.Success(mnemonic)

        viewModel.onIntent(AuthIntent.CreateWallet)

        assertEquals(mnemonic, viewModel.state.value.mnemonic)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `CreateWallet failure surfaces Plain error with reason`() = runTest {
        coEvery { createWallet() } returns CreateWalletResult.Failed("keystore error")

        viewModel.onIntent(AuthIntent.CreateWallet)

        assertEquals(AuthError.Plain("keystore error"), viewModel.state.value.error)
        assertNull(viewModel.state.value.mnemonic)
    }

    @Test
    fun `ConfirmMnemonicSaved clears mnemonic and authenticates`() = runTest {
        coEvery { createWallet() } returns CreateWalletResult.Success(listOf("alpha", "beta"))
        viewModel.onIntent(AuthIntent.CreateWallet)

        viewModel.authenticated.test {
            viewModel.onIntent(AuthIntent.ConfirmMnemonicSaved)
            assertEquals(Unit, awaitItem())
        }
        assertNull(viewModel.state.value.mnemonic)
    }

    @Test
    fun `ImportWallet passes raw text to use case`() = runTest {
        coEvery { importWallet(any()) } returns ImportWalletResult.Success
        viewModel.onIntent(AuthIntent.ChangeImportText("  word1   word2  word3 "))

        viewModel.onIntent(AuthIntent.ImportWallet)

        coVerify(exactly = 1) { importWallet("  word1   word2  word3 ") }
    }

    @Test
    fun `ImportWallet success clears text and authenticates`() = runTest {
        coEvery { importWallet(any()) } returns ImportWalletResult.Success
        viewModel.onIntent(AuthIntent.ChangeImportText("word1 word2 word3"))

        viewModel.authenticated.test {
            viewModel.onIntent(AuthIntent.ImportWallet)
            assertEquals(Unit, awaitItem())
        }
        assertEquals("", viewModel.state.value.importText)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `ImportWallet invalid mnemonic sets InvalidMnemonic error`() = runTest {
        coEvery { importWallet(any()) } returns ImportWalletResult.InvalidMnemonic
        viewModel.onIntent(AuthIntent.ChangeImportText("bad words"))

        viewModel.onIntent(AuthIntent.ImportWallet)

        assertEquals(AuthError.InvalidMnemonic, viewModel.state.value.error)
        assertEquals("bad words", viewModel.state.value.importText)
    }

    @Test
    fun `ImportWallet failure sets Plain error`() = runTest {
        coEvery { importWallet(any()) } returns ImportWalletResult.Failed("disk full")
        viewModel.onIntent(AuthIntent.ChangeImportText("some words"))

        viewModel.onIntent(AuthIntent.ImportWallet)

        assertEquals(AuthError.Plain("disk full"), viewModel.state.value.error)
    }
}
