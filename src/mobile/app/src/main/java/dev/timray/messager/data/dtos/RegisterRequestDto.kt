package dev.timray.messager.data.dtos

import dev.timray.messager.domains.accounts.AuthStage

data class RegisterRequestDto(
    val stage: AuthStage,
    val email: String?,
    val password: String?,
    val repeatedPassword: String?
)