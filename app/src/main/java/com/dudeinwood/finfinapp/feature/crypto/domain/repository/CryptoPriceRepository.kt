package com.dudeinwood.finfinapp.feature.crypto.domain.repository

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice
import kotlinx.coroutines.flow.Flow

interface CryptoPriceRepository {
    fun observePrices(symbols: Set<String>): Flow<Map<String, CryptoPrice>>
}
