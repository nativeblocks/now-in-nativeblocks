package io.nativeblocks.nativeblocks.popcorn.navigation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

object NavigationManager {
    private val _navigationEvents = Channel<NavigationEvent>(Channel.BUFFERED)
    val navigationEvents = _navigationEvents.receiveAsFlow()

    fun navigateToDetail(titleId: String) {
        _navigationEvents.trySend(NavigationEvent.NavigateToDetail(titleId))
    }

    fun goBack() {
        _navigationEvents.trySend(NavigationEvent.GoBack)
    }
}
