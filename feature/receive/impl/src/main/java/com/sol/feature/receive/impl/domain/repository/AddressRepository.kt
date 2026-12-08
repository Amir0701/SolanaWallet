package com.sol.feature.receive.impl.domain.repository

import kotlinx.coroutines.flow.Flow

interface AddressRepository {
    /** Адрес кошелька в Base58; пустая строка, если кошелька нет. */
    fun observePublicKey(): Flow<String>
}
