package dev.timray.messager.screens.signin.model

data class SignInCredentialsState(
    val password: String = "",
    val passwordError: String? = null,
)

val SignInCredentialsState.hasPasswordError: Boolean
    get() = passwordError != null

fun SignInCredentialsState.updatePassword(value: String): SignInCredentialsState =
    copy(password = value, passwordError = updatePasswordErrorMessage(value))

private const val PASSWORD_REQUIRED_ERROR_MESSAGE = "Password is required"

private fun updatePasswordErrorMessage(value: String): String? =
    when {
        value.isEmpty() -> PASSWORD_REQUIRED_ERROR_MESSAGE
        else -> null
    }
