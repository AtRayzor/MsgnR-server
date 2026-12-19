package dev.timray.messager.services.data.local.dtos

data class LocalContactQueryDto(
    val id: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val email: String,
    val phoneNumber: String,
    val avatarPhoto: LocalImageQueryDto?,
)
