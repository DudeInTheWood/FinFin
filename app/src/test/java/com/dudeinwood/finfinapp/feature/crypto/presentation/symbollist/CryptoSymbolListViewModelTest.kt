package com.dudeinwood.finfinapp.feature.crypto.presentation.symbollist

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoPriceRepository
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoRepository
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.GetBinanceSymbolsUseCase
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.ObserveCryptoPricesUseCase
import com.dudeinwood.finfinapp.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CryptoSymbolListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads symbols and merges live prices into ui state`() = runTest {
        val assets = listOf(
            CryptoAsset(
                exchange = "binance",
                description = "Binance BTC/USDT",
                displaySymbol = "BTC/USDT",
                symbol = "BINANCE:BTCUSDT",
            ),
            CryptoAsset(
                exchange = "binance",
                description = "Binance ETH/USDT",
                displaySymbol = "ETH/USDT",
                symbol = "BINANCE:ETHUSDT",
            ),
        )
        val cryptoRepository = FakeCryptoRepository(assets)
        val priceRepository = FakeCryptoPriceRepository()

        val viewModel = CryptoSymbolListViewModel(
            getBinanceSymbols = GetBinanceSymbolsUseCase(cryptoRepository),
            observeCryptoPrices = ObserveCryptoPricesUseCase(priceRepository),
        )

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(assets, viewModel.uiState.value.symbols)
        assertEquals(
            setOf("BINANCE:BTCUSDT", "BINANCE:ETHUSDT"),
            priceRepository.requestedSymbols,
        )

        val price = CryptoPrice(
            symbol = "BINANCE:BTCUSDT",
            price = 68240.12,
            volume = 0.5,
            timestampMillis = 1_700_000_000_000,
        )
        priceRepository.emit(mapOf(price.symbol to price))

        assertEquals(price, viewModel.uiState.value.prices["BINANCE:BTCUSDT"])
    }

    @Test
    fun `refresh forces symbol reload`() = runTest {
        val cryptoRepository = FakeCryptoRepository(emptyList())
        val priceRepository = FakeCryptoPriceRepository()
        val viewModel = CryptoSymbolListViewModel(
            getBinanceSymbols = GetBinanceSymbolsUseCase(cryptoRepository),
            observeCryptoPrices = ObserveCryptoPricesUseCase(priceRepository),
        )

        viewModel.refresh()

        assertEquals(listOf(false, true), cryptoRepository.forceRefreshRequests)
    }
}

private class FakeCryptoRepository(
    private val assets: List<CryptoAsset>,
) : CryptoRepository {
    val forceRefreshRequests = mutableListOf<Boolean>()

    override suspend fun getExchanges(forceRefresh: Boolean): Result<List<String>> =
        Result.success(emptyList())

    override suspend fun getAssets(
        exchange: String,
        forceRefresh: Boolean,
    ): Result<List<CryptoAsset>> {
        forceRefreshRequests += forceRefresh
        return Result.success(assets)
    }
}

private class FakeCryptoPriceRepository : CryptoPriceRepository {
    private val priceFlow = MutableSharedFlow<Map<String, CryptoPrice>>(replay = 1)
    var requestedSymbols: Set<String>? = null
        private set

    override fun observePrices(symbols: Set<String>): Flow<Map<String, CryptoPrice>> {
        requestedSymbols = symbols
        return priceFlow
    }

    suspend fun emit(prices: Map<String, CryptoPrice>) {
        priceFlow.emit(prices)
    }
}
