package dev.timray.messager.data.remote.dtos.accounts

import kotlinx.serialization.Serializable

sealed interface RegistrationRequestDto {
    val clientId: String
    val email: String

    @Serializable
    data class IdentityStage(
        override val email: String,
        override val clientId: String,
    ) : RegistrationRequestDto

    @Serializable
    data class CredentialsStage(
        override val email: String,
        val password: String,
        val repeatedPassword: String,
        override val clientId: String,
    ) : RegistrationRequestDto
}
