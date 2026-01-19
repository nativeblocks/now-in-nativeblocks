package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionData
import io.nativeblocks.compiler.type.NativeActionEvent
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.compiler.type.Then
import io.nativeblocks.nativeblocks.popcorn.network.RestApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@NativeAction(
    keyType = "POPCORN_GET_INTERESTS",
    name = "Get Interests",
    description = "Fetches all available genres/interests from IMDB API",
    version = 1,
    versionName = "1"
)
class GetInterestsAction(
    private val restApi: RestApi,
    private val json: Json
) {

    @NativeActionParameter
    data class Parameters(
        @NativeActionData(description = "JSON array of interests/genres")
        val interestsJson: String = "",

        @NativeActionData(description = "Error message if request fails")
        val errorMessage: String = "",

        @NativeActionEvent(
            then = Then.SUCCESS,
            dataBinding = ["interestsJson"]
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
        restApi.getInterests()
            .onSuccess { interests ->
                val interestsJson = json.encodeToString(interests)
                parameters.onSuccess(interestsJson)
            }
            .onFailure { error ->
                parameters.onFailure(error.message ?: "Unknown error")
            }
    }
}
