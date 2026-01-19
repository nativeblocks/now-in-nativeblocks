package io.nativeblocks.nativeblocks.popcorn.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

class RestApi(
    private val client: OkHttpClient,
    private val json: Json,
    private val baseUrl: String = "https://api.imdbapi.dev"
) {
    private var cachedTitles: Map<String, Title>? = null

    suspend fun getTopRatedTitles(limit: Int = 10): Result<List<Title>> = runCatching {
        val curatedIds = CuratedMovies.getByCategory(MovieCategory.TopRated)
            .map { it.imdbId }
            .take(limit)
        getTitlesByIds(curatedIds)
    }

    suspend fun getRecentReleases(limit: Int = 10): Result<List<Title>> = runCatching {
        val curatedIds = CuratedMovies.getByCategory(MovieCategory.RecentRelease)
            .map { it.imdbId }
            .take(limit)
        getTitlesByIds(curatedIds)
    }

    suspend fun getMostPopulars(limit: Int = 10): Result<List<Title>> = runCatching {
        val curatedIds = CuratedMovies.getByCategory(MovieCategory.MostPopular)
            .map { it.imdbId }
            .take(limit)
        getTitlesByIds(curatedIds)
    }

    suspend fun getTitleDetails(titleId: String): Result<TitleDetail> = runCatching {
        executeGet("$baseUrl/titles/$titleId")
    }

    private suspend fun getTitlesByIds(imdbIds: List<String>): List<Title> {
        val cached = cachedTitles
        if (cached != null) {
            return imdbIds.mapNotNull { cached[it] }
        }

        val allTitles = fetchAllCuratedTitles()
        cachedTitles = allTitles.associateBy { it.id }
        return imdbIds.mapNotNull { cachedTitles?.get(it) }
    }

    private suspend fun fetchAllCuratedTitles(): List<Title> = coroutineScope {
        val allIds = CuratedMovies.getAllUniqueImdbIds()
        val batches = allIds.chunked(5)

        batches.map { batch ->
            async { batchGetTitles(batch) }
        }.awaitAll().flatten()
    }

    private suspend fun batchGetTitles(titleIds: List<String>): List<Title> {
        val urlBuilder = "$baseUrl/titles:batchGet".toHttpUrl().newBuilder()
        titleIds.forEach { id ->
            urlBuilder.addQueryParameter("titleIds", id)
        }

        val response: BatchGetTitlesResponse = executeGet(urlBuilder.build().toString())
        return response.titles.filter { it.primaryImage != null }
    }

    private suspend inline fun <reified T> executeGet(url: String): T = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        val response = client.newCall(request).execute()
        val body = response.body.string()

        if (!response.isSuccessful) {
            throw IllegalStateException("HTTP ${response.code}: $body")
        }

        json.decodeFromString<T>(body)
    }
}
