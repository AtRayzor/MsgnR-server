package dev.timray.messager.screens.signin.model

sealed interface SignInCredentialsIntent {
    object GoBack : SignInCredentialsIntent

    data class UpdatePassword(
        val password: String,
    ) : SignInCredentialsIntent

    data class Submit(
        val email: String,
    ) : SignInCredentialsIntent
}
