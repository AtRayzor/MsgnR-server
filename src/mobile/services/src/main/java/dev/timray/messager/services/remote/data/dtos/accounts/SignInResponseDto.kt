package dev.timray.messager.services.remote.data.dtos.accounts

data class SignInResponseDto(
    override val accessToken: String,
    override val refreshToken: String,
) : TokenResponseDto
