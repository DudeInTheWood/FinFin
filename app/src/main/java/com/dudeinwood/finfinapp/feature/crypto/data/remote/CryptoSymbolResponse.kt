package com.dudeinwood.finfinapp.feature.crypto.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CryptoSymbolResponse(
    @SerialName("description") val description: String = "",
    @SerialName("displaySymbol") val displaySymbol: String = "",
    @SerialName("symbol") val symbol: String = "",
)
