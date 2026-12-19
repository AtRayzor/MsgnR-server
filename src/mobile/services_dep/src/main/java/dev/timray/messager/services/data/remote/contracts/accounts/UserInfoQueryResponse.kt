package dev.timray.messager.services.data.remote.contracts.accounts

import dev.timray.messager.services.data.remote.contracts.media.ImageResponse
import kotlinx.serialization.Serializable

@Serializable
data class UserInfoQueryResponse(
    val accountId: String,
    val resourceId: String,
    val addressBookId: String,
    val profileId: String?,
    val email: String,
    val givenName: String?,
    val familyName: String?,
    val displayName: String?,
    val phoneNumber: String?,
    val accountStatus: String,
    val emailStatus: String,
    val avatarPhoto: ImageResponse?,
)
