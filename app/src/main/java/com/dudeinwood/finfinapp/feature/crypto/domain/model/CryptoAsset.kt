package com.dudeinwood.finfinapp.feature.crypto.domain.model

data class CryptoAsset(
    val exchange: String,
    val description: String,
    val displaySymbol: String,
    val symbol: String,
)

