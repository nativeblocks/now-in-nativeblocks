package io.nativeblocks.nativeblocks.popcorn.repository

import io.nativeblocks.nativeblocks.popcorn.cache.CacheManager
import io.nativeblocks.nativeblocks.popcorn.network.RestApi
import io.nativeblocks.nativeblocks.popcorn.network.Title
import io.nativeblocks.nativeblocks.popcorn.network.TitleDetail
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MovieRepository(
    private val restApi: RestApi,
    private val cacheManager: CacheManager,
    private val json: Json
) {

    companion object {
        private const val KEY_TOP_RATED = "top_rated_titles"
        private const val KEY_RECENT_RELEASES = "recent_releases"
        private const val KEY_MOST_POPULAR = "most_popular_titles"
        private const val KEY_TITLE_DETAIL_PREFIX = "title_detail_"
    }

    suspend fun getTopRatedTitles(limit: Int = 10): Result<List<Title>> {
        val cacheKey = "${KEY_TOP_RATED}_$limit"

        val cachedData = cacheManager.getFromCache(cacheKey)
        if (cachedData != null) {
            return runCatching {
                json.decodeFromString<List<Title>>(cachedData)
            }
        }

        return restApi.getTopRatedTitles(limit).also { result ->
            result.onSuccess { titles ->
                cacheManager.saveToCache(cacheKey, json.encodeToString(titles))
            }
        }
    }

    suspend fun getRecentReleases(limit: Int = 10): Result<List<Title>> {
        val cacheKey = "${KEY_RECENT_RELEASES}_$limit"

        val cachedData = cacheManager.getFromCache(cacheKey)
        if (cachedData != null) {
            return runCatching {
                json.decodeFromString<List<Title>>(cachedData)
            }
        }

        return restApi.getRecentReleases(limit).also { result ->
            result.onSuccess { titles ->
                cacheManager.saveToCache(cacheKey, json.encodeToString(titles))
            }
        }
    }

    suspend fun getMostPopularTitles(limit: Int = 10): Result<List<Title>> {
        val cacheKey = "${KEY_MOST_POPULAR}_$limit"

        val cachedData = cacheManager.getFromCache(cacheKey)
        if (cachedData != null) {
            return runCatching {
                json.decodeFromString<List<Title>>(cachedData)
            }
        }

        return restApi.getMostPopulars(limit).also { result ->
            result.onSuccess { titles ->
                cacheManager.saveToCache(cacheKey, json.encodeToString(titles))
            }
        }
    }

    suspend fun getTitleDetails(titleId: String): Result<TitleDetail> {
        val cacheKey = "$KEY_TITLE_DETAIL_PREFIX$titleId"

        val cachedData = cacheManager.getFromCache(cacheKey)
        if (cachedData != null) {
            return runCatching {
                json.decodeFromString<TitleDetail>(cachedData)
            }
        }

        return restApi.getTitleDetails(titleId).also { result ->
            result.onSuccess { titleDetail ->
                cacheManager.saveToCache(cacheKey, json.encodeToString(titleDetail))
            }
        }
    }

    suspend fun clearAllCache() {
        cacheManager.clearCache()
    }

    suspend fun clearTitleDetailCache(titleId: String) {
        cacheManager.clearCacheForKey("$KEY_TITLE_DETAIL_PREFIX$titleId")
    }
}
