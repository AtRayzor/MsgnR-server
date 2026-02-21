package dev.timray.messager.data.contracts

import kotlinx.serialization.Serializable

@Serializable
data class RegisterEndpointRequest(
    val stage: String?,
    val email: String?,
    val password: String?,
    val repeatedPassword: String?
)
