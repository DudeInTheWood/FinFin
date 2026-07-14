package com.dudeinwood.finfinapp.feature.crypto.presentation.detail

import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice

data class CryptoSymbolDetailUiState(
    val asset: CryptoAsset,
    val price: CryptoPrice? = null,
)
