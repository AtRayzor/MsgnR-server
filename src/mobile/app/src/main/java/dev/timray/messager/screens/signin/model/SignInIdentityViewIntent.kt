package dev.timray.messager.screens.signin.model

sealed interface SignInIdentityViewIntent {
    data class UpdateEmail(
        val email: String,
    ) : SignInIdentityViewIntent

    object Submit : SignInIdentityViewIntent
}
