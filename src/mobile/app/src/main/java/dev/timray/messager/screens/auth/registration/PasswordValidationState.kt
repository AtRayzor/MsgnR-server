package dev.timray.messager.screens.auth.registration

data class PasswordValidationState(
    val hasUppercase: Boolean = false,
    val hasLowerCase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecialChar: Boolean = false,
    val hasValidLength: Boolean = false,
    val hasNoInvalidChars: Boolean = false,
    val passwordsMatch: Boolean = false
) {
    val isValid =
        hasUppercase && hasLowerCase && hasDigit && hasSpecialChar && hasValidLength && hasNoInvalidChars && passwordsMatch
}