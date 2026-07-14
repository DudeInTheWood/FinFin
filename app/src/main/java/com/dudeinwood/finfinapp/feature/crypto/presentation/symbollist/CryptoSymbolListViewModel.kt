package com.dudeinwood.finfinapp.feature.crypto.presentation.symbollist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.GetBinanceSymbolsUseCase
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.ObserveCryptoPricesUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CryptoSymbolListViewModel(
    private val getBinanceSymbols: GetBinanceSymbolsUseCase,
    private val observeCryptoPrices: ObserveCryptoPricesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CryptoSymbolListUiState(isLoading = true))
    val uiState: StateFlow<CryptoSymbolListUiState> = _uiState.asStateFlow()
    private var priceJob: Job? = null

    init {
        loadSymbols()
    }

    fun refresh() {
        loadSymbols(forceRefresh = true)
    }

    private fun loadSymbols(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = true,
                    errorMessage = null,
                )
            }

            getBinanceSymbols(forceRefresh)
                .onSuccess { symbols ->
                    _uiState.value = CryptoSymbolListUiState(symbols = symbols)
                    observePrices(symbols.mapTo(mutableSetOf()) { it.symbol })
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to load Binance symbols.",
                        )
                    }
                }
        }
    }

    private fun observePrices(symbols: Set<String>) {
        priceJob?.cancel()
        if (symbols.isEmpty()) return

        priceJob = observeCryptoPrices(symbols)
            .onEach { prices ->
                _uiState.update { state ->
                    state.copy(prices = prices)
                }
            }
            .launchIn(viewModelScope)
    }
}
