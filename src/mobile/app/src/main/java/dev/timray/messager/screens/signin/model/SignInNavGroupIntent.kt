package dev.timray.messager.screens.signin.model

import dev.timray.messager.services.remote.data.dtos.accounts.SignInResponseDto

sealed interface SignInNavGroupIntent {
    data class SetTokens(
        val dto: SignInResponseDto,
    ) : SignInNavGroupIntent

    data class UpdateEmail(
        val email: String,
    ) : SignInNavGroupIntent

    object DismissError : SignInNavGroupIntent
}
