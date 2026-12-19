package dev.timray.messager.model.auth

data class RegistrationPasswordState(
    val password: String?,
    val passwordError: String?,
    val repeatedPassword: String?,
    val repeatedPasswordError: String?,
    val isValid: Boolean = false,
    val validationState: PasswordValidationState
) {
    val passwordFieldHasError: Boolean get() = !passwordError.isNullOrEmpty()
    val repeatedPasswordFieldHasError: Boolean get() = !repeatedPasswordError.isNullOrEmpty()
}

