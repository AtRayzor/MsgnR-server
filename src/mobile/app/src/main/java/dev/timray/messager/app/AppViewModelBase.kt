package dev.timray.messager.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.AppStateProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn

abstract class AppViewModelBase(
    appStateProvider: AppStateProvider,
    viewModelScope: CoroutineScope,
) : ViewModel(viewModelScope = viewModelScope) {
    val appState =
        appStateProvider
            .stateFlow
            .distinctUntilChanged()
            .stateIn(viewModelScope, started = SharingStarted.Lazily, AppState.Loading())
}
