package dev.timray.messager.screens.auth.signin

data class SignInIdentityState(
    val email: String,
    val emailError: String?,
    val errorMessage: String?
) {
    val isError get() = emailError != null
}