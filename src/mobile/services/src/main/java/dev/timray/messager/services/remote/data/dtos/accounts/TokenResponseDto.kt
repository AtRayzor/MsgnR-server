package dev.timray.messager.services.remote.data.dtos.accounts

sealed interface TokenResponseDto {
    val accessToken: String
    val refreshToken: String
}
