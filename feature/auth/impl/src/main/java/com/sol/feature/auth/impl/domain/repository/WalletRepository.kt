package com.sol.feature.auth.impl.domain.repository

import com.sol.feature.auth.impl.domain.model.ImportWalletResult

interface WalletRepository {
    /** Main-safe. Создаёт кошелёк и возвращает слова мнемоники. */
    suspend fun createWallet(): Result<List<String>>

    /** Main-safe. */
    suspend fun importWallet(words: List<String>): ImportWalletResult
}
