package dev.timray.messager.services.remote.data.dtos.conversations

import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

data class GroupMemberQueryResponseDto(
    val id: String,
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val fallbackColor: String,
    val email: String,
    val phoneNumber: String?,
    val avatarPhoto: ImageResponseDto?,
)
