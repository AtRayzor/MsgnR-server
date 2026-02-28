package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class SignInEndpointRequest(
    val stage: String,
    val email: String?,
    val password: String?,
    val refreshTokenReturnMethod: String = "Body"
)
