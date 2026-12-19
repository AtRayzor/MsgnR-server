package dev.timray.messager.navigation

import androidx.lifecycle.viewModelScope
import dev.timray.messager.app.AppViewModelBase
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.services.state.AppStateProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

abstract class NavigationViewModel<K : GroupKey>(
    appStateProvider: AppStateProvider,
    val screenSet: Set<ScreenView<K>>,
    val navigator: Navigator<K>,
    viewModelScope: CoroutineScope,
) : AppViewModelBase(appStateProvider, viewModelScope) {
    val navigationState =
        navigator.navigationStateFlow.stateIn(
            viewModelScope,
            started = SharingStarted.Lazily,
            navigator.getInitialState(),
        )
}
