package dev.timray.messager.services.remote.data.dtos.accounts

data class UpdateCredentialsCommandDto(
    val email: String,
    val password: String,
    val repeatedPassword: String,
)
