package dev.timray.messager.data.remote.dtos.accounts

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

data class UserInfoQueryResponseDto(
    val accountId: String,
    val resourceId: String,
    val addressBookId: String,
    val profileId: String?,
    val fallbackColor: String,
    val email: String,
    val givenName: String?,
    val familyName: String?,
    val displayName: String?,
    val phoneNumber: String?,
    val accountStatus: AccountStatus,
    val emailStatus: EmailStatus,
    val avatarPhoto: ImageResponseDto?,
)
