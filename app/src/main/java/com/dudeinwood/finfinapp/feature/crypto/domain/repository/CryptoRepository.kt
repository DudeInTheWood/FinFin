package com.dudeinwood.finfinapp.feature.crypto.domain.repository

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset

interface CryptoRepository {
    suspend fun getExchanges(forceRefresh: Boolean = false): Result<List<String>>

    suspend fun getAssets(
        exchange: String,
        forceRefresh: Boolean = false,
    ): Result<List<CryptoAsset>>
}
