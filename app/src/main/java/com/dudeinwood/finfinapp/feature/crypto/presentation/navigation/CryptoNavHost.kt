package com.dudeinwood.finfinapp.feature.crypto.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dudeinwood.finfinapp.feature.crypto.presentation.detail.CryptoSymbolDetailRoute
import com.dudeinwood.finfinapp.feature.crypto.presentation.symbollist.CryptoSymbolListRoute

@Composable
fun CryptoNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = CryptoRoutes.SYMBOL_LIST,
        modifier = modifier,
    ) {
        composable(route = CryptoRoutes.SYMBOL_LIST) {
            CryptoSymbolListRoute(
                onSymbolClick = { asset ->
                    navController.navigate(CryptoRoutes.symbolDetail(asset))
                },
            )
        }

        composable(
            route = CryptoRoutes.SYMBOL_DETAIL,
            arguments = CryptoRoutes.symbolDetailArguments,
        ) { backStackEntry ->
            val arguments = backStackEntry.arguments
            val asset = CryptoRoutes.detailAsset(
                exchange = arguments?.getString(CryptoRoutes.EXCHANGE_ARG),
                symbol = arguments?.getString(CryptoRoutes.SYMBOL_ARG),
                displaySymbol = arguments?.getString(CryptoRoutes.DISPLAY_SYMBOL_ARG),
                description = arguments?.getString(CryptoRoutes.DESCRIPTION_ARG),
            )

            CryptoSymbolDetailRoute(
                asset = asset,
                onBackClick = navController::popBackStack,
            )
        }
    }
}
