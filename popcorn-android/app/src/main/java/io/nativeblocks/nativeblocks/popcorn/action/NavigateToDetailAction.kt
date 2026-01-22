package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionData
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.nativeblocks.popcorn.navigation.NavigationManager

@NativeAction(
    keyType = "POPCORN_NAVIGATE_TO_DETAIL",
    name = "Navigate To Detail",
    description = "Navigates to the detail page for a specific title",
    version = 1,
    versionName = "1"
)
class NavigateToDetailAction {

    @NativeActionParameter
    data class Parameters(
        @NativeActionData(description = "IMDB title ID to navigate to")
        val titleId: String
    )

    @NativeActionFunction
    fun invoke(parameters: Parameters) {
        if (parameters.titleId.isBlank()) {
            return
        }
        NavigationManager.navigateToDetail(parameters.titleId)
    }
}
