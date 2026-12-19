package dev.timray.messager.model.auth

enum class PasswordMatchState {
    NONE,
    MATCHES,
    DOES_NOT_MATCH,
}

sealed interface PasswordValidationState {
    val isValid: Boolean
    val hasPasswordError: Boolean

    object Empty : PasswordValidationState {
        override val isValid: Boolean
            get() = false

        override val hasPasswordError: Boolean
            get() = false
    }

    data class Content(
        val hasUppercase: Boolean = false,
        val hasLowerCase: Boolean = false,
        val hasDigit: Boolean = false,
        val hasSpecialChar: Boolean = false,
        val hasValidLength: Boolean = false,
        val hasNoInvalidChars: Boolean = false,
        val passwordsMatch: Boolean = false,
    ) : PasswordValidationState {
        override val hasPasswordError: Boolean
            get() =
                !hasUppercase ||
                    !hasLowerCase ||
                    !hasDigit ||
                    !hasSpecialChar ||
                    !hasValidLength ||
                    !hasNoInvalidChars
        override val isValid get() = !hasPasswordError && passwordsMatch
    }
}

private val hasValidLengthRegex = Regex("^.{8,25}$")
private val hasUppercaseRegex = Regex("^.*[A-Z].*$")
private val hasLowercaseRegex = Regex("^.*[a-z].*$")
private val hasDigitRegex = Regex("^.*\\d.*$")
private val hasSpecialCharRegex = Regex("^.*[^\\s\\d\\p{L}].*$")
private val hasNoInvalidCharsRegex = Regex("^\\S*$")

fun validatePassword(
    password: String,
    repeatedPassword: String,
) = when {
    password.isEmpty() -> {
        PasswordValidationState.Empty
    }

    else -> {
        PasswordValidationState.Content(
            passwordsMatch = password == repeatedPassword,
            hasUppercase = hasUppercaseRegex.matches(password),
            hasLowerCase = hasLowercaseRegex.matches(password),
            hasDigit = hasDigitRegex.matches(password),
            hasSpecialChar = hasSpecialCharRegex.matches(password),
            hasValidLength = hasValidLengthRegex.matches(password),
            hasNoInvalidChars = hasNoInvalidCharsRegex.matches(password),
        )
    }
}

val PasswordValidationState.passwordMatchState
    get() =
        when (this) {
            is PasswordValidationState.Content -> {
                if (passwordsMatch) {
                    PasswordMatchState.MATCHES
                } else {
                    PasswordMatchState.DOES_NOT_MATCH
                }
            }

            PasswordValidationState.Empty -> {
                PasswordMatchState.NONE
            }
        }
