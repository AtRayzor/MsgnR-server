package dev.timray.messager.model.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.app.InjectableDispatchers
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.services.PreferencesManager
import dev.timray.messager.services.PreferencesManagerImpl
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SettingsUserState(
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
)

data class SettingsState(
    val userState: SettingsUserState = SettingsUserState(),
)

@HiltViewModel(assistedFactory = PreferencesViewModel.Factory::class)
class PreferencesViewModel
    @AssistedInject
    constructor(
        @Assisted("key") key: AppNavEntryGroup.SettingsNavEntryGroup,
        private val userManager: UserManager,
        preferencesManager: PreferencesManagerImpl,
        private val dispatchers: InjectableDispatchers,
    ) : ViewModel(),
        PreferencesManager by preferencesManager {
        private val _state = MutableStateFlow(SettingsState())
        val state: StateFlow<SettingsState> get() = _state

        init {
            viewModelScope.launch { listenToProfileFlow() }
        }

        fun signOut() {
            viewModelScope.launch(dispatchers.default) {
                userManager.signOut()
            }
        }

        private suspend fun listenToProfileFlow() {
            /*profileService.profileStateFlow.collect { profile ->
                _state.update {
                    it.copy(
                        userState =
                            SettingsUserState(
                                name = "${profile.givenName} ${profile.familyName}",
                                email = profile.email,
                                phoneNumber = profile.phoneNumber,
                            ),
                    )
                }
            }*/
        }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: AppNavEntryGroup.SettingsNavEntryGroup,
            ): PreferencesViewModel
        }
    }
