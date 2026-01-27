package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionData
import io.nativeblocks.compiler.type.NativeActionEvent
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.compiler.type.NativeActionProp
import io.nativeblocks.compiler.type.NativeActionValuePicker
import io.nativeblocks.compiler.type.Then
import io.nativeblocks.nativeblocks.popcorn.mapper.withSafeImages
import io.nativeblocks.nativeblocks.popcorn.repository.MovieRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@NativeAction(
    keyType = "POPCORN_GET_MOST_POPULAR_TITLES",
    name = "Get Most Popular Titles",
    description = "Fetches curated most popular titles from IMDB API",
    version = 2,
    versionName = "2"
)
class GetMostPopularTitlesAction(
    private val repository: MovieRepository,
    private val json: Json
) {

    @NativeActionParameter
    data class Parameters(
        @NativeActionProp(
            description = "Number of results to fetch",
            valuePicker = NativeActionValuePicker.NUMBER_INPUT
        )
        val limit: Int = 10,

        @NativeActionData(description = "JSON array of most popular titles")
        val titlesJson: String = "",

        @NativeActionData(description = "Error message if request fails")
        val errorMessage: String = "",

        @NativeActionEvent(
            then = Then.SUCCESS,
            dataBinding = ["titlesJson"]
        )
        val onSuccess: (String) -> Unit,

        @NativeActionEvent(
            then = Then.FAILURE,
            dataBinding = ["errorMessage"]
        )
        val onFailure: (String) -> Unit
    )

    @NativeActionFunction
    suspend fun invoke(parameters: Parameters) {
        repository.getMostPopularTitles(limit = parameters.limit)
            .collectLatest { result ->
                result.onSuccess { titles ->
                    val titlesJson = json.encodeToString(titles.withSafeImages())
                    parameters.onSuccess(titlesJson)
                }.onFailure { error ->
                    parameters.onFailure(error.message ?: "Unknown error")
                }
            }
    }
}
