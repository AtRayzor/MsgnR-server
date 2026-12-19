package dev.timray.messager.core.contacts

import dev.timray.messager.core.PhotoInfo

data class Contact(
    val id: String,
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val email: String,
    val fallbackColor: String,
    val phoneNumber: String?,
    val avatarPhoto: PhotoInfo?,
    val groupChatIds: List<String> = emptyList(),
    val pairChatId: String? = null,
)
