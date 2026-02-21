package dev.timray.messager.screens.auth.registration

import dev.timray.messager.domains.accounts.RegistrationStage


data class RegistrationScreenState(
    val activeStage: RegistrationStage,
    val email: String? = null,
    val emailError: String? = null,
    val password: String? = null,
    val passwordError: String? = null,
    val repeatedPassword: String? = null,
    val repeatedPasswordError: String? = null,
    val errorMessage: String? = null,
    val validationState: PasswordValidationState = PasswordValidationState(),
) {
    val hasEmailError get() = emailError != null
    val hasPasswordError get() = passwordError != null
}