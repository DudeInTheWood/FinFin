package com.dudeinwood.finfinapp.feature.crypto.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CryptoSymbolDetailRoute(
    asset: CryptoAsset,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CryptoSymbolDetailViewModel = koinViewModel(
        parameters = { parametersOf(asset) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CryptoSymbolDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

@Composable
fun CryptoSymbolDetailScreen(
    uiState: CryptoSymbolDetailUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val asset = uiState.asset
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = asset.displaySymbol.ifBlank { asset.symbol },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = asset.exchange.uppercase(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(onClick = onBackClick) {
                Text(text = "Back")
            }
        }

        PriceCard(price = uiState.price)

        DetailCard(
            title = "Symbol",
            value = asset.symbol,
        )
        DetailCard(
            title = "Display Symbol",
            value = asset.displaySymbol.ifBlank { "-" },
        )
        DetailCard(
            title = "Description",
            value = asset.description.ifBlank { "-" },
        )
        DetailCard(
            title = "Exchange",
            value = asset.exchange.ifBlank { "-" },
        )
    }
}

@Composable
private fun PriceCard(
    price: CryptoPrice?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Current Price",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = price?.price?.formatPrice() ?: "--",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = price?.let {
                    "${it.sourceLabel()} at ${it.timestampMillis.formatTime()}"
                } ?: "Waiting for live trade",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun DetailCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

private fun Double.formatPrice(): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(this)

private fun CryptoPrice.sourceLabel(): String =
    if (volume == null) "Latest" else "Live"

private fun Long.formatTime(): String =
    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(this))

@Preview(showBackground = true)
@Composable
private fun CryptoSymbolDetailScreenPreview() {
    FinFinAppTheme {
        CryptoSymbolDetailScreen(
            uiState = CryptoSymbolDetailUiState(
                asset = CryptoAsset(
                    exchange = "binance",
                    description = "Binance BTC/USDT",
                    displaySymbol = "BTC/USDT",
                    symbol = "BINANCE:BTCUSDT",
                ),
                price = CryptoPrice(
                    symbol = "BINANCE:BTCUSDT",
                    price = 68240.12,
                    volume = 0.5,
                    timestampMillis = System.currentTimeMillis(),
                ),
            ),
            onBackClick = {},
        )
    }
}
