package com.sol.feature.auth.impl.domain.usecase

import com.sol.feature.auth.impl.domain.model.ImportWalletResult
import com.sol.feature.auth.impl.domain.repository.WalletRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ImportWalletUseCaseTest {

    private val repository: WalletRepository = mockk()
    private val importWallet = ImportWalletUseCase(repository)

    @Test
    fun `text is trimmed and split on any whitespace`() = runTest {
        coEvery { repository.importWallet(any()) } returns ImportWalletResult.Success

        importWallet("  word1   word2\n\tword3 ")

        coVerify(exactly = 1) { repository.importWallet(listOf("word1", "word2", "word3")) }
    }

    @Test
    fun `blank text is passed as empty word list`() = runTest {
        coEvery { repository.importWallet(any()) } returns ImportWalletResult.InvalidMnemonic

        assertEquals(ImportWalletResult.InvalidMnemonic, importWallet("   "))
        coVerify(exactly = 1) { repository.importWallet(emptyList()) }
    }

    @Test
    fun `repository result is returned as is`() = runTest {
        coEvery { repository.importWallet(any()) } returns ImportWalletResult.Failed("disk full")

        assertEquals(ImportWalletResult.Failed("disk full"), importWallet("word1 word2"))
    }
}
