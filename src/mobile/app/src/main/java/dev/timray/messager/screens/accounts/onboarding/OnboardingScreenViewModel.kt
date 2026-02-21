package dev.timray.messager.screens.accounts.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import javax.inject.Inject

internal data class OnboardingScreenState(
    val givenName: String = "",
    val givenNameError: String? = null,
    val familyName: String = "",
    val familyNameError: String? = null,
    val displayName: String = "",
    val autoDisplayName: Boolean = true,
    val displayNameError: String? = null,
    val phoneNumber: String = "",
    val phoneNumberError: String? = null,
    val birthdate: LocalDate? = null,
    val birthdateError: String? = null,
    val errorMessage: String? = null,
) {
    val givenNameHasError get() = !givenNameError.isNullOrEmpty()
    val familyNameHasError get() = !familyNameError.isNullOrEmpty()
    val displayNameHasError get() = !displayNameError.isNullOrEmpty()
    val phoneNumberHasError get() = !phoneNumberError.isNullOrEmpty()
    val birthdateHasError get() = !birthdateError.isNullOrEmpty()
}


fun <T> generateIsRequiredError(fieldName: String, field: T?) =
    if ((field is String && field.isEmpty()) || field != null) "$fieldName is required." else null

@HiltViewModel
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
            val errorMessage = if (autoDisplayName) "Last name is required." else it.familyName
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
}