package com.dudeinwood.finfinapp.feature.crypto.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface FinnhubCryptoApi {
    @GET("crypto/exchange")
    suspend fun getExchanges(): List<String>

    @GET("crypto/symbol")
    suspend fun getSymbols(
        @Query("exchange") exchange: String,
    ): List<CryptoSymbolResponse>

    @GET("crypto/candle")
    suspend fun getCandles(
        @Query("symbol") symbol: String,
        @Query("resolution") resolution: String,
        @Query("from") from: Long,
        @Query("to") to: Long,
    ): CryptoCandleResponse
}
