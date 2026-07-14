package com.dudeinwood.finfinapp.feature.crypto.domain.model

data class CryptoPrice(
    val symbol: String,
    val price: Double,
    val volume: Double?,
    val timestampMillis: Long,
)
