package dev.timray.messager.services.data.local.dtos

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus

data class LocalUserInfoQueryDto(
    val accountId: String,
    val resourceId: String,
    val profileId: String?,
    val email: String,
    val displayName: String?,
    val accountStatus: AccountStatus,
    val emailStatus: EmailStatus,
    val avatarPhoto: LocalImageQueryDto?,
)
