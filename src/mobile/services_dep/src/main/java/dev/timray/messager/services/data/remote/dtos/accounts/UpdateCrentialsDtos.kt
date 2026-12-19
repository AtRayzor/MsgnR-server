package dev.timray.messager.data.remote.dtos.accounts

sealed interface UpdateCredentialsDto

data class UpdateEmailDto(
    val email: String,
) : dev.timray.messager.data.remote.dtos.accounts.UpdateCredentialsDto

data class UpdatePasswordDto(
    val password: String,
    val repeatedPassword: String,
) : dev.timray.messager.data.remote.dtos.accounts.UpdateCredentialsDto
