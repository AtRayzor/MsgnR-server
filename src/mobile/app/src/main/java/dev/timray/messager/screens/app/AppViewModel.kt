package dev.timray.messager.screens.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.navigation.Location
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.destinations.AppNavDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppState(val location: Location<*,*>? = null)

@HiltViewModel
class AppViewModel @Inject constructor(navigator: Navigator) : ViewModel() {
    private val _state = MutableStateFlow(AppState())
    val state = _state.asStateFlow()



}