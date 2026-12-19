package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
sealed interface RegistrationRequestPayload {
    val email: String

    @Serializable
    data class IdentityStage(
        override val email: String,
    ) : RegistrationRequestPayload

    @Serializable
    data class CredentialsStage(
        override val email: String,
        val password: String,
        val repeatedPassword: String,
    ) : RegistrationRequestPayload
}

@Serializable
data class RegistrationRequest(
    val payload: RegistrationRequestPayload,
)
