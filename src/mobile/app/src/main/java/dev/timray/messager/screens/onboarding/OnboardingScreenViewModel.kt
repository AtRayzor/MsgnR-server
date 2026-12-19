package dev.timray.messager.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.di.ViewModelMainCoroutineScope
import dev.timray.messager.model.IntentHandlerViewModelBase
import dev.timray.messager.services.local.data.dtos.LocalCreateProfileCommandDto
import dev.timray.messager.services.local.data.repositories.LocalUserRepository
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@ViewModelKey
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
@SingleIn(ViewModelScope::class)
internal class OnboardingScreenViewModel(
    @ViewModelMainCoroutineScope viewModelScope: CoroutineScope,
    private val appStateProvider: AppStateProvider,
    private val repository: LocalUserRepository,
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
) : IntentHandlerViewModelBase<OnboardingScreenState, OnboardingScreenIntent>(viewModelScope) {
    override val state: StateFlow<OnboardingScreenState>
        field = MutableStateFlow(OnboardingScreenState())

    private val resourceId: String
        get() =
            (appStateProvider.state.account as? AccountState.Authorized)?.resourceId
                ?: error("The app is not in an authorized state.")

    override fun handle(intent: OnboardingScreenIntent) {
        when (intent) {
            is OnboardingScreenIntent.UpdateDisplayName -> {
                state.update { current -> current.updateDisplayName(intent.displayName) }
            }

            is OnboardingScreenIntent.UpdateFamilyName -> {
                state.update { current -> current.updateFamilyName(intent.familyName) }
            }

            is OnboardingScreenIntent.UpdateGivenName -> {
                state.update { current -> current.updateGivenName(intent.givenName) }
            }

            is OnboardingScreenIntent.UpdatePhoneNumber -> {
                state.update { current -> current.updatePhoneNumber(intent.phoneNumber) }
            }

            is OnboardingScreenIntent.UpdateBirthdate -> {
                state.update { current -> current.updateBirthdate(intent.birthdate) }
            }

            OnboardingScreenIntent.Submit -> {
                viewModelScope.launch { submit() }
            }
        }
    }

    private suspend fun submit() =
        withContext(dispatcher) {
            val currentState = state.value

            val dto =
                LocalCreateProfileCommandDto(
                    resourceId = resourceId,
                    givenName = currentState.givenName,
                    familyName = currentState.familyName,
                    displayName = currentState.displayName,
                    birthdate = currentState.birthdate ?: return@withContext,
                    phoneNumber = currentState.phoneNumber,
                )

            repository.createProfile(dto)
        }
}

/*@HiltViewModel
internal class OnboardingScreenViewModel @Inject constructor(private val userManager: UserManager) :
    ViewModel() {
    private val _state = MutableStateFlow(OnboardingScreenState())
    val state = _state.asStateFlow()

    init {
        _state.update {
            it.copy(
                givenNameError = generateIsRequiredError("First name", it.givenName),
                familyNameError = generateIsRequiredError("Last name", it.familyName),
                displayNameError = generateIsRequiredError("Display name", it.displayName),
                birthdateError = generateIsRequiredError("Birthdate", it.birthdate),
                autoDisplayName = it.displayName.isEmpty()
            )
        }
    }

    fun updateGivenName(input: String) {
        val errorMessage = if (input.isEmpty()) "First name is required." else null

        _state.update {
            val updatedDisplayName = if (!it.autoDisplayName) it.displayName else input
            val updatedDisplayNameError = if (it.autoDisplayName && errorMessage != null)
                "Display name is required" else null

            it.copy(
                givenName = input,
                givenNameError = errorMessage,
                displayName = updatedDisplayName,
                displayNameError = updatedDisplayNameError
            )
        }
    }

    fun updateFamilyName(input: String) {
        val errorMessage = if (input.isEmpty()) "Last name is required." else null
        updateState { it.copy(familyName = input, familyNameError = errorMessage) }
    }

    fun updateDisplayName(input: String) {
        val autoDisplayName = input.isEmpty()
        updateState {
            val errorMessage = if (autoDisplayName) "Last name is required." else null
            it.copy(
                displayName = input,
                displayNameError = errorMessage,
                autoDisplayName = autoDisplayName
            )
        }
    }

    fun updatePhoneNumber(input: String) {
        val errorMessage = if (input.isEmpty()) "Last name is required." else null
        updateState { it.copy(phoneNumber = input, phoneNumberError = errorMessage) }
    }

    fun updateBirthdate(birthdate: LocalDate?) {
        updateState { it.copy(birthdate = birthdate) }
    }

    fun submit() {
        val currentState = getCurrentState()

        if (currentState.givenName.isEmpty()
            || currentState.familyName.isEmpty()
            || currentState.displayName.isEmpty()
            || currentState.phoneNumber.isEmpty()
            || currentState.birthdate == null
            || !currentState.givenNameError.isNullOrEmpty()
            || !currentState.familyNameError.isNullOrEmpty()
            || !currentState.displayNameError.isNullOrEmpty()
            || !currentState.phoneNumberError.isNullOrEmpty()
            || !currentState.birthdateError.isNullOrEmpty()
        ) {
            return
        }

        viewModelScope.launch {
            userManager.createProfile(
                givenName = currentState.givenName,
                familyName = currentState.familyName,
                displayName = currentState.displayName,
                phoneNumber = currentState.phoneNumber,
                birthdate = currentState.birthdate
            )
        }
    }

    private fun getCurrentState() = _state.value
    private fun updateState(callback: (OnboardingScreenState) -> OnboardingScreenState) {
        val currentState = getCurrentState()
        _state.value = callback(currentState)
    }
}*/
