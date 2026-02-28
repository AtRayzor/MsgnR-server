package dev.timray.messager.data.dtos.accounts

import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

data class SignInResponseDto(
    val email: String,
    val accessToken: String,
    val refreshToken: String,
    val emailStatus: EmailStatus,
    val status: AccountStatus,
)