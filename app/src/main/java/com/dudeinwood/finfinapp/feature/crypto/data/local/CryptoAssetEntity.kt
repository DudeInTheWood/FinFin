package com.dudeinwood.finfinapp.feature.crypto.data.local

import kotlinx.serialization.Serializable

@Serializable
data class CryptoAssetEntity(
    val exchange: String,
    val symbol: String,
    val displaySymbol: String,
    val description: String,
)
