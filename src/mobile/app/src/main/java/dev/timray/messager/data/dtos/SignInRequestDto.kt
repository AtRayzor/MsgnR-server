package dev.timray.messager.data.dtos

import dev.timray.messager.domains.accounts.RegistrationStage

class SignInRequestDto(
    val stage: RegistrationStage,
    val email: String?,
    val password: String?
)