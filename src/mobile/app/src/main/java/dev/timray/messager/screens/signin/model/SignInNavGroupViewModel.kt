package dev.timray.messager.screens.signin.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.components.alerts.ErrorAlertState
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.navigation.NavigationViewModel
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.SignInGroupKey
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.services.account.AuthenticationTokensStore
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class SignInState(
    val email: String = "",
)

@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
@SingleIn(ViewModelScope::class)
class SignInNavGroupViewModel(
    appStateProvider: AppStateProvider,
    screenSet: Set<ScreenView<SignInGroupKey>>,
    navigator: Navigator<SignInGroupKey>,
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val tokensStore: AuthenticationTokensStore,
) : NavigationViewModel<SignInGroupKey>(
        appStateProvider,
        screenSet,
        navigator,
        viewModelScope,
    ) {
    val state: StateFlow<SignInState>
        field = MutableStateFlow(SignInState())
    val errorState: StateFlow<ErrorAlertState>
        field = MutableStateFlow(ErrorAlertState())

    fun handle(intent: SignInNavGroupIntent) {
        when (intent) {
            SignInNavGroupIntent.DismissError -> {
                errorState.update { ErrorAlertState() }
            }

            is SignInNavGroupIntent.SetTokens -> {
                tokensStore.storeTokens(intent.dto.accessToken, intent.dto.refreshToken)
            }

            is SignInNavGroupIntent.UpdateEmail -> {
                state.update { current -> current.copy(email = intent.email) }
            }
        }
    }
}

@Composable
fun SignInNavGroupViewModel.getCurrentEmail(): String {
    val currentState by state.collectAsStateWithLifecycle()

    return currentState.email
}
