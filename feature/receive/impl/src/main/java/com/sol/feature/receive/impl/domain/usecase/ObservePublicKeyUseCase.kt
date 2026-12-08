package com.sol.feature.receive.impl.domain.usecase

import com.sol.feature.receive.impl.domain.repository.AddressRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePublicKeyUseCase @Inject constructor(
    private val repository: AddressRepository,
) {
    operator fun invoke(): Flow<String> = repository.observePublicKey()
}
