package com.dudeinwood.finfinapp.feature.crypto.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CryptoCandleResponse(
    @SerialName("c") val closePrices: List<Double> = emptyList(),
    @SerialName("s") val status: String = "",
    @SerialName("t") val timestampsSeconds: List<Long> = emptyList(),
)
