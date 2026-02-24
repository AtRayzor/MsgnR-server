package dev.timray.messager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.AccountBackStackKey
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.NavigationState
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.PublicBackStackKey
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.navigation.destinations.PublicNavDestination
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainAppState(
    val navigationState: NavigationState = NavigationState(),
    val accountState: AccountState = AccountState.SignedOut
)

sealed class AccountState {
    object SignedOut : AccountState()
    data class SignedIn(val userInfo: UserInfo, val accessToken: String) : AccountState()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userManager: UserManager,
    val navigator: Navigator
) : ViewModel() {


    private val _state: MutableStateFlow<MainAppState> = MutableStateFlow(MainAppState())
    val state: StateFlow<MainAppState> get() = _state.asStateFlow()

    init {
        userManager.subscribe { accountState ->
            when (accountState) {
                AccountState.SignedOut -> {
                    navigator.setStartLocation(
                        PublicBackStackKey,
                        PublicNavDestination.Welcome
                    )

                    navigator.disallowRoutes(AccountBackStackKey, AppBackStackKey)
                }

                is AccountState.SignedIn -> {
                    navigator.setStartLocation(
                        AppBackStackKey,
                        AppNavDestination
                    )

                    navigator.disallowRoutes(
                        PublicBackStackKey,
                        SignInBackStackKey,
                        RegistrationBackStackKey
                    )
                }
            }
            _state.update { it.copy(accountState = accountState) }
            navigator.navigate { goToStart() }
        }

        viewModelScope.launch {
            userManager.loadUserState()
        }

        viewModelScope.launch {
            navigator.channel.receiveAsFlow().collect { navState ->
                _state.update { it.copy(navigationState = navState) }
            }
        }
    }
}
