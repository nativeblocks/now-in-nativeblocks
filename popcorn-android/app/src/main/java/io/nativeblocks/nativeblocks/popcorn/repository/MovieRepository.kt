package io.nativeblocks.nativeblocks.popcorn.repository

import io.nativeblocks.nativeblocks.popcorn.cache.CacheManager
import io.nativeblocks.nativeblocks.popcorn.network.RestApi
import io.nativeblocks.nativeblocks.popcorn.network.Title
import io.nativeblocks.nativeblocks.popcorn.network.TitleDetail
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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
        private const val FRAME_INIT_DELAY_MS = 1000L
    }

    fun getTopRatedTitles(limit: Int = 10): Flow<Result<List<Title>>> = flow {
        val cacheKey = "${KEY_TOP_RATED}_$limit"

        var cacheHit = false
        try {
            val cachedData = cacheManager.getFromCache(cacheKey)
            if (cachedData != null) {
                val cachedResult = runCatching { json.decodeFromString<List<Title>>(cachedData) }
                if (cachedResult.isSuccess) {
                    cacheHit = true
                    emit(cachedResult)
                }
            }
        } catch (e: Exception) {
        }

        val result = restApi.getTopRatedTitles(limit)

        if (!cacheHit) {
            delay(FRAME_INIT_DELAY_MS)
        }

        emit(result)

        if (result.isSuccess) {
            try {
                cacheManager.saveToCache(cacheKey, json.encodeToString(result.getOrThrow()))
            } catch (e: Exception) {
            }
        }
    }

    fun getRecentReleases(limit: Int = 10): Flow<Result<List<Title>>> = flow {
        val cacheKey = "${KEY_RECENT_RELEASES}_$limit"

        var cacheHit = false
        try {
            val cachedData = cacheManager.getFromCache(cacheKey)
            if (cachedData != null) {
                val cachedResult = runCatching { json.decodeFromString<List<Title>>(cachedData) }
                if (cachedResult.isSuccess) {
                    cacheHit = true
                    emit(cachedResult)
                }
            }
        } catch (e: Exception) {
        }

        val result = restApi.getRecentReleases(limit)

        if (!cacheHit) {
            delay(FRAME_INIT_DELAY_MS)
        }

        emit(result)

        if (result.isSuccess) {
            try {
                cacheManager.saveToCache(cacheKey, json.encodeToString(result.getOrThrow()))
            } catch (e: Exception) {
            }
        }
    }

    fun getMostPopularTitles(limit: Int = 10): Flow<Result<List<Title>>> = flow {
        val cacheKey = "${KEY_MOST_POPULAR}_$limit"

        var cacheHit = false
        try {
            val cachedData = cacheManager.getFromCache(cacheKey)
            if (cachedData != null) {
                val cachedResult = runCatching { json.decodeFromString<List<Title>>(cachedData) }
                if (cachedResult.isSuccess) {
                    cacheHit = true
                    emit(cachedResult)
                }
            }
        } catch (e: Exception) {
        }

        val result = restApi.getMostPopulars(limit)

        if (!cacheHit) {
            delay(FRAME_INIT_DELAY_MS)
        }

        emit(result)

        if (result.isSuccess) {
            try {
                cacheManager.saveToCache(cacheKey, json.encodeToString(result.getOrThrow()))
            } catch (e: Exception) {
            }
        }
    }

    fun getTitleDetails(titleId: String): Flow<Result<TitleDetail>> = flow {
        val cacheKey = "$KEY_TITLE_DETAIL_PREFIX$titleId"

        var cacheHit = false
        try {
            val cachedData = cacheManager.getFromCache(cacheKey)
            if (cachedData != null) {
                val cachedResult = runCatching { json.decodeFromString<TitleDetail>(cachedData) }
                if (cachedResult.isSuccess) {
                    cacheHit = true
                    emit(cachedResult)
                }
            }
        } catch (e: Exception) {
        }

        val result = restApi.getTitleDetails(titleId)

        if (!cacheHit) {
            delay(FRAME_INIT_DELAY_MS)
        }

        emit(result)

        if (result.isSuccess) {
            try {
                cacheManager.saveToCache(cacheKey, json.encodeToString(result.getOrThrow()))
            } catch (e: Exception) {
            }
        }
    }
}
