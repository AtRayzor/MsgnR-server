package dev.timray.messager.screens.registration.model

import dev.timray.messager.model.auth.PasswordValidationState
import dev.timray.messager.model.auth.passwordMatchState

data class RegistrationCredentialsState(
    val password: String = "",
    val repeatedPassword: String = "",
    val validation: PasswordValidationState = PasswordValidationState.Empty,
) {
    val hasPasswordError
        get() = validation.hasPasswordError

    val passwordMatchStatus
        get() = validation.passwordMatchState
}

fun RegistrationCredentialsState.getPasswordError() =
    when (validation) {
        is PasswordValidationState.Content -> null
        PasswordValidationState.Empty -> "Password is required."
    }

val RegistrationCredentialsState.isValid
    get() = validation.isValid
