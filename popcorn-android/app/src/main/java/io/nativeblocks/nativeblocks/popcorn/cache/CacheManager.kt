package io.nativeblocks.nativeblocks.popcorn.cache

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "api_cache")

class CacheManager(private val context: Context) {

    companion object {
        private const val CACHE_EXPIRY_MS = 30 * 24 * 60 * 60 * 1000L
        private const val DEV_MODE_KEY = "dev_mode"
    }

    private val devModeKey = booleanPreferencesKey(DEV_MODE_KEY)

    suspend fun saveDevMode(isDevMode: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[devModeKey] = isDevMode
        }
    }

    suspend fun getDevMode(): Boolean {
        return context.dataStore.data.map { preferences ->
            preferences[devModeKey] ?: true
        }.first()
    }

    suspend fun saveToCache(key: String, jsonData: String) {
        val dataKey = stringPreferencesKey(key)
        val timestampKey = longPreferencesKey("${key}_timestamp")

        context.dataStore.edit { preferences ->
            preferences[dataKey] = jsonData
            preferences[timestampKey] = System.currentTimeMillis()
        }
    }

    suspend fun getFromCache(key: String): String? {
        val dataKey = stringPreferencesKey(key)
        val timestampKey = longPreferencesKey("${key}_timestamp")

        return context.dataStore.data.map { preferences ->
            val timestamp = preferences[timestampKey] ?: 0L
            val currentTime = System.currentTimeMillis()

            if (currentTime - timestamp > CACHE_EXPIRY_MS) {
                null
            } else {
                preferences[dataKey]
            }
        }.first()
    }

    suspend fun clearCache() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun clearCacheForKey(key: String) {
        val dataKey = stringPreferencesKey(key)
        val timestampKey = longPreferencesKey("${key}_timestamp")

        context.dataStore.edit { preferences ->
            preferences.remove(dataKey)
            preferences.remove(timestampKey)
        }
    }
}
