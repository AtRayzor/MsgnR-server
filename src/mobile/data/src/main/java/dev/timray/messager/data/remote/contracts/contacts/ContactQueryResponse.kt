@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.contacts

import android.annotation.SuppressLint
import dev.timray.messager.data.remote.contracts.media.ImageResponse
import kotlinx.serialization.Serializable

@Serializable
data class ContactQueryResponse(
    val id: String,
    val resourceId: String,
    val addressBookId: String,
    val displayName: String,
    val givenName: String,
    val familyName: String,
    val email: String,
    val fallbackColor: String,
    val phoneNumber: String?,
    val avatarPhoto: ImageResponse?,
)
