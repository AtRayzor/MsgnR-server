package dev.timray.messager.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val userManager: UserManager,
        val navigator: Navigator,
        dispatchers: InjectableDispatchers,
    ) : ViewModel() {
        private val _state: MutableStateFlow<MainAppState> = MutableStateFlow(MainAppState())
        val state: StateFlow<MainAppState> get() = _state.asStateFlow()

        init {
            viewModelScope.launch(Dispatchers.Default) {
                launch(dispatchers.default) {
                    navigator.navStateFlow.collect { navState ->
                        _state.update { it.copy(navigationState = navState) }
                    }
                }
            }
        }
    }
