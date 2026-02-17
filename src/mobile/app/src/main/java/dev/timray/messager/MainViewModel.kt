package dev.timray.messager

import androidx.collection.longSetOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.data.repositories.RepositoryResponse
import dev.timray.messager.data.repositories.UserRepository
import dev.timray.messager.domains.accounts.UserInfo
import dev.timray.messager.navigation.Section
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class MainAppState {
    object Loading : MainAppState()
    object Error : MainAppState()
    data class Loaded(val backstack: List<Section>, val accountState: AccountState) : MainAppState()
}


sealed class AccountState {
    object SignedOut : AccountState()
    data class SignedIn(val userInfo: UserInfo, val accessToken: String) : AccountState()
}

@HiltViewModel
class MainViewModel @Inject constructor(private val userRepository: UserRepository) : ViewModel() {

    private val _state: MutableStateFlow<MainAppState> = MutableStateFlow(MainAppState.Loading)
    val state: StateFlow<MainAppState> get() = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val currentState = _state.value

            if (currentState is MainAppState.Loaded) {
                return@launch
            }

            val refreshResponse = userRepository.refreshTokens()
            when (val response = userRepository.getUserInfo()) {
                is RepositoryResponse.Success -> {
                    when (refreshResponse) {
                        is RepositoryResponse.Success -> {
                            val userInfo = UserInfo(
                                response.data.displayName,
                                response.data.email,
                                response.data.resourceId,
                                response.data.accountStatus,
                                response.data.emailStatus
                            )

                            _state.value = MainAppState.Loaded(
                                accountState = AccountState.SignedIn(
                                    userInfo = userInfo,
                                    refreshResponse.data.accessToken
                                ), backstack = listOf(Section.App)
                            )
                        }

                        is RepositoryResponse.Error -> {
                            _state.value = MainAppState.Loaded(
                                accountState = AccountState.SignedOut,
                                backstack = listOf(Section.Welcome)
                            )
                        }
                    }

                }

                is RepositoryResponse.Error -> {

                    _state.value = MainAppState.Loaded(
                        accountState = AccountState.SignedOut,
                        backstack = listOf(Section.Welcome)
                    )
                }
            }

        }
    }

    fun navigateTo(section: Section) {
        val state = _state.value

        if (state !is MainAppState.Loaded) {
            return
        }

        _state.value = state.copy(backstack = state.backstack + section)
    }

    fun back() {
        val state = _state.value

        if (state !is MainAppState.Loaded) {
            return
        }

        _state.value = state.copy(backstack = state.backstack.dropLast(1))
    }

}
