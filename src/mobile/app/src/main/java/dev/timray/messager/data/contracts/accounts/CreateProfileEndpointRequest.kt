package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class CreateProfileEndpointRequest(
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
    val birthdate: String
)
