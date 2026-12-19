package dev.timray.messager.services.local.data.dtos

data class LocalCreateContactDto(
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val email: String,
    val phoneNumber: String?,
    val fallbackColor: String = "#808080",
)
