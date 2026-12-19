package dev.timray.messager.model.auth

data class PasswordValidationState(
    val hasUppercase: Boolean = false,
    val hasLowerCase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecialChar: Boolean = false,
    val hasValidLength: Boolean = false,
    val hasNoInvalidChars: Boolean = false,
    val passwordsMatch: Boolean = false
) {
    val hasPasswordError: Boolean
        get() = !hasUppercase
                    || !hasLowerCase
                    || !hasDigit
                    || !hasSpecialChar
                    || !hasValidLength
                    || !hasNoInvalidChars
    val isValid get() = !hasPasswordError && passwordsMatch
}

data class RegistrationIdentityState(
    val email: String?,
    val emailError: String?,
    val hasEmailError: Boolean
)
