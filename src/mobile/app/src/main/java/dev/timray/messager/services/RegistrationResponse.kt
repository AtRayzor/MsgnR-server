package dev.timray.messager.services

import dev.timray.messager.data.repositories.RepositoryError

sealed class RegistrationResponse {
    object Success : RegistrationResponse()
    data class Error(val error: RepositoryError) : RegistrationResponse()
}