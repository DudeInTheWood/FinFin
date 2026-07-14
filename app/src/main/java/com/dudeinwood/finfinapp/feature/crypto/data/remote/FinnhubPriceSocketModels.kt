package com.dudeinwood.finfinapp.feature.crypto.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FinnhubPriceSocketMessage(
    @SerialName("data") val data: List<FinnhubTradeResponse> = emptyList(),
    @SerialName("type") val type: String = "",
)

@Serializable
data class FinnhubTradeResponse(
    @SerialName("p") val price: Double,
    @SerialName("s") val symbol: String,
    @SerialName("t") val timestampMillis: Long,
    @SerialName("v") val volume: Double? = null,
)

@Serializable
data class FinnhubSubscriptionMessage(
    @SerialName("type") val type: String,
    @SerialName("symbol") val symbol: String,
)
