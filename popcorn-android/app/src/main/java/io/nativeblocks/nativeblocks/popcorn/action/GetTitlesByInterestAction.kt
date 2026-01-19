package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionData
import io.nativeblocks.compiler.type.NativeActionEvent
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.compiler.type.NativeActionProp
import io.nativeblocks.compiler.type.NativeActionValuePicker
import io.nativeblocks.compiler.type.NativeActionValuePickerOption
import io.nativeblocks.compiler.type.Then
import io.nativeblocks.nativeblocks.popcorn.mapper.withSafeImages
import io.nativeblocks.nativeblocks.popcorn.network.RestApi
import io.nativeblocks.nativeblocks.popcorn.network.TitleType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@NativeAction(
    keyType = "POPCORN_GET_TITLES_BY_INTEREST",
    name = "Get Titles by Interest",
    description = "Fetches top rated titles for a specific genre/interest from IMDB API",
    version = 1,
    versionName = "1"
)
class GetTitlesByInterestAction(
    private val restApi: RestApi,
    private val json: Json
) {

    @NativeActionParameter
    data class Parameters(
        @NativeActionData(description = "Interest/Genre ID to filter by")
        val interestId: String,

        @NativeActionProp(
            description = "Title type filter",
            valuePicker = NativeActionValuePicker.DROPDOWN,
            valuePickerOptions = [
                NativeActionValuePickerOption("ALL", "All Types"),
                NativeActionValuePickerOption("MOVIE", "Movies"),
                NativeActionValuePickerOption("TV_SERIES", "TV Series"),
                NativeActionValuePickerOption("TV_MINI_SERIES", "Mini Series"),
                NativeActionValuePickerOption("TV_SPECIAL", "TV Special"),
                NativeActionValuePickerOption("TV_MOVIE", "TV Movie"),
                NativeActionValuePickerOption("SHORT", "Short"),
                NativeActionValuePickerOption("VIDEO", "Video"),
                NativeActionValuePickerOption("VIDEO_GAME", "Video Game")
            ]
        )
        val titleType: String = "ALL",

        @NativeActionProp(
            description = "Number of results to fetch",
            valuePicker = NativeActionValuePicker.NUMBER_INPUT
        )
        val limit: Int = 30,

        @NativeActionData(description = "JSON array of titles for the interest")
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
        if (parameters.interestId.isBlank()) {
            parameters.onFailure("Interest ID is required")
            return
        }

        val types = parseTypes(parameters.titleType)

        restApi.getTitlesByInterest(
            interestId = parameters.interestId,
            types = types,
            limit = parameters.limit
        ).onSuccess { titles ->
            val titlesJson = json.encodeToString(titles.withSafeImages())
            parameters.onSuccess(titlesJson)
        }.onFailure { error ->
            parameters.onFailure(error.message ?: "Unknown error")
        }
    }

    private fun parseTypes(typeFilter: String): List<TitleType> {
        return when (typeFilter) {
            "ALL" -> TitleType.all()
            "MOVIE" -> listOf(TitleType.MOVIE)
            "TV_SERIES" -> listOf(TitleType.TV_SERIES)
            "TV_MINI_SERIES" -> listOf(TitleType.TV_MINI_SERIES)
            "TV_SPECIAL" -> listOf(TitleType.TV_SPECIAL)
            "TV_MOVIE" -> listOf(TitleType.TV_MOVIE)
            "SHORT" -> listOf(TitleType.SHORT)
            "VIDEO" -> listOf(TitleType.VIDEO)
            "VIDEO_GAME" -> listOf(TitleType.VIDEO_GAME)
            else -> TitleType.all()
        }
    }
}
