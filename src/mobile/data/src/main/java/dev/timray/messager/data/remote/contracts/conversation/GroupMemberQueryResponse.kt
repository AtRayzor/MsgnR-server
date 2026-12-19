package dev.timray.messager.data.remote.contracts.conversation

import android.annotation.SuppressLint
import dev.timray.messager.data.remote.contracts.media.ImageResponse
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class GroupMemberQueryResponse(
    val id: String,
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val fallbackColor: String,
    val email: String,
    val phoneNumber: String?,
    val avatarPhoto: ImageResponse?,
)
