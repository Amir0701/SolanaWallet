package com.sol.feature.receive.impl.data

import com.sol.core.wallet.WalletSessionManager
import com.sol.feature.receive.impl.domain.repository.AddressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AddressRepositoryImpl @Inject constructor(
    private val sessionManager: WalletSessionManager,
) : AddressRepository {
    override fun observePublicKey(): Flow<String> =
        sessionManager.session.map { it.publicKey.orEmpty() }.distinctUntilChanged()
}
