package com.sol.feature.auth.impl.data

import com.sol.core.wallet.ImportResult
import com.sol.core.wallet.WalletSessionManager
import com.sol.feature.auth.impl.domain.model.ImportWalletResult
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WalletRepositoryImplTest {

    private val sessionManager: WalletSessionManager = mockk()
    private val repository = WalletRepositoryImpl(sessionManager)

    @Test
    fun `createWallet delegates to session and returns mnemonic`() = runTest {
        val mnemonic = listOf("alpha", "beta")
        every { sessionManager.createWallet() } returns mnemonic

        assertEquals(Result.success(mnemonic), repository.createWallet())
        verify(exactly = 1) { sessionManager.createWallet() }
    }

    @Test
    fun `createWallet wraps session exception into failure`() = runTest {
        val error = RuntimeException("keystore error")
        every { sessionManager.createWallet() } throws error

        assertEquals(error, repository.createWallet().exceptionOrNull())
    }

    @Test
    fun `importWallet maps Success`() = runTest {
        every { sessionManager.importWallet(listOf("w1", "w2")) } returns ImportResult.Success

        assertEquals(ImportWalletResult.Success, repository.importWallet(listOf("w1", "w2")))
        verify(exactly = 1) { sessionManager.importWallet(listOf("w1", "w2")) }
    }

    @Test
    fun `importWallet maps InvalidMnemonic`() = runTest {
        every { sessionManager.importWallet(any()) } returns ImportResult.InvalidMnemonic

        assertEquals(ImportWalletResult.InvalidMnemonic, repository.importWallet(listOf("bad")))
    }

    @Test
    fun `importWallet maps Error to Failed with message`() = runTest {
        every { sessionManager.importWallet(any()) } returns ImportResult.Error("disk full")

        assertEquals(ImportWalletResult.Failed("disk full"), repository.importWallet(listOf("w1")))
    }
}
