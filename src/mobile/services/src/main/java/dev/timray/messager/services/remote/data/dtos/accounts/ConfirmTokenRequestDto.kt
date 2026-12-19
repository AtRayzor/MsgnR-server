package dev.timray.messager.services.remote.data.dtos.accounts

data class ConfirmTokensRequestDto(
    val kind: String,
    val code: String,
    val email: String,
)
