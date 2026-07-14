package com.dudeinwood.finfinapp.feature.crypto.data.price

import android.util.Log
import com.dudeinwood.finfinapp.feature.crypto.data.remote.FinnhubPriceSocketMessage
import com.dudeinwood.finfinapp.feature.crypto.data.remote.FinnhubSubscriptionMessage
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoPrice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class FinnhubPriceSocketDataSource(
    private val okHttpClient: OkHttpClient,
    private val apiKey: String,
    private val json: Json,
    appScope: CoroutineScope,
) {
    private val subscriptionMutex = Mutex()
    private val subscriptionCounts = mutableMapOf<String, Int>()
    private val subscribedSymbols = MutableStateFlow<Set<String>>(emptySet())

    private val priceEvents = callbackFlow {
        var webSocket: WebSocket? = null
        var isSocketOpen = false
        var lastSocketSymbols = emptySet<String>()

        fun sendSubscription(
            symbol: String,
            type: String,
        ) {
            val sent = webSocket?.send(
                json.encodeToString(
                    FinnhubSubscriptionMessage(
                        type = type,
                        symbol = symbol,
                    ),
                ),
            ) ?: false
            if (!sent) {
                Log.w(TAG, "Failed to send $type for $symbol")
            }
        }

        fun syncSubscriptions(symbols: Set<String>) {
            if (!isSocketOpen) return

            val added = symbols - lastSocketSymbols
            val removed = lastSocketSymbols - symbols
            added.forEach { symbol -> sendSubscription(symbol, SUBSCRIBE) }
            removed.forEach { symbol -> sendSubscription(symbol, UNSUBSCRIBE) }
            lastSocketSymbols = symbols
        }

        val listener = object : WebSocketListener() {
            override fun onOpen(
                webSocket: WebSocket,
                response: Response,
            ) {
                isSocketOpen = true
                lastSocketSymbols = emptySet()
                syncSubscriptions(subscribedSymbols.value)
            }

            override fun onMessage(
                webSocket: WebSocket,
                text: String,
            ) {
                Log.d(TAG, "Socket message: $text")
                runCatching {
                    json.decodeFromString<FinnhubPriceSocketMessage>(text)
                }.getOrNull()
                    ?.takeIf { it.type == TRADE }
                    ?.data
                    ?.forEach { trade ->
                        trySend(
                            CryptoPrice(
                                symbol = trade.symbol,
                                price = trade.price,
                                volume = trade.volume,
                                timestampMillis = trade.timestampMillis,
                            ),
                        )
                    }
            }

            override fun onFailure(
                webSocket: WebSocket,
                t: Throwable,
                response: Response?,
            ) {
                isSocketOpen = false
                Log.w(TAG, "Socket failure: ${response?.code} ${response?.message}", t)
                close(t)
            }

            override fun onClosed(
                webSocket: WebSocket,
                code: Int,
                reason: String,
            ) {
                isSocketOpen = false
                Log.d(TAG, "Socket closed: $code $reason")
                close()
            }
        }

        webSocket = okHttpClient.newWebSocket(
            Request.Builder()
                .url("$FINNHUB_SOCKET_URL?token=$apiKey")
                .build(),
            listener,
        )

        val subscriptionJob = subscribedSymbols
            .onEach(::syncSubscriptions)
            .launchIn(this)

        awaitClose {
            subscriptionJob.cancel()
            webSocket?.close(NORMAL_CLOSE_CODE, "No active price collectors")
            webSocket = null
        }
    }
        .retryWhen { _, _ ->
            delay(RECONNECT_DELAY_MILLIS)
            true
        }
        .shareIn(
            scope = appScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = SOCKET_STOP_TIMEOUT_MILLIS),
            replay = 0,
        )

    private val latestPrices = priceEvents
        .scan(emptyMap<String, CryptoPrice>()) { prices, price ->
            prices + (price.symbol to price)
        }
        .shareIn(
            scope = appScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = SOCKET_STOP_TIMEOUT_MILLIS),
            replay = 1,
        )

    fun observePrices(symbols: Set<String>): Flow<Map<String, CryptoPrice>> {
        val requestedSymbols = symbols.filterTo(mutableSetOf()) { it.isNotBlank() }
        return latestPrices
            .onStart { addSubscriptions(requestedSymbols) }
            .onCompletion { removeSubscriptions(requestedSymbols) }
            .map { prices ->
                prices.filterKeys { symbol -> symbol in requestedSymbols }
            }
    }

    private suspend fun addSubscriptions(symbols: Set<String>) {
        if (symbols.isEmpty()) return
        subscriptionMutex.withLock {
            symbols.forEach { symbol ->
                subscriptionCounts[symbol] = subscriptionCounts.getOrDefault(symbol, 0) + 1
            }
            subscribedSymbols.value = subscriptionCounts.keys.toSet()
        }
    }

    private suspend fun removeSubscriptions(symbols: Set<String>) {
        if (symbols.isEmpty()) return
        subscriptionMutex.withLock {
            symbols.forEach { symbol ->
                val nextCount = subscriptionCounts.getOrDefault(symbol, 0) - 1
                if (nextCount <= 0) {
                    subscriptionCounts.remove(symbol)
                } else {
                    subscriptionCounts[symbol] = nextCount
                }
            }
            subscribedSymbols.value = subscriptionCounts.keys.toSet()
        }
    }

    private companion object {
        const val FINNHUB_SOCKET_URL = "wss://ws.finnhub.io"
        const val NORMAL_CLOSE_CODE = 1000
        const val RECONNECT_DELAY_MILLIS = 2_000L
        const val SOCKET_STOP_TIMEOUT_MILLIS = 5_000L
        const val SUBSCRIBE = "subscribe"
        const val UNSUBSCRIBE = "unsubscribe"
        const val TRADE = "trade"
        const val TAG = "FinnhubPriceSocket"
    }
}
