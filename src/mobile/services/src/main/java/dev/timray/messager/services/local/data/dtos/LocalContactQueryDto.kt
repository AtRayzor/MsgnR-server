package dev.timray.messager.services.local.data.dtos

data class LocalContactQueryDto(
    val id: String,
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val fallbackColor: String,
    val email: String,
    val phoneNumber: String?,
    val avatarPhoto: LocalImageQueryDto?,
    val groupChatIds: List<String>,
    val pairChatId: String?,
)
