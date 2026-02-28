package dev.timray.messager.data.dtos.accounts

import dev.timray.messager.domains.accounts.RegistrationStage

data class RegisterRequestDto(
    val stage: RegistrationStage,
    val email: String?,
    val password: String?,
    val repeatedPassword: String?
)