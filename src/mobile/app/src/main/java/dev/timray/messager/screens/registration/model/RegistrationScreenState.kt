package dev.timray.messager.model.auth

import dev.timray.messager.core.accounts.RegistrationStage

data class RegistrationScreenState(
    val activeStage: RegistrationStage = RegistrationStage.Identity,
    val email: String? = null,
    val emailError: String? =
        if (email.isNullOrEmpty()) "Email is required." else null,
    val password: String? = null,
    val passwordError: String? = null,
    val repeatedPassword: String? = null,
    val repeatedPasswordError: String? = null,
    val errorMessage: String? = null,
    val validationState: PasswordValidationState = PasswordValidationState.Empty,
) {
    val hasEmailError get() = emailError != null
    val hasPasswordError get() = validationState.hasPasswordError
}
