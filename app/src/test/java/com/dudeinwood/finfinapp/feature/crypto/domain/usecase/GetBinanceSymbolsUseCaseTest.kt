package com.dudeinwood.finfinapp.feature.crypto.domain.usecase

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetBinanceSymbolsUseCaseTest {
    @Test
    fun `returns 20 Binance assets prioritizing liquid USDT pairs`() = runTest {
        val repository = FakeCryptoRepository(
            assets = listOf(
                CryptoAsset(
                    exchange = "binance",
                    description = "Low activity",
                    displaySymbol = "GFT/BUSD",
                    symbol = "BINANCE:GFTBUSD",
                ),
                CryptoAsset(
                    exchange = "binance",
                    description = "Binance ETH/USDT",
                    displaySymbol = "ETH/USDT",
                    symbol = "BINANCE:ETHUSDT",
                ),
                CryptoAsset(
                    exchange = "binance",
                    description = "Binance BTC/USDT",
                    displaySymbol = "BTC/USDT",
                    symbol = "BINANCE:BTCUSDT",
                ),
            ) + (1..23).map { index ->
                CryptoAsset(
                    exchange = "binance",
                    description = "Asset $index",
                    displaySymbol = "ASSET$index/BTC",
                    symbol = "BINANCE:ASSET${index}BTC",
                )
            },
        )
        val useCase = GetBinanceSymbolsUseCase(repository)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals("binance", repository.requestedExchange)
        assertEquals(false, repository.requestedForceRefresh)
        assertEquals(20, result.getOrThrow().size)
        assertEquals("BINANCE:BTCUSDT", result.getOrThrow()[0].symbol)
        assertEquals("BINANCE:ETHUSDT", result.getOrThrow()[1].symbol)
    }

    @Test
    fun `passes force refresh to repository`() = runTest {
        val repository = FakeCryptoRepository(emptyList())
        val useCase = GetBinanceSymbolsUseCase(repository)

        useCase(forceRefresh = true)

        assertEquals(true, repository.requestedForceRefresh)
    }
}

private class FakeCryptoRepository(
    private val assets: List<CryptoAsset>,
) : CryptoRepository {
    var requestedExchange: String? = null
        private set
    var requestedForceRefresh: Boolean? = null
        private set

    override suspend fun getExchanges(forceRefresh: Boolean): Result<List<String>> =
        Result.success(emptyList())

    override suspend fun getAssets(
        exchange: String,
        forceRefresh: Boolean,
    ): Result<List<CryptoAsset>> {
        requestedExchange = exchange
        requestedForceRefresh = forceRefresh
        return Result.success(assets)
    }
}
