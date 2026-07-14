package com.dudeinwood.finfinapp.feature.crypto.domain.usecase

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoPriceRepository
import kotlinx.coroutines.flow.Flow

class ObserveCryptoPricesUseCase(
    private val repository: CryptoPriceRepository,
) {
    operator fun invoke(symbols: Set<String>): Flow<Map<String, CryptoPrice>> =
        repository.observePrices(symbols)
}
