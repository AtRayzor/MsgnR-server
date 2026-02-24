package dev.timray.messager.screens.auth.signin

data class SignInPasswordState(
    val password: String,
    val passwordError: String?,
    val errorMessage: String?
) {
    val isError get() = passwordError != null
}