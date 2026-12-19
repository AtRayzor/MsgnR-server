package dev.timray.messager.model.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dev.timray.messager.components.alerts.ErrorAlertState
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.navigation.NavigationViewModel
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.screens.registration.model.RegistrationGroupIntent
import dev.timray.messager.screens.registration.model.RegistrationGroupNavigator
import dev.timray.messager.services.AppMessageSource
import dev.timray.messager.services.ErrorMessage
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.subscribe
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationErrorState(
    val hasEmailFieldError: Boolean,
    val hasPasswordError: Boolean,
    val errorMessage: String? = null,
)

@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class RegistrationGroupScreenViewModel(
    appStateProvider: AppStateProvider,
    screenSet: Set<ScreenView<RegistrationGroupKey>>,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    @RegistrationGroupNavigator navigator: Navigator<RegistrationGroupKey>,
    @DefaultCoroutineDispatcher dispatcher: CoroutineDispatcher,
    private val appMessageSource: AppMessageSource,
) : NavigationViewModel<RegistrationGroupKey>(
        appStateProvider,
        screenSet,
        navigator,
        viewModelScope,
    ) {
    val state: StateFlow<RegistrationScreenState>
        field = MutableStateFlow(RegistrationScreenState())

    val errorState: StateFlow<ErrorAlertState>
        field = MutableStateFlow(ErrorAlertState())

    init {
        viewModelScope.launch(dispatcher) {
            appMessageSource
                .subscribe<ErrorMessage>(RegistrationGroupKey)
                .collect { message ->
                    errorState.update {
                        ErrorAlertState(
                            message = message,
                            open = true,
                        )
                    }
                }
        }
    }

    fun handle(intent: RegistrationGroupIntent) {
        when (intent) {
            is RegistrationGroupIntent.UpdateCredentials -> {
                state.update { current ->
                    current.copy(
                        password = intent.password,
                        repeatedPassword = intent.repeatedPassword,
                    )
                }
            }

            is RegistrationGroupIntent.UpdateEmail -> {
                state.update { current -> current.copy(email = intent.email, emailError = null) }
            }

            RegistrationGroupIntent.DismissError -> {
                errorState.update { ErrorAlertState() }
            }
        }
    }

    override fun onCleared() {
        appMessageSource.unsubscribe(RegistrationGroupKey)
    }
}

@Composable
fun RegistrationGroupScreenViewModel.getCurrentEmail(): String {
    val currentState by state.collectAsStateWithLifecycle()

    return currentState.email ?: error("The email was not stored")
}
