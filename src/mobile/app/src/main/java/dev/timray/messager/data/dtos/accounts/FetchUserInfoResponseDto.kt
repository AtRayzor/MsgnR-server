package dev.timray.messager.data.dtos.accounts

import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

data class FetchUserInfoResponseDto(
    val accountId: String,
    val resourceId: String,
    val profileId: String?,
    val email: String,
    val displayName: String?,
    val accountStatus: AccountStatus,
    val emailStatus: EmailStatus
)