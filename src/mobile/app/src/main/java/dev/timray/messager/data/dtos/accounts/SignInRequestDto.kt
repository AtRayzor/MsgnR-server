package dev.timray.messager.data.dtos.accounts

import dev.timray.messager.domains.accounts.RegistrationStage

class SignInRequestDto(
    val stage: RegistrationStage,
    val email: String?,
    val password: String?
)