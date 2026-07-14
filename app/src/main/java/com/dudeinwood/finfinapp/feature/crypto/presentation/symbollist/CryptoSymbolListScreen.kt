package com.dudeinwood.finfinapp.feature.crypto.presentation.symbollist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice
import com.dudeinwood.finfinapp.ui.theme.FinFinAppTheme
import java.text.NumberFormat
import java.util.Locale
import org.koin.androidx.compose.koinViewModel

@Composable
fun CryptoSymbolListRoute(
    onSymbolClick: (CryptoAsset) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CryptoSymbolListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CryptoSymbolListScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onSymbolClick = onSymbolClick,
        modifier = modifier,
    )
}

@Composable
fun CryptoSymbolListScreen(
    uiState: CryptoSymbolListUiState,
    onRefresh: () -> Unit,
    onSymbolClick: (CryptoAsset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Binance Symbols",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Top 20 available crypto pairs",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = onRefresh,
                    enabled = !uiState.isLoading,
                ) {
                    Text(text = "Refresh")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            uiState.errorMessage?.let { errorMessage ->
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            when {
                uiState.symbols.isEmpty() && !uiState.isLoading -> {
                    EmptyState(modifier = Modifier.fillMaxSize())
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(
                            items = uiState.symbols,
                            key = { it.symbol },
                        ) { asset ->
                            CryptoSymbolItem(
                                asset = asset,
                                price = uiState.prices[asset.symbol],
                                onClick = { onSymbolClick(asset) },
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isLoading) {
            LoadingOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun CryptoSymbolItem(
    asset: CryptoAsset,
    price: CryptoPrice?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = asset.displaySymbol.ifBlank { asset.symbol },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = asset.description.ifBlank { asset.symbol },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = asset.symbol,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = price?.price?.formatPrice() ?: "--",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = price?.sourceLabel() ?: "Waiting",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun Double.formatPrice(): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(this)

private fun CryptoPrice.sourceLabel(): String =
    if (volume == null) "Latest" else "Live"

@Composable
private fun LoadingOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.94f)),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "No Binance symbols found.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CryptoSymbolListScreenPreview() {
    FinFinAppTheme {
        CryptoSymbolListScreen(
            uiState = CryptoSymbolListUiState(
                symbols = listOf(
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
                ),
            ),
            onRefresh = {},
            onSymbolClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CryptoSymbolListScreenLoadingPreview() {
    FinFinAppTheme {
        CryptoSymbolListScreen(
            uiState = CryptoSymbolListUiState(isLoading = true),
            onRefresh = {},
            onSymbolClick = {},
        )
    }
}
