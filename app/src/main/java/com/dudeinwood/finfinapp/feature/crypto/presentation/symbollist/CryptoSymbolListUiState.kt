package com.dudeinwood.finfinapp.feature.crypto.presentation.symbollist

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice

data class CryptoSymbolListUiState(
    val symbols: List<CryptoAsset> = emptyList(),
    val prices: Map<String, CryptoPrice> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
