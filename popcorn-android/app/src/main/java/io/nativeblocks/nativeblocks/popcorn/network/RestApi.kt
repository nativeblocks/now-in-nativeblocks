package io.nativeblocks.nativeblocks.popcorn.network

import kotlinx.coroutines.Dispatchers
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

    suspend fun getTopRatedTitles(
        types: List<TitleType> = TitleType.all(),
        limit: Int = 10,
        minRating: Double = 0.0
    ): Result<List<Title>> = runCatching {
        val urlBuilder = "$baseUrl/titles".toHttpUrl().newBuilder()
            .addQueryParameter("sortBy", SortBy.SORT_BY_USER_RATING.value)
            .addQueryParameter("sortOrder", SortOrder.DESC.value)
            .addQueryParameter("limit", limit.toString())

        if (minRating > 0.0) {
            urlBuilder.addQueryParameter("minAggregateRating", minRating.toString())
        }
        types.forEach { type ->
            urlBuilder.addQueryParameter("types", type.value)
        }

        val response: ListTitlesResponse = executeGet(urlBuilder.build().toString())
        response.titles.filter { it.primaryImage != null }.take(limit)
    }

    suspend fun getRecentReleases(
        types: List<TitleType> = TitleType.all(),
        limit: Int = 10
    ): Result<List<Title>> = runCatching {
        val urlBuilder = "$baseUrl/titles".toHttpUrl().newBuilder()
            .addQueryParameter("sortBy", SortBy.SORT_BY_RELEASE_DATE.value)
            .addQueryParameter("sortOrder", SortOrder.DESC.value)
            .addQueryParameter("limit", limit.toString())

        types.forEach { type ->
            urlBuilder.addQueryParameter("types", type.value)
        }

        val response: ListTitlesResponse = executeGet(urlBuilder.build().toString())
        response.titles.filter { it.primaryImage != null }.take(limit)
    }

    suspend fun getMostPopulars(
        types: List<TitleType> = TitleType.all(),
        limit: Int = 10
    ): Result<List<Title>> = runCatching {
        val urlBuilder = "$baseUrl/titles".toHttpUrl().newBuilder()
            .addQueryParameter("sortBy", SortBy.SORT_BY_POPULARITY.value)
            .addQueryParameter("sortOrder", SortOrder.DESC.value)
            .addQueryParameter("limit", limit.toString())

        types.forEach { type ->
            urlBuilder.addQueryParameter("types", type.value)
        }

        val response: ListTitlesResponse = executeGet(urlBuilder.build().toString())
        response.titles.filter { it.primaryImage != null }.take(limit)
    }

    suspend fun getTitleDetails(titleId: String): Result<TitleDetail> = runCatching {
        executeGet("$baseUrl/titles/$titleId")
    }

    suspend fun getInterests(): Result<List<Interest>> = runCatching {
        val response: ListInterestsResponse = executeGet("$baseUrl/interests")
        response.categories.flatMap { it.interests }
    }

    suspend fun getTitlesByInterest(
        interestId: String,
        types: List<TitleType> = TitleType.all(),
        limit: Int = 30
    ): Result<List<Title>> = runCatching {
        val urlBuilder = "$baseUrl/titles".toHttpUrl().newBuilder()
            .addQueryParameter("interest", interestId)
            .addQueryParameter("sortBy", SortBy.SORT_BY_USER_RATING.value)
            .addQueryParameter("sortOrder", SortOrder.DESC.value)
            .addQueryParameter("limit", limit.toString())

        types.forEach { type ->
            urlBuilder.addQueryParameter("types", type.value)
        }

        val response: ListTitlesResponse = executeGet(urlBuilder.build().toString())
        response.titles.filter { it.primaryImage != null }.take(limit)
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
