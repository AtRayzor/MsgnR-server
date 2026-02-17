package dev.timray.messager.data.contracts


data class CreateProfileEndpointRequest(
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
    val birthdate: String
)
