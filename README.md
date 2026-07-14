# FinFin

FinFin is a small Android app that lists Binance crypto symbols and shows symbol details with current pricing.

It uses Finnhub's free-tier crypto APIs for symbol data, recent candle prices, and live WebSocket trade updates.

## Features

- List screen with 20 liquid Binance crypto symbols
- Detail screen with symbol, display symbol, description, exchange, and current price
- DataStore cache with a 1-day freshness window for symbol metadata
- Initial price seed from recent crypto candles
- Live price updates from Finnhub WebSocket trades when trade events arrive
- Shared socket stream via `shareIn(..., SharingStarted.WhileSubscribed(...))` so multiple screens can listen without opening duplicate sockets
- Focused JVM tests for the symbol use case and list ViewModel

## API Key

This app requires a Finnhub API key.

1. Create a free Finnhub account at [finnhub.io](https://finnhub.io/).
2. Open the Finnhub dashboard and copy your API key.
3. Add the key to the project's `local.properties` file:

```properties
FINNHUB_API_KEY=your_finnhub_api_key
```

`local.properties` is ignored by Git, so your API key stays local.

## Finnhub APIs Used

- Crypto symbols: `GET /crypto/symbol?exchange=binance`
- Crypto candles: `GET /crypto/candle`
- WebSocket trades: `wss://ws.finnhub.io`

## Structure

The project uses a feature-first package structure with MVVM-friendly layers inside the feature:

```text
com.dudeinwood.finfinapp
├── core
│   ├── di
│   └── network
├── feature
│   └── crypto
│       ├── data
│       │   ├── local
│       │   ├── remote
│       │   ├── price
│       │   └── repository
│       ├── domain
│       │   ├── model
│       │   ├── repository
│       │   └── usecase
│       └── presentation
│           ├── detail
│           ├── navigation
│           └── symbollist
└── ui
    └── theme
```

Shared app infrastructure stays in `core`; crypto-specific data/domain/presentation code stays under `feature/crypto`.

## Key Dependencies

- Kotlin + Jetpack Compose
- Navigation Compose
- Coroutines, Flow, StateFlow, SharedFlow
- Koin for dependency injection
- Retrofit + OkHttp
- Kotlinx Serialization
- Preferences DataStore
- JUnit + kotlinx-coroutines-test

## Useful Commands

```bash
./gradlew :app:compileDebugKotlin
./gradlew :app:testDebugUnitTest
```
