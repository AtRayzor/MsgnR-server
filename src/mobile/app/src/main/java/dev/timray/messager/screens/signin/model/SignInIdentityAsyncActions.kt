package dev.timray.messager.screens.signin.model

sealed interface SignInIdentityAsyncActions {
    data class UpdateEmail(
        val email: String,
    ) : SignInIdentityAsyncActions

    object GoToNext : SignInIdentityAsyncActions
}
