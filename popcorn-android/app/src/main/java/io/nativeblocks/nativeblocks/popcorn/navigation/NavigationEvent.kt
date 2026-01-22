package io.nativeblocks.nativeblocks.popcorn.navigation

sealed class NavigationEvent {
    data class NavigateToDetail(val titleId: String) : NavigationEvent()
    data object GoBack : NavigationEvent()
}
