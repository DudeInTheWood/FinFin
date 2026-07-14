package com.dudeinwood.finfinapp.feature.crypto.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.ObserveCryptoPricesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class CryptoSymbolDetailViewModel(
    asset: CryptoAsset,
    observeCryptoPrices: ObserveCryptoPricesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CryptoSymbolDetailUiState(asset = asset))
    val uiState: StateFlow<CryptoSymbolDetailUiState> = _uiState.asStateFlow()

    init {
        observeCryptoPrices(setOf(asset.symbol))
            .onEach { prices ->
                _uiState.update { state ->
                    state.copy(price = prices[asset.symbol])
                }
            }
            .launchIn(viewModelScope)
    }
}
