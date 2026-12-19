package dev.timray.messager.services.remote.data.dtos.accounts

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

data class NewUserInfoQueryResponseDto(
    val accountId: String,
    val resourceId: String,
    val addressBookId: String,
    val profileId: String,
    val email: String,
    val fallbackColor: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
    val accountStatus: AccountStatus,
    val emailStatus: EmailStatus,
    val avatarPhoto: ImageResponseDto?,
    val createdAt: Long,
)
