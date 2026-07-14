package com.dudeinwood.finfinapp.feature.crypto.presentation.navigation

import android.net.Uri
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset

object CryptoRoutes {
    const val EXCHANGE_ARG = "exchange"
    const val SYMBOL_ARG = "symbol"
    const val DISPLAY_SYMBOL_ARG = "displaySymbol"
    const val DESCRIPTION_ARG = "description"

    const val SYMBOL_LIST = "crypto_symbols"
    const val SYMBOL_DETAIL =
        "crypto_symbol_detail?" +
            "$EXCHANGE_ARG={$EXCHANGE_ARG}&" +
            "$SYMBOL_ARG={$SYMBOL_ARG}&" +
            "$DISPLAY_SYMBOL_ARG={$DISPLAY_SYMBOL_ARG}&" +
            "$DESCRIPTION_ARG={$DESCRIPTION_ARG}"

    val symbolDetailArguments: List<NamedNavArgument> = listOf(
        navArgument(EXCHANGE_ARG) {
            type = NavType.StringType
            defaultValue = ""
        },
        navArgument(SYMBOL_ARG) {
            type = NavType.StringType
            defaultValue = ""
        },
        navArgument(DISPLAY_SYMBOL_ARG) {
            type = NavType.StringType
            defaultValue = ""
        },
        navArgument(DESCRIPTION_ARG) {
            type = NavType.StringType
            defaultValue = ""
        },
    )

    fun symbolDetail(asset: CryptoAsset): String =
        "crypto_symbol_detail?" +
            "$EXCHANGE_ARG=${asset.exchange.encodeRouteArg()}&" +
            "$SYMBOL_ARG=${asset.symbol.encodeRouteArg()}&" +
            "$DISPLAY_SYMBOL_ARG=${asset.displaySymbol.encodeRouteArg()}&" +
            "$DESCRIPTION_ARG=${asset.description.encodeRouteArg()}"

    fun detailAsset(
        exchange: String?,
        symbol: String?,
        displaySymbol: String?,
        description: String?,
    ): CryptoAsset = CryptoAsset(
        exchange = exchange.orEmpty().decodeRouteArg(),
        symbol = symbol.orEmpty().decodeRouteArg(),
        displaySymbol = displaySymbol.orEmpty().decodeRouteArg(),
        description = description.orEmpty().decodeRouteArg(),
    )

}

private fun String.encodeRouteArg(): String = Uri.encode(this)

private fun String.decodeRouteArg(): String = Uri.decode(this)
