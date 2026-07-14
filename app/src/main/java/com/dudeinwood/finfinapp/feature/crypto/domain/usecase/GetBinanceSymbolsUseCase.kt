package com.dudeinwood.finfinapp.feature.crypto.domain.usecase

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoRepository

class GetBinanceSymbolsUseCase(
    private val repository: CryptoRepository,
) {
    suspend operator fun invoke(forceRefresh: Boolean = false): Result<List<CryptoAsset>> =
        repository.getAssets(
            exchange = BINANCE_EXCHANGE,
            forceRefresh = forceRefresh,
        ).map { assets ->
            assets.prioritizeLiquidPairs().take(MAX_SYMBOLS)
        }

    private fun List<CryptoAsset>.prioritizeLiquidPairs(): List<CryptoAsset> {
        val byDisplaySymbol = associateBy { it.displaySymbol.uppercase() }
        val preferred = PREFERRED_DISPLAY_SYMBOLS.mapNotNull(byDisplaySymbol::get)
        val preferredSymbols = preferred.mapTo(mutableSetOf()) { it.symbol }
        val usdtPairs = filter { asset ->
            asset.displaySymbol.endsWith("/USDT", ignoreCase = true) &&
                asset.symbol !in preferredSymbols
        }.sortedBy { it.displaySymbol }
        val remaining = filter { it.symbol !in preferredSymbols }
            .filterNot { asset -> asset.displaySymbol.endsWith("/USDT", ignoreCase = true) }

        return preferred + usdtPairs + remaining
    }

    private companion object {
        const val BINANCE_EXCHANGE = "binance"
        const val MAX_SYMBOLS = 20
        val PREFERRED_DISPLAY_SYMBOLS = listOf(
            "BTC/USDT",
            "ETH/USDT",
            "BNB/USDT",
            "SOL/USDT",
            "XRP/USDT",
            "ADA/USDT",
            "DOGE/USDT",
            "TRX/USDT",
            "LINK/USDT",
            "AVAX/USDT",
            "LTC/USDT",
            "BCH/USDT",
            "DOT/USDT",
            "UNI/USDT",
            "AAVE/USDT",
            "ETC/USDT",
            "ATOM/USDT",
            "NEAR/USDT",
            "OP/USDT",
            "ARB/USDT",
        )
    }
}
