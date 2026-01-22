package io.nativeblocks.nativeblocks.popcorn.action

import io.nativeblocks.compiler.type.NativeAction
import io.nativeblocks.compiler.type.NativeActionFunction
import io.nativeblocks.compiler.type.NativeActionParameter
import io.nativeblocks.nativeblocks.popcorn.navigation.NavigationManager

@NativeAction(
    keyType = "POPCORN_GO_BACK",
    name = "Go Back",
    description = "Navigates back to the previous screen",
    version = 1,
    versionName = "1"
)
class GoBackAction {

    @NativeActionParameter
    data class Parameters(val unit: Unit = Unit)

    @NativeActionFunction
    fun invoke(parameters: Parameters) {
        NavigationManager.goBack()
    }
}
