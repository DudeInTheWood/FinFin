package com.dudeinwood.finfinapp.feature.crypto.data.price

import com.dudeinwood.finfinapp.feature.crypto.data.remote.FinnhubCryptoApi
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoPriceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DefaultCryptoPriceRepository(
    private val priceSocketDataSource: FinnhubPriceSocketDataSource,
    private val api: FinnhubCryptoApi,
    private val ioDispatcher: CoroutineDispatcher,
    private val currentTimeSeconds: () -> Long = { System.currentTimeMillis() / 1_000 },
) : CryptoPriceRepository {
    override fun observePrices(symbols: Set<String>): Flow<Map<String, CryptoPrice>> = flow {
        val requestedSymbols = symbols.filterTo(mutableSetOf()) { it.isNotBlank() }
        val initialPrices = fetchInitialPrices(requestedSymbols)
        if (initialPrices.isNotEmpty()) {
            emit(initialPrices)
        }

        emitAll(
            priceSocketDataSource.observePrices(requestedSymbols)
                .map { socketPrices -> initialPrices + socketPrices },
        )
    }

    private suspend fun fetchInitialPrices(symbols: Set<String>): Map<String, CryptoPrice> =
        withContext(ioDispatcher) {
            val to = currentTimeSeconds()
            val from = to - INITIAL_LOOKBACK_SECONDS

            symbols.mapNotNull { symbol ->
                runCatching {
                    val candles = api.getCandles(
                        symbol = symbol,
                        resolution = ONE_MINUTE_RESOLUTION,
                        from = from,
                        to = to,
                    )
                    val closePrice = candles.closePrices.lastOrNull() ?: return@runCatching null
                    val timestampMillis = (candles.timestampsSeconds.lastOrNull() ?: to) * 1_000
                    symbol to CryptoPrice(
                        symbol = symbol,
                        price = closePrice,
                        volume = null,
                        timestampMillis = timestampMillis,
                    )
                }.getOrNull()
            }.toMap()
        }

    private companion object {
        const val ONE_MINUTE_RESOLUTION = "1"
        const val INITIAL_LOOKBACK_SECONDS = 60L * 60L
    }
}
