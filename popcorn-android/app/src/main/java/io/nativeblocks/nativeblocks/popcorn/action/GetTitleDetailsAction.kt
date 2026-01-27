package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionData
import io.nativeblocks.compiler.type.NativeActionEvent
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.compiler.type.Then
import io.nativeblocks.nativeblocks.popcorn.mapper.withSafeImage
import io.nativeblocks.nativeblocks.popcorn.repository.MovieRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@NativeAction(
    keyType = "POPCORN_GET_TITLE_DETAILS",
    name = "Get Title Details",
    description = "Fetches detailed information about a title using its IMDB ID",
    version = 1,
    versionName = "1"
)
class GetTitleDetailsAction(
    private val repository: MovieRepository,
    private val json: Json
) {

    @NativeActionParameter
    data class Parameters(
        @NativeActionData(description = "IMDB title ID (e.g., tt1234567)")
        val titleId: String,

        @NativeActionData(description = "JSON object with title details")
        val titleDetailJson: String = "",

        @NativeActionData(description = "Error message if request fails")
        val errorMessage: String = "",

        @NativeActionEvent(
            then = Then.SUCCESS,
            dataBinding = ["titleDetailJson"]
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
        if (parameters.titleId.isBlank()) {
            parameters.onFailure("Title ID is required")
            return
        }

        repository.getTitleDetails(parameters.titleId)
            .collect { result ->
                result.onSuccess { titleDetail ->
                    val titleDetailJson = json.encodeToString(titleDetail.withSafeImage())
                    parameters.onSuccess(titleDetailJson)
                }.onFailure { error ->
                    parameters.onFailure(error.message ?: "Unknown error")
                }
            }
    }
}
