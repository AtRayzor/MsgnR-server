package dev.timray.messager.screens.auth.registration

data class RegistrationPasswordState(
    val password: String?,
    val passwordError: String?,
    val repeatedPassword: String?,
    val repeatedPasswordError: String?,
    val hasPasswordError: Boolean,
    val hasUppercase: Boolean = false,
    val hasLowerCase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecialChar: Boolean = false,
    val hasValidLength: Boolean = false,
    val hasNoInvalidChars: Boolean = false,
    val passwordsMatch: Boolean = false,
    val isValid: Boolean = false
)