package dev.timray.messager.services.remote.data.dtos.contacts

import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

data class ContactQueryResponseDto(
    val id: String,
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val email: String,
    val fallbackColor: String,
    val phoneNumber: String?,
    val avatarPhoto: ImageResponseDto?,
)
