package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.app.MainAppState
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.AccountBackStackKey
import dev.timray.messager.navigation.AppBackStackKey
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.PublicBackStackKey
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.AccountNavDestination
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

                    val (location, restricted) = when (val userInfo = accountState.userInfo) {
                        is UserInfo.NotOnboarded if userInfo.emailStatus != EmailStatus.Verified
                            -> (AccountBackStackKey
                                to AccountNavDestination.AccountVerificationNavDestination
                                to listOf(AppBackStackKey))


                        is UserInfo.NotOnboarded if userInfo.accountStatus == AccountStatus.Suspended
                            -> (AccountBackStackKey
                                to AccountNavDestination.AccountSuspendedNavDestination
                                to listOf(AppBackStackKey))

                        is UserInfo.NotOnboarded -> (AccountBackStackKey
                                to AccountNavDestination.OnboardingNavDestination
                                to listOf(AppBackStackKey))

                        is UserInfo.Onboarded -> (AppBackStackKey
                                to AppNavDestination.ChatList(userInfo.resourceId)
                                to listOf())
                    }
                    val (backStackKey, destination) = location


                    navigator.setStartLocation(backStackKey, destination)
                    navigator.disallowRoutes {
                        listOf(
                            PublicBackStackKey,
                            SignInBackStackKey,
                            RegistrationBackStackKey,
                        ) + restricted
                    }
                }
            }
            _state.update { it.copy(accountState = accountState) }
            navigator.navigate { goToStart() }
        }

        viewModelScope.launch {
            userManager.loadUserState()
        }

        viewModelScope.launch {
            navigator.navStateFlow.collect { navState ->
                _state.update { it.copy(navigationState = navState) }
            }
        }
    }
}

