package dev.timray.messager.data.remote.contracts.accounts

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus

data class UpdatedUserInfoQueryResponse(
    val resourceId: String,
    val email: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
    val updatedAt: Long,
    val emailStatus: EmailStatus,
    val accountStatus: AccountStatus,
)
