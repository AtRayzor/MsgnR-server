package dev.timray.messager.screens.signin.model

data class SignInIdentityState(
    val email: String = "",
    val emailError: String? = updateEmailErrorMessage(email),
)

val SignInIdentityState.hasEmailError: Boolean
    get() = emailError != null

fun SignInIdentityState.updateEmail(value: String) =
    copy(email = value, emailError = updateEmailErrorMessage(value))

private fun updateEmailErrorMessage(value: String): String? =
    when {
        value.isEmpty() -> EMAIL_REQUIRED_ERROR_MESSAGE
        else -> null
    }

private const val EMAIL_REQUIRED_ERROR_MESSAGE = "Email is required."
