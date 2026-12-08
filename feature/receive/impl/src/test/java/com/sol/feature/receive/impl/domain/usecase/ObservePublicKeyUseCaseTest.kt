package com.sol.feature.receive.impl.domain.usecase

import com.sol.feature.receive.impl.domain.repository.AddressRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObservePublicKeyUseCaseTest {

    private val repository: AddressRepository = mockk()
    private val observePublicKey = ObservePublicKeyUseCase(repository)

    @Test
    fun `returns public key from repository`() = runTest {
        every { repository.observePublicKey() } returns flowOf("PubKey")

        assertEquals("PubKey", observePublicKey().first())
        verify(exactly = 1) { repository.observePublicKey() }
    }
}
