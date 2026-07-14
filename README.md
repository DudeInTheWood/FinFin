# FinFin

Small Android assessment app for the Finnomena senior Android developer exercise.

The app uses Finnhub's free-tier crypto APIs to show Binance crypto symbols, basic symbol detail, cached data, and live/current prices.

## Features

- First screen: top 20 Binance crypto symbols from `GET /crypto/symbol?exchange=binance`
- Detail screen: symbol, display symbol, description, exchange, and current price
- DataStore cache with a 1-day freshness window for symbol data
- Initial price seed from `GET /crypto/candle`
- Live price updates from Finnhub WebSocket trades
- Shared socket stream via `shareIn(..., SharingStarted.WhileSubscribed(...))` so multiple screens can listen without opening duplicate sockets
- Focused JVM tests for the symbol use case and list ViewModel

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

## API Setup

Add this value to `local.properties`:

```properties
FINNHUB_API_KEY=your_finnhub_api_key
```

`local.properties` is intentionally ignored by Git.

## Useful Commands

```bash
./gradlew :app:compileDebugKotlin
./gradlew :app:testDebugUnitTest
```

## Assumptions

- Crypto domain is used for the assessment.
- Binance is used as the fixed exchange for the list/detail flow.
- Min SDK is 28; compile/target SDK are 36.
- API keys are local-only and not committed.
