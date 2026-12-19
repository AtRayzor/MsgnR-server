package dev.timray.messager.data.remote.contracts.accounts

import android.annotation.SuppressLint
import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.data.remote.contracts.media.ImageResponse
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class NewUserInfoQueryResponse(
    val accountId: String,
    val resourceId: String,
    val addressBookId: String,
    val profileId: String,
    val email: String,
    val fallbackColor: String,
    val givenName: String?,
    val familyName: String?,
    val displayName: String?,
    val phoneNumber: String?,
    val birthdate: String?,
    val accountStatus: AccountStatus,
    val emailStatus: EmailStatus,
    val avatarPhoto: ImageResponse?,
    val createdAt: Long,
)
