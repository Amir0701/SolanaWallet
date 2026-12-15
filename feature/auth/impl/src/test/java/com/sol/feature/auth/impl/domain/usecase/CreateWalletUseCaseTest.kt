package com.sol.feature.auth.impl.domain.usecase

import com.sol.feature.auth.impl.domain.model.CreateWalletResult
import com.sol.feature.auth.impl.domain.repository.WalletRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CreateWalletUseCaseTest {

    private val repository: WalletRepository = mockk()
    private val createWallet = CreateWalletUseCase(repository)

    @Test
    fun `success returns generated mnemonic`() = runTest {
        val mnemonic = listOf("alpha", "beta", "gamma")
        coEvery { repository.createWallet() } returns Result.success(mnemonic)

        assertEquals(CreateWalletResult.Success(mnemonic), createWallet())
    }

    @Test
    fun `failure returns Failed with exception message`() = runTest {
        coEvery { repository.createWallet() } returns Result.failure(RuntimeException("keystore error"))

        assertEquals(CreateWalletResult.Failed("keystore error"), createWallet())
    }

    @Test
    fun `failure with null message uses class name`() = runTest {
        coEvery { repository.createWallet() } returns Result.failure(RuntimeException())

        assertEquals(CreateWalletResult.Failed("RuntimeException"), createWallet())
    }
}
