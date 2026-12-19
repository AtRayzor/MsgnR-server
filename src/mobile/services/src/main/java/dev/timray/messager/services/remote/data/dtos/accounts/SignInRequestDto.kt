package dev.timray.messager.data.remote.dtos.accounts

sealed interface SignInRequestDto {
    val email: String

    data class IdentityStage(
        override val email: String,
    ) : SignInRequestDto

    data class CredentialsStage(
        override val email: String,
        val password: String,
    ) : SignInRequestDto
}
