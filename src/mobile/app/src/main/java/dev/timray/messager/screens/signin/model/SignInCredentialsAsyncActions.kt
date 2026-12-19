package dev.timray.messager.screens.signin.model

import dev.timray.messager.services.remote.data.dtos.accounts.SignInResponseDto

sealed interface SignInCredentialsAsyncActions {
    data class PassTokens(
        val dto: SignInResponseDto,
    ) : SignInCredentialsAsyncActions

    object GoBack : SignInCredentialsAsyncActions

    object GoToNext : SignInCredentialsAsyncActions
}
