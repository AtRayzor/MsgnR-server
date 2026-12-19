package dev.timray.messager.services

import SignInResponseDto
import dev.timray.messager.services.data.remote.repositories.RepositoryError

sealed interface SignInResponse {
    data class Success(
        val dto: SignInResponseDto,
    ) : SignInResponse

    data class Error(
        val error: RepositoryError,
    ) : SignInResponse
}
