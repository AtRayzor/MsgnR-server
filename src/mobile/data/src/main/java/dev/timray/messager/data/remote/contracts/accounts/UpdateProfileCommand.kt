package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileCommandPayload(
    val givenName: String?,
    val familyName: String?,
    val displayName: String?,
    val email: String?,
    val phoneNumber: String?,
    val birthdate: String?,
)

@Serializable
data class UpdateProfileCommand(
    val payload: UpdateProfileCommandPayload,
)
