package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegistrationRequestParams(
    val clientId: String,
)

@Serializable
sealed interface RegistrationRequestPayload {
    val email: String

    @SerialName("IdentityStage")
    @Serializable
    data class IdentityStage(
        override val email: String,
    ) : RegistrationRequestPayload

    @SerialName("CredentialsStage")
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
    val params: RegistrationRequestParams,
)
