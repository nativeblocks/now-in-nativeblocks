package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionData
import io.nativeblocks.compiler.type.NativeActionEvent
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.compiler.type.Then
import io.nativeblocks.nativeblocks.popcorn.network.TitleDetail
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@NativeAction(
    keyType = "POPCORN_PARSE_TITLE_DETAIL",
    name = "Parse Title Detail",
    description = "Parses a title detail JSON and extracts fields into separate variables",
    version = 1,
    versionName = "1"
)
class ParseTitleDetailAction(
    private val json: Json
) {

    @NativeActionParameter
    data class Parameters(
        @NativeActionData(description = "JSON string containing title detail data")
        val detailJson: String,

        @NativeActionData(description = "Origin countries as JSON array")
        val originCountries: String = "",

        @NativeActionData(description = "Primary image URL")
        val primaryImageUrl: String = "",

        @NativeActionData(description = "Genres as JSON array")
        val genres: String = "",

        @NativeActionData(description = "Plot description")
        val plot: String = "",

        @NativeActionData(description = "Aggregate rating value")
        val aggregateRating: String = "",

        @NativeActionData(description = "Vote count")
        val voteCount: String = "",

        @NativeActionData(description = "Primary title")
        val primaryTitle: String = "",

        @NativeActionData(description = "Error message if parsing fails")
        val errorMessage: String = "",

        @NativeActionEvent(
            then = Then.SUCCESS,
            dataBinding = [
                "originCountries",
                "primaryImageUrl",
                "genres",
                "plot",
                "aggregateRating",
                "voteCount",
                "primaryTitle"
            ]
        )
        val onSuccess: (
            originCountries: String,
            primaryImageUrl: String,
            genres: String,
            plot: String,
            aggregateRating: String,
            voteCount: String,
            primaryTitle: String
        ) -> Unit,

        @NativeActionEvent(
            then = Then.FAILURE,
            dataBinding = ["errorMessage"]
        )
        val onFailure: (String) -> Unit
    )

    @NativeActionFunction
    fun invoke(parameters: Parameters) {
        if (parameters.detailJson.isBlank()) {
            parameters.onFailure("Detail JSON is required")
            return
        }

        try {
            val titleDetail = json.decodeFromString<TitleDetail>(parameters.detailJson)

            val originCountries = json.encodeToString(titleDetail.originCountries)
            val primaryImageUrl = titleDetail.primaryImage?.url.orEmpty()
            val genres = json.encodeToString(titleDetail.genres)
            val plot = titleDetail.plot.orEmpty()
            val aggregateRating = titleDetail.rating?.aggregateRating?.toString().orEmpty()
            val voteCount = titleDetail.rating?.voteCount?.toString().orEmpty()
            val primaryTitle = titleDetail.primaryTitle.orEmpty()

            parameters.onSuccess(
                originCountries,
                primaryImageUrl,
                genres,
                plot,
                aggregateRating,
                voteCount,
                primaryTitle
            )
        } catch (e: Exception) {
            parameters.onFailure(e.message ?: "Failed to parse title detail JSON")
        }
    }
}
