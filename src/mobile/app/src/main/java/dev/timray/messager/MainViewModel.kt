package dev.timray.messager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.MainAppState.Loaded
import dev.timray.messager.MainAppState.Loading
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus
import dev.timray.messager.domains.accounts.RegistrationStage
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.BackstackAction
import dev.timray.messager.navigation.MainNavigator
import dev.timray.messager.navigation.Screen
import dev.timray.messager.navigation.Screen.Account
import dev.timray.messager.screens.auth.AuthScreen
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject

sealed class MainAppState {
    object Initial : MainAppState()
    object Loading : MainAppState()
    object Error : MainAppState()
    data class Loaded(val backstack: List<Screen>, val accountState: AccountState) : MainAppState()
}


sealed class AccountState {
    object SignedOut : AccountState()
    data class SignedIn(val userInfo: UserInfo, val accessToken: String) : AccountState()
}

val mutex = Mutex()

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userManager: UserManager,
    val navigator: MainNavigator
) : ViewModel() {


    private val _state: MutableStateFlow<MainAppState> = MutableStateFlow(Loading)
    val state: StateFlow<MainAppState> get() = _state.asStateFlow()

    init {
        navigator.subscribe { currentLocation, _ ->

            userManager.whenNotAuthenticated {
                when (currentLocation) {
                    Screen.App, is Screen.Account -> navigator.navigate(
                        BackstackAction.ReplaceWith(
                            Screen.Welcome
                        )
                    )

                    else -> {}
                }
            }

            userManager.whenAuthenticated { user ->
                when (currentLocation) {
                    Screen.Welcome, is Screen.Auth -> {
                        when (user.userInfo.emailStatus) {
                            EmailStatus.Unverified, EmailStatus.Modified -> return@whenAuthenticated navigator.navigate(
                                BackstackAction.ReplaceWith(Screen.Account.AccountVerification)
                            )

                            else -> {}
                        }

                        val screen = when (user.userInfo.accountStatus) {
                            AccountStatus.Created -> Account.Onboarding
                            AccountStatus.Active -> Screen.App
                            AccountStatus.Suspended -> Screen.Account.AccountSuspended
                        }

                        navigator.navigate(BackstackAction.ReplaceWith(screen))
                    }

                    else -> {}
                }

            }

            _state.update {
                if (it is MainAppState.Loaded) it.copy(backstack = navigator.backstack) else it
            }
        }

        userManager.subscribe {
            navigator.navigate(BackstackAction.ReplaceWith(Screen.Welcome))
        }

        viewModelScope.launch {
            loadInitialState()
        }
    }


    suspend fun loadInitialState() {
        _state.value = Loading

        val userState = userManager.initializeUserState()


        _state.value =
            Loaded(backstack = navigator.backstack, accountState = userState)
        navigator.navigate(BackstackAction.ReplaceWith(Screen.Welcome))
    }
}
