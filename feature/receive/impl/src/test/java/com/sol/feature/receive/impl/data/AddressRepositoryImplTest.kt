package com.sol.feature.receive.impl.data

import app.cash.turbine.test
import com.sol.core.wallet.WalletSession
import com.sol.core.wallet.WalletSessionManager
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AddressRepositoryImplTest {

    private val publicKey = "PubKey1111111111111111111111111111111111111"

    private val session = MutableStateFlow(WalletSession())
    private val sessionManager: WalletSessionManager = mockk<WalletSessionManager>().also {
        every { it.session } returns session
    }
    private val repository = AddressRepositoryImpl(sessionManager)

    @Test
    fun `observePublicKey returns key from session`() = runTest {
        session.value = WalletSession(hasWallet = true, publicKey = publicKey)

        assertEquals(publicKey, repository.observePublicKey().first())
    }

    @Test
    fun `observePublicKey returns empty string when session has no key`() = runTest {
        session.value = WalletSession(hasWallet = false, publicKey = null)

        assertEquals("", repository.observePublicKey().first())
    }

    @Test
    fun `observePublicKey emits updates from the session`() = runTest {
        repository.observePublicKey().test {
            assertEquals("", awaitItem())
            session.value = WalletSession(hasWallet = true, publicKey = publicKey)
            assertEquals(publicKey, awaitItem())
        }
    }

    @Test
    fun `observePublicKey does not re-emit when only network changes`() = runTest {
        session.value = WalletSession(hasWallet = true, publicKey = publicKey, useDevnet = true)

        repository.observePublicKey().test {
            assertEquals(publicKey, awaitItem())
            session.value = session.value.copy(useDevnet = false)
            expectNoEvents()
        }
    }
}
