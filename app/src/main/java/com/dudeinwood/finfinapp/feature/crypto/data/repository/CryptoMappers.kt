package com.dudeinwood.finfinapp.feature.crypto.data.repository

import com.dudeinwood.finfinapp.feature.crypto.data.local.CryptoAssetEntity
import com.dudeinwood.finfinapp.feature.crypto.data.remote.CryptoSymbolResponse
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset

fun CryptoSymbolResponse.toEntity(exchange: String): CryptoAssetEntity = CryptoAssetEntity(
    exchange = exchange,
    symbol = symbol,
    displaySymbol = displaySymbol,
    description = description,
)

fun CryptoAssetEntity.toDomain(): CryptoAsset = CryptoAsset(
    exchange = exchange,
    symbol = symbol,
    displaySymbol = displaySymbol,
    description = description,
)
