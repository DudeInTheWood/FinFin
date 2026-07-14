package com.dudeinwood.finfinapp.feature.crypto.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

class CryptoLocalDataSource(
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
) {
    suspend fun getExchanges(): List<String> =
        dataStore.data.first()[EXCHANGES_KEY].orEmpty().sorted()

    suspend fun saveExchanges(exchanges: List<String>) {
        dataStore.edit { preferences ->
            preferences[EXCHANGES_KEY] = exchanges.toSet()
        }
    }

    suspend fun getAssets(exchange: String): CachedCryptoAssets? {
        val preferences = dataStore.data.first()
        val payload = preferences[assetPayloadKey(exchange)] ?: return null
        val updatedAtMillis = preferences[assetUpdatedAtKey(exchange)] ?: return null
        val assets = json.decodeFromString(
            ListSerializer(CryptoAssetEntity.serializer()),
            payload,
        )
        return CachedCryptoAssets(
            assets = assets,
            updatedAtMillis = updatedAtMillis,
        )
    }

    suspend fun saveAssets(
        exchange: String,
        assets: List<CryptoAssetEntity>,
        updatedAtMillis: Long,
    ) {
        val payload = json.encodeToString(
            ListSerializer(CryptoAssetEntity.serializer()),
            assets,
        )
        dataStore.edit { preferences ->
            preferences[assetPayloadKey(exchange)] = payload
            preferences[assetUpdatedAtKey(exchange)] = updatedAtMillis
        }
    }

    private fun assetPayloadKey(exchange: String): Preferences.Key<String> =
        stringPreferencesKey("${ASSETS_PREFIX}_${exchange}_payload")

    private fun assetUpdatedAtKey(exchange: String): Preferences.Key<Long> =
        longPreferencesKey("${ASSETS_PREFIX}_${exchange}_updated_at")

    private companion object {
        val EXCHANGES_KEY = stringSetPreferencesKey("crypto_exchanges")
        const val ASSETS_PREFIX = "crypto_assets"
    }
}

data class CachedCryptoAssets(
    val assets: List<CryptoAssetEntity>,
    val updatedAtMillis: Long,
)
