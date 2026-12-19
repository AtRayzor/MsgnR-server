package dev.timray.messager.model.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.data.remote.dtos.accounts.UpdateEmailDto
import dev.timray.messager.data.remote.dtos.accounts.UpdatePasswordDto
import dev.timray.messager.data.repositories.LocalUserRepository
import dev.timray.messager.di.ViewModelCoroutineScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.SettingsNavDestinationKey
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UpdateFieldState(
    val initial: String = "",
    val updated: String = "",
) {
    val current get() = updated.ifEmpty { initial }
    val isUpdated get() = updated.isNotEmpty()

    fun update(updated: String) = copy(updated = updated)
}

data class UpdateProfileState(
    val givenName: UpdateFieldState = UpdateFieldState(),
    val familyName: UpdateFieldState = UpdateFieldState(),
    val displayName: UpdateFieldState = UpdateFieldState(),
    val phoneNumber: UpdateFieldState = UpdateFieldState(),
) {
    val isUpdated
        get() =
            givenName.isUpdated || familyName.isUpdated || displayName.isUpdated
}

private fun LocalUserProfileQueryDto.toState() =
    UpdateProfileState(
        givenName = UpdateFieldState(initial = givenName),
        familyName = UpdateFieldState(initial = familyName),
        displayName = UpdateFieldState(initial = displayName),
        phoneNumber = UpdateFieldState(initial = phoneNumber ?: ""),
    )

@HiltViewModel(assistedFactory = ProfileViewModel.Factory::class)
class ProfileViewModel
    @AssistedInject
    constructor(
        @ViewModelCoroutineScope coroutineScope: CoroutineScope,
        @Assisted("key") private val key: AppNavEntryGroup.SettingsNavEntryGroup,
        private val userRepository: LocalUserRepository,
    ) : ViewModel() {
        val state =
            with(coroutineScope) {
                userRepository
                    .queryUserProfileAsFlow()
                    .map { dto -> dto.toState() }
                    .stateIn(coroutineScope, started = SharingStarted.Lazily, initialValue = UpdateUserCredentialsState())
            }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: AppNavEntryGroup.SettingsNavEntryGroup,
            ): ProfileViewModel
        }
    }

@HiltViewModel(assistedFactory = UpdateProfileViewModel.Factory::class)
class UpdateProfileViewModel
    @AssistedInject
    constructor(
        @ViewModelCoroutineScope coroutineScope: CoroutineScope,
        @Assisted("key") private val key: SettingsNavDestinationKey,
        private val userRepository: LocalUserRepository,
    ) : ViewModel() {
        val state =
            with(coroutineScope) {
                userRepository
                    .queryUserProfileAsFlow()
                    .map { dto -> dto.toState() }
                    .stateIn(coroutineScope, started = SharingStarted.Lazily, initialValue = UpdateUserCredentialsState())
            }

        init {
            viewModelScope.launch {
                profileService.profileStateFlow.collect { profileState ->
                    _state.update {
                        it.copy(
                            givenName = it.givenName.copy(initial = profileState.givenName),
                            familyName = it.familyName.copy(initial = profileState.familyName),
                            displayName = it.displayName.copy(initial = profileState.displayName),
                            phoneNumber = it.phoneNumber.copy(initial = profileState.phoneNumber),
                        )
                    }
                }
            }
        }

        fun updateName(
            givenName: String,
            familyName: String,
        ) = _state.update {
            it.copy(
                givenName = it.givenName.update(givenName),
                familyName = it.familyName.update(familyName),
            )
        }

        fun updateDisplayName(displayName: String) = _state.update { it.copy(displayName = it.displayName.update(displayName)) }

        fun updatePhoneNumber(phoneNumber: String) =
            _state.update {
                it.copy(displayName = it.phoneNumber.update(phoneNumber))
            }

        fun submit() {
            viewModelScope.launch {
                _state.value.let {
                    userManager.updateProfile(
                        givenName = it.givenName.updated,
                        familyName = it.familyName.updated,
                        phoneNumber = it.phoneNumber.updated,
                        displayName = it.displayName.updated,
                    )
                }
            }
        }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: SettingsNavDestinationKey,
            ): UpdateProfileViewModel
        }
    }

data class UpdateUserCredentialsState(
    val email: UpdateFieldState = UpdateFieldState(),
    val password: String = "",
    val repeatedPassword: String = "",
)

@HiltViewModel(assistedFactory = UpdateCredentialsViewModel.Factory::class)
class UpdateCredentialsViewModel
    @AssistedInject
    constructor(
        @Assisted("key") private val key: SettingsNavDestinationKey,
        private val userManager: UserManager,
    ) : ViewModel() {
        private val _state = MutableStateFlow(UpdateUserCredentialsState())
        public val state: StateFlow<UpdateUserCredentialsState> get() = _state

        fun updatePassword(password: String) {
            _state.update { it.copy(password = password) }
        }

        fun updateRepeatedPassword(repeatedPassword: String) {
            _state.update { it.copy(repeatedPassword = repeatedPassword) }
        }

        fun updateEmail(email: String) {
            _state.update { it.copy(email = it.email.update(email)) }
        }

        fun submitPassword() {
            viewModelScope.launch {
                _state.value.let {
                    userManager.updateCredentials(
                        dto =
                            UpdatePasswordDto(
                                password = it.password,
                                repeatedPassword = it.repeatedPassword,
                            ),
                    )
                }
            }
        }

        fun submitEmail() {
            viewModelScope.launch {
                _state.value.let {
                    userManager.updateCredentials(
                        dto = UpdateEmailDto(it.email.updated),
                    )
                }
            }
        }

        @AssistedFactory
        interface Factory {
            fun create(
                @Assisted("key") key: SettingsNavDestinationKey,
            ): UpdateCredentialsViewModel
        }
    }
