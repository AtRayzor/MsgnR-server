package dev.timray.messager.services

import dev.timray.messager.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.data.repositories.RepositoryError

sealed class SignInResponse {
    data class Success(val dto: SignInResponseDto) : SignInResponse()
    data class Error(val error: RepositoryError) : SignInResponse()
}

