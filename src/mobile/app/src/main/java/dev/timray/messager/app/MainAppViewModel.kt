package dev.timray.messager.app

import androidx.lifecycle.ViewModel
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.NavigationViewModel
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineScope

@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class MainAppViewModel(
    appStateProvider: AppStateProvider,
    screenSet: Set<ScreenView<AppGroupKey>>,
    @AppGroupNavigator navigator: Navigator<AppGroupKey>,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
) : NavigationViewModel<AppGroupKey>(appStateProvider, screenSet, navigator, viewModelScope) {
    init {
    }
}
