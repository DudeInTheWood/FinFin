package com.dudeinwood.finfinapp.core.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.dudeinwood.finfinapp.BuildConfig
import com.dudeinwood.finfinapp.core.network.FinnhubAuthInterceptor
import com.dudeinwood.finfinapp.feature.crypto.data.local.CryptoLocalDataSource
import com.dudeinwood.finfinapp.feature.crypto.data.price.DefaultCryptoPriceRepository
import com.dudeinwood.finfinapp.feature.crypto.data.price.FinnhubPriceSocketDataSource
import com.dudeinwood.finfinapp.feature.crypto.data.remote.FinnhubCryptoApi
import com.dudeinwood.finfinapp.feature.crypto.data.repository.DefaultCryptoRepository
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoPriceRepository
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoRepository
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.GetBinanceSymbolsUseCase
import com.dudeinwood.finfinapp.feature.crypto.domain.usecase.ObserveCryptoPricesUseCase
import com.dudeinwood.finfinapp.feature.crypto.presentation.detail.CryptoSymbolDetailViewModel
import com.dudeinwood.finfinapp.feature.crypto.presentation.symbollist.CryptoSymbolListViewModel
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit

private const val FINNHUB_BASE_URL = "https://finnhub.io/api/v1/"
private val Context.cryptoCacheDataStore by preferencesDataStore(name = "finfin_crypto_cache")

val appModule = module {
    single(named("finnhubApiKey")) { BuildConfig.FINNHUB_API_KEY }
    single(named("ioDispatcher")) { Dispatchers.IO }
    single(named("appScope")) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    single {
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
    }

    single { FinnhubAuthInterceptor(get(named("finnhubApiKey"))) }

    single(named("restOkHttpClient")) {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        OkHttpClient.Builder()
            .addInterceptor(get<FinnhubAuthInterceptor>())
            .addInterceptor(loggingInterceptor)
            .build()
    }

    single(named("socketOkHttpClient")) {
        OkHttpClient.Builder().build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(FINNHUB_BASE_URL)
            .client(get(named("restOkHttpClient")))
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }

    single { get<Retrofit>().create(FinnhubCryptoApi::class.java) }

    single { androidContext().cryptoCacheDataStore }

    single { CryptoLocalDataSource(dataStore = get(), json = get()) }

    single<CryptoRepository> {
        DefaultCryptoRepository(
            api = get(),
            localDataSource = get(),
            ioDispatcher = get(named("ioDispatcher")),
        )
    }

    single {
        FinnhubPriceSocketDataSource(
            okHttpClient = get(named("socketOkHttpClient")),
            apiKey = get(named("finnhubApiKey")),
            json = get(),
            appScope = get(named("appScope")),
        )
    }

    single<CryptoPriceRepository> {
        DefaultCryptoPriceRepository(
            priceSocketDataSource = get(),
            api = get(),
            ioDispatcher = get(named("ioDispatcher")),
        )
    }

    factory { GetBinanceSymbolsUseCase(repository = get()) }
    factory { ObserveCryptoPricesUseCase(repository = get()) }

    viewModel {
        CryptoSymbolListViewModel(
            getBinanceSymbols = get(),
            observeCryptoPrices = get(),
        )
    }

    viewModel { parameters ->
        CryptoSymbolDetailViewModel(
            asset = parameters.get(),
            observeCryptoPrices = get(),
        )
    }
}
