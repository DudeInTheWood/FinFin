package com.dudeinwood.finfinapp.feature.crypto.data.repository

import com.dudeinwood.finfinapp.feature.crypto.data.local.CryptoLocalDataSource
import com.dudeinwood.finfinapp.feature.crypto.data.remote.FinnhubCryptoApi
import com.dudeinwood.finfinapp.feature.crypto.domain.model.CryptoAsset
import com.dudeinwood.finfinapp.feature.crypto.domain.repository.CryptoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class DefaultCryptoRepository(
    private val api: FinnhubCryptoApi,
    private val localDataSource: CryptoLocalDataSource,
    private val ioDispatcher: CoroutineDispatcher,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis,
    private val assetCacheTtlMillis: Long = ONE_DAY_MILLIS,
) : CryptoRepository {
    override suspend fun getExchanges(forceRefresh: Boolean): Result<List<String>> =
        withContext(ioDispatcher) {
            runCatching {
                val cached = localDataSource.getExchanges()
                if (cached.isNotEmpty() && !forceRefresh) return@runCatching cached

                val remote = api.getExchanges().sorted()
                localDataSource.saveExchanges(remote)
                remote
            }
        }

    override suspend fun getAssets(
        exchange: String,
        forceRefresh: Boolean,
    ): Result<List<CryptoAsset>> = withContext(ioDispatcher) {
        runCatching {
            val now = currentTimeMillis()
            val cached = localDataSource.getAssets(exchange)
            if (
                cached != null &&
                cached.assets.isNotEmpty() &&
                cached.isFresh(now) &&
                !forceRefresh
            ) {
                return@runCatching cached.assets.map { it.toDomain() }
            }

            val remote = api.getSymbols(exchange)
                .map { it.toEntity(exchange) }
                .sortedBy { it.displaySymbol }

            localDataSource.saveAssets(
                exchange = exchange,
                assets = remote,
                updatedAtMillis = now,
            )
            remote.map { it.toDomain() }
        }
    }

    private fun com.dudeinwood.finfinapp.feature.crypto.data.local.CachedCryptoAssets.isFresh(
        nowMillis: Long,
    ): Boolean = nowMillis - updatedAtMillis <= assetCacheTtlMillis

    private companion object {
        const val ONE_DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
