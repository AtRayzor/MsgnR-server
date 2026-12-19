package dev.timray.messager.services.data.remote.contracts.contacts

import dev.timray.messager.services.data.remote.contracts.media.ImageResponse

data class ContactQueryResponse(
    val id: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val email: String,
    val phoneNumber: String,
    val avatarPhoto: ImageResponse?,
)
