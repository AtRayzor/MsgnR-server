package dev.timray.messager.data.dtos

import dev.timray.messager.domains.accounts.AuthStage

class SignInRequestDto(
    val stage: AuthStage,
    val email: String?,
    val password: String?
)